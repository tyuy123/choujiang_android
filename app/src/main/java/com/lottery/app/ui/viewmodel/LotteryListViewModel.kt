package com.lottery.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lottery.app.data.local.UserPreferences
import com.lottery.app.data.model.CheckinStatusData
import com.lottery.app.data.model.LotteryType
import com.lottery.app.data.model.User
import com.lottery.app.data.repository.LotteryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LotteryListUiState {
    object Loading : LotteryListUiState()
    data class Success(
        val lotteryTypes: List<LotteryType>,
        val checkinStatus: CheckinStatusData? = null,
        val hasCheckedInToday: Boolean = false
    ) : LotteryListUiState()
    data class Error(val message: String) : LotteryListUiState()
}

sealed class CheckinUiState {
    object Idle : CheckinUiState()
    object Loading : CheckinUiState()
    data class Success(val message: String) : CheckinUiState()
    data class Error(val message: String) : CheckinUiState()
}

@HiltViewModel
class LotteryListViewModel @Inject constructor(
    private val lotteryRepository: LotteryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<LotteryListUiState>(LotteryListUiState.Loading)
    val uiState: StateFlow<LotteryListUiState> = _uiState.asStateFlow()
    
    private val _checkinUiState = MutableStateFlow<CheckinUiState>(CheckinUiState.Idle)
    val checkinUiState: StateFlow<CheckinUiState> = _checkinUiState.asStateFlow()
    
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()
    
    init {
        loadData()
    }
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = LotteryListUiState.Loading
            
            val currentUser = userPreferences.getUserFlow().firstOrNull()
            _user.value = currentUser
            
            val lotteryTypesResult = lotteryRepository.getAllLotteryTypes()
            val checkinStatusResult = lotteryRepository.getCheckinStatus()
            
            when (lotteryTypesResult) {
                is com.lottery.app.data.repository.Result.Success -> {
                    val checkinData = when (checkinStatusResult) {
                        is com.lottery.app.data.repository.Result.Success -> checkinStatusResult.data
                        else -> null
                    }
                    
                    val hasCheckedIn = checkinData?.data?.hasCheckedInToday ?: false
                    
                    _uiState.value = LotteryListUiState.Success(
                        lotteryTypes = lotteryTypesResult.data,
                        checkinStatus = checkinData?.data,
                        hasCheckedInToday = hasCheckedIn
                    )
                }
                is com.lottery.app.data.repository.Result.Error -> {
                    _uiState.value = LotteryListUiState.Error(lotteryTypesResult.message)
                }
                is com.lottery.app.data.repository.Result.Loading -> {
                }
            }
        }
    }
    
    fun doCheckin() {
        viewModelScope.launch {
            _checkinUiState.value = CheckinUiState.Loading
            
            val result = lotteryRepository.doCheckin()
            
            when (result) {
                is com.lottery.app.data.repository.Result.Success -> {
                    _checkinUiState.value = CheckinUiState.Success(result.data.message)
                    
                    val currentState = _uiState.value
                    if (currentState is LotteryListUiState.Success) {
                        _uiState.value = currentState.copy(
                            hasCheckedInToday = true
                        )
                    }
                    
                    val updatedUser = userPreferences.getUserFlow().firstOrNull()
                    _user.value = updatedUser
                }
                is com.lottery.app.data.repository.Result.Error -> {
                    _checkinUiState.value = CheckinUiState.Error(result.message)
                }
                is com.lottery.app.data.repository.Result.Loading -> {
                }
            }
        }
    }
    
    fun resetCheckinState() {
        _checkinUiState.value = CheckinUiState.Idle
    }
}
