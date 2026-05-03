package com.lottery.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lottery.app.data.local.UserPreferences
import com.lottery.app.data.model.InviterInfo
import com.lottery.app.data.model.LotteryRecord
import com.lottery.app.data.model.User
import com.lottery.app.data.repository.LotteryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileStats(
    val totalSpins: Int = 0,
    val totalDiamondsSpent: Int = 0,
    val totalDiamondsEarned: Int = 0
)

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(
        val user: User?,
        val inviter: InviterInfo?,
        val lotteryRecords: List<LotteryRecord>,
        val stats: ProfileStats,
        val hasMoreRecords: Boolean
    ) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val lotteryRepository: LotteryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    
    private var currentPage = 1
    private val pageSize = 20
    private val allRecords = mutableListOf<LotteryRecord>()
    
    init {
        loadData()
    }
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            
            currentPage = 1
            allRecords.clear()
            
            val currentUser = userPreferences.getUserFlow().firstOrNull()
            
            val inviterResult = lotteryRepository.getInviter()
            val recordsResult = lotteryRepository.getLotteryHistory(currentPage, pageSize)
            
            val inviter = when (inviterResult) {
                is com.lottery.app.data.repository.Result.Success -> inviterResult.data
                else -> null
            }
            
            val records = when (recordsResult) {
                is com.lottery.app.data.repository.Result.Success -> recordsResult.data.data
                else -> emptyList()
            }
            
            allRecords.addAll(records)
            
            val stats = calculateStats(allRecords)
            val hasMoreRecords = records.size == pageSize
            
            _uiState.value = ProfileUiState.Success(
                user = currentUser,
                inviter = inviter,
                lotteryRecords = allRecords.toList(),
                stats = stats,
                hasMoreRecords = hasMoreRecords
            )
        }
    }
    
    fun loadMoreRecords() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState !is ProfileUiState.Success || !currentState.hasMoreRecords) return@launch
            
            currentPage++
            val recordsResult = lotteryRepository.getLotteryHistory(currentPage, pageSize)
            
            val newRecords = when (recordsResult) {
                is com.lottery.app.data.repository.Result.Success -> recordsResult.data.data
                else -> emptyList()
            }
            
            allRecords.addAll(newRecords)
            
            val stats = calculateStats(allRecords)
            val hasMoreRecords = newRecords.size == pageSize
            
            _uiState.value = currentState.copy(
                lotteryRecords = allRecords.toList(),
                stats = stats,
                hasMoreRecords = hasMoreRecords
            )
        }
    }
    
    fun refreshUserInfo() {
        viewModelScope.launch {
            val result = lotteryRepository.refreshUserInfo()
            if (result is com.lottery.app.data.repository.Result.Success) {
                val currentState = _uiState.value
                if (currentState is ProfileUiState.Success) {
                    _uiState.value = currentState.copy(user = result.data)
                }
            }
        }
    }
    
    private fun calculateStats(records: List<LotteryRecord>): ProfileStats {
        val totalSpins = records.size
        val totalDiamondsSpent = records.sumOf { it.diamondsSpent }
        val totalDiamondsEarned = records.sumOf { it.diamondsEarned }
        
        return ProfileStats(
            totalSpins = totalSpins,
            totalDiamondsSpent = totalDiamondsSpent,
            totalDiamondsEarned = totalDiamondsEarned
        )
    }
}
