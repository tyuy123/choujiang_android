package com.lottery.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lottery.app.data.local.UserPreferences
import com.lottery.app.data.model.BatchLotteryPrize
import com.lottery.app.data.model.BatchLotteryResult
import com.lottery.app.data.model.LotteryResult
import com.lottery.app.data.model.LotteryType
import com.lottery.app.data.model.Prize
import com.lottery.app.data.model.User
import com.lottery.app.data.repository.LotteryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LotteryWheelUiState {
    object Loading : LotteryWheelUiState()
    data class Success(
        val prizes: List<Prize>,
        val lotteryType: LotteryType?
    ) : LotteryWheelUiState()
    data class Error(val message: String) : LotteryWheelUiState()
}

sealed class SpinResult {
    object Idle : SpinResult()
    data class SingleSpin(
        val result: LotteryResult,
        val prizeIndex: Int
    ) : SpinResult()
    data class BatchSpin(
        val result: BatchLotteryResult,
        val firstPrizeIndex: Int
    ) : SpinResult()
    data class Error(val message: String) : SpinResult()
}

@HiltViewModel
class LotteryWheelViewModel @Inject constructor(
    private val lotteryRepository: LotteryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<LotteryWheelUiState>(LotteryWheelUiState.Loading)
    val uiState: StateFlow<LotteryWheelUiState> = _uiState.asStateFlow()
    
    private val _spinResult = MutableStateFlow<SpinResult>(SpinResult.Idle)
    val spinResult: StateFlow<SpinResult> = _spinResult.asStateFlow()
    
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()
    
    private val _isSpinning = MutableStateFlow(false)
    val isSpinning: StateFlow<Boolean> = _isSpinning.asStateFlow()
    
    private val _rotation = MutableStateFlow(0f)
    val rotation: StateFlow<Float> = _rotation.asStateFlow()
    
    var currentLotteryType: LotteryType? = null
    
    fun setLotteryType(lotteryType: LotteryType?) {
        currentLotteryType = lotteryType
    }
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = LotteryWheelUiState.Loading
            
            val currentUser = userPreferences.userFlow.firstOrNull()
            _user.value = currentUser
            
            val prizesResult = lotteryRepository.getPrizes()
            
            when (prizesResult) {
                is com.lottery.app.data.repository.Result.Success -> {
                    _uiState.value = LotteryWheelUiState.Success(
                        prizes = prizesResult.data,
                        lotteryType = currentLotteryType
                    )
                }
                is com.lottery.app.data.repository.Result.Error -> {
                    _uiState.value = LotteryWheelUiState.Error(prizesResult.message)
                }
                is com.lottery.app.data.repository.Result.Loading -> {
                }
            }
        }
    }
    
    fun startSpin(count: Int) {
        viewModelScope.launch {
            if (_isSpinning.value) return@launch
            
            val currentUser = userPreferences.userFlow.firstOrNull()
            val spinCost = currentLotteryType?.costPerSpin ?: 1000
            val totalCost = spinCost * count
            
            val availableLotteryCount = currentUser?.lotteryCount ?: 0
            val useCount = minOf(count, availableLotteryCount)
            val useDiamondsCount = count - useCount
            val requiredDiamonds = useDiamondsCount * spinCost
            
            if (useDiamondsCount > 0 && (currentUser?.diamonds ?: 0) < requiredDiamonds) {
                _spinResult.value = SpinResult.Error("钻石不足，需要 $requiredDiamonds 钻石")
                return@launch
            }
            
            _isSpinning.value = true
            _spinResult.value = SpinResult.Idle
            
            val successState = _uiState.value as? LotteryWheelUiState.Success
            val prizes = successState?.prizes ?: emptyList()
            
            if (prizes.isEmpty()) {
                _isSpinning.value = false
                _spinResult.value = SpinResult.Error("暂无可用奖品")
                return@launch
            }
            
            try {
                if (count == 1) {
                    handleSingleSpin(prizes)
                } else {
                    handleBatchSpin(prizes, count)
                }
            } catch (e: Exception) {
                _isSpinning.value = false
                _spinResult.value = SpinResult.Error("抽奖失败: ${e.message}")
            }
        }
    }
    
    private suspend fun handleSingleSpin(prizes: List<Prize>) {
        val result = lotteryRepository.spinLottery(currentLotteryType?.id)
        
        when (result) {
            is com.lottery.app.data.repository.Result.Success -> {
                val prizeIndex = prizes.indexOfFirst { it.id == result.data.prizeId }
                val targetIndex = if (prizeIndex >= 0) prizeIndex else 0
                
                calculateAndSetRotation(prizes.size, targetIndex)
                
                kotlinx.coroutines.delay(4200)
                
                _isSpinning.value = false
                _spinResult.value = SpinResult.SingleSpin(
                    result = result.data,
                    prizeIndex = targetIndex
                )
                
                val updatedUser = userPreferences.userFlow.firstOrNull()
                _user.value = updatedUser
            }
            is com.lottery.app.data.repository.Result.Error -> {
                _isSpinning.value = false
                _spinResult.value = SpinResult.Error(result.message)
            }
            is com.lottery.app.data.repository.Result.Loading -> {
            }
        }
    }
    
    private suspend fun handleBatchSpin(prizes: List<Prize>, count: Int) {
        val result = lotteryRepository.batchSpinLottery(count, currentLotteryType?.id)
        
        when (result) {
            is com.lottery.app.data.repository.Result.Success -> {
                val firstPrize = result.data.prizes.firstOrNull()
                val firstPrizeIndex = firstPrize?.let { prize ->
                    prizes.indexOfFirst { it.id == prize.prizeId }
                } ?: 0
                
                val targetIndex = if (firstPrizeIndex >= 0) firstPrizeIndex else 0
                
                calculateAndSetRotation(prizes.size, targetIndex)
                
                kotlinx.coroutines.delay(4200)
                
                _isSpinning.value = false
                _spinResult.value = SpinResult.BatchSpin(
                    result = result.data,
                    firstPrizeIndex = targetIndex
                )
                
                val updatedUser = userPreferences.userFlow.firstOrNull()
                _user.value = updatedUser
            }
            is com.lottery.app.data.repository.Result.Error -> {
                _isSpinning.value = false
                _spinResult.value = SpinResult.Error(result.message)
            }
            is com.lottery.app.data.repository.Result.Loading -> {
            }
        }
    }
    
    private fun calculateAndSetRotation(prizeCount: Int, targetIndex: Int) {
        val segmentAngle = 360f / prizeCount
        val targetAngle = targetIndex * segmentAngle + (segmentAngle / 2)
        
        val spins = 5 + (Math.random() * 3).toInt()
        val currentRotation = _rotation.value % 360
        val rotationNeeded = (360 * spins) + (360 - currentRotation) - targetAngle
        
        _rotation.value += rotationNeeded
    }
    
    fun resetSpinResult() {
        _spinResult.value = SpinResult.Idle
    }
    
    fun refreshUserInfo() {
        viewModelScope.launch {
            val updatedUser = userPreferences.userFlow.firstOrNull()
            _user.value = updatedUser
        }
    }
}
