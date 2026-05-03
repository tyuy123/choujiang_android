package com.lottery.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lottery.app.data.local.UserPreferences
import com.lottery.app.data.model.LotteryType
import com.lottery.app.data.model.Prize
import com.lottery.app.data.repository.LotteryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.floor
import kotlin.random.Random

sealed class GridLotteryUiState {
    object Loading : GridLotteryUiState()
    data class Success(
        val prizes: List<Prize>,
        val lotteryType: LotteryType?
    ) : GridLotteryUiState()
    data class Error(val message: String) : GridLotteryUiState()
}

sealed class GridSpinResult {
    object Idle : GridSpinResult()
    data class SingleSpin(
        val result: com.lottery.app.data.model.LotteryResult,
        val cellIndex: Int
    ) : GridSpinResult()
    data class BatchSpin(
        val result: com.lottery.app.data.model.BatchLotteryResult,
        val cellIndex: Int
    ) : GridSpinResult()
    data class Error(val message: String) : GridSpinResult()
}

@HiltViewModel
class GridLotteryViewModel @Inject constructor(
    private val lotteryRepository: LotteryRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<GridLotteryUiState>(GridLotteryUiState.Loading)
    val uiState: StateFlow<GridLotteryUiState> = _uiState.asStateFlow()
    
    private val _spinResult = MutableStateFlow<GridSpinResult>(GridSpinResult.Idle)
    val spinResult: StateFlow<GridSpinResult> = _spinResult.asStateFlow()
    
    private val _user = MutableStateFlow<com.lottery.app.data.model.User?>(null)
    val user: StateFlow<com.lottery.app.data.model.User?> = _user.asStateFlow()
    
    private val _isSpinning = MutableStateFlow(false)
    val isSpinning: StateFlow<Boolean> = _isSpinning.asStateFlow()
    
    private val _activeCellIndex = MutableStateFlow(-1)
    val activeCellIndex: StateFlow<Int> = _activeCellIndex.asStateFlow()
    
    private val _lastWonIndex = MutableStateFlow(-1)
    val lastWonIndex: StateFlow<Int> = _lastWonIndex.asStateFlow()
    
    private val _activeLights = MutableStateFlow<List<Boolean>>(List(20) { Random.nextBoolean() })
    val activeLights: StateFlow<List<Boolean>> = _activeLights.asStateFlow()
    
    var currentLotteryType: LotteryType? = null
    
    private var animationJob: Job? = null
    private var lightUpdateJob: Job? = null
    
    val cellToPrizeMap = listOf(0, 1, 2, 3, 4, 5, 6, 7, -1)
    val prizeToCellMap = listOf(0, 1, 2, 3, 4, 5, 6, 7)
    
    val JACKPOT_PRIZES = listOf("苹果手机", "华为手机", "苹果笔记本电脑", "1000元现金")
    
    fun setLotteryType(lotteryType: LotteryType?) {
        currentLotteryType = lotteryType
    }
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = GridLotteryUiState.Loading
            
            val currentUser = userPreferences.userFlow.firstOrNull()
            _user.value = currentUser
            
            val prizesResult = lotteryRepository.getPrizes()
            
            when (prizesResult) {
                is com.lottery.app.data.repository.Result.Success -> {
                    _uiState.value = GridLotteryUiState.Success(
                        prizes = prizesResult.data,
                        lotteryType = currentLotteryType
                    )
                    startLightUpdates()
                }
                is com.lottery.app.data.repository.Result.Error -> {
                    _uiState.value = GridLotteryUiState.Error(prizesResult.message)
                }
                is com.lottery.app.data.repository.Result.Loading -> {
                }
            }
        }
    }
    
    private fun startLightUpdates() {
        lightUpdateJob?.cancel()
        lightUpdateJob = viewModelScope.launch {
            while (true) {
                _activeLights.value = List(20) { Random.nextBoolean() }
                delay(200)
            }
        }
    }
    
    fun getPrizeIndexByCell(cellIndex: Int): Int {
        return if (cellIndex >= 0 && cellIndex < cellToPrizeMap.size) {
            cellToPrizeMap[cellIndex]
        } else {
            -1
        }
    }
    
    fun getCellIndexByPrizeIndex(prizeIndex: Int): Int {
        return if (prizeIndex >= 0 && prizeIndex < prizeToCellMap.size) {
            prizeToCellMap[prizeIndex]
        } else {
            0
        }
    }
    
    fun isJackpotPrize(prizeName: String?): Boolean {
        return prizeName in JACKPOT_PRIZES
    }
    
    fun startSpin(count: Int) {
        viewModelScope.launch {
            if (_isSpinning.value) return@launch
            
            val currentUser = userPreferences.userFlow.firstOrNull()
            val spinCost = currentLotteryType?.costPerSpin ?: 1000
            
            val availableLotteryCount = currentUser?.lotteryCount ?: 0
            val useCount = minOf(count, availableLotteryCount)
            val useDiamondsCount = count - useCount
            val requiredDiamonds = useDiamondsCount * spinCost
            
            if (useDiamondsCount > 0 && (currentUser?.diamonds ?: 0) < requiredDiamonds) {
                _spinResult.value = GridSpinResult.Error("钻石不足，需要 $requiredDiamonds 钻石")
                return@launch
            }
            
            _isSpinning.value = true
            _spinResult.value = GridSpinResult.Idle
            _lastWonIndex.value = -1
            
            val successState = _uiState.value as? GridLotteryUiState.Success
            val prizes = successState?.prizes ?: emptyList()
            
            if (prizes.isEmpty()) {
                _isSpinning.value = false
                _spinResult.value = GridSpinResult.Error("暂无可用奖品")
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
                _spinResult.value = GridSpinResult.Error("抽奖失败: ${e.message}")
            }
        }
    }
    
    private suspend fun handleSingleSpin(prizes: List<Prize>) {
        val result = lotteryRepository.spinLottery(currentLotteryType?.id)
        
        when (result) {
            is com.lottery.app.data.repository.Result.Success -> {
                val prizeIndex = prizes.indexOfFirst { it.id == result.data.prizeId }
                val targetCellIndex = if (prizeIndex >= 0) {
                    getCellIndexByPrizeIndex(prizeIndex)
                } else {
                    0
                }
                
                startMarqueeAnimation(targetCellIndex)
                
                delay(300)
                
                _isSpinning.value = false
                _lastWonIndex.value = targetCellIndex
                _activeCellIndex.value = targetCellIndex
                
                _spinResult.value = GridSpinResult.SingleSpin(
                    result = result.data,
                    cellIndex = targetCellIndex
                )
                
                val updatedUser = userPreferences.userFlow.firstOrNull()
                _user.value = updatedUser
            }
            is com.lottery.app.data.repository.Result.Error -> {
                _isSpinning.value = false
                _spinResult.value = GridSpinResult.Error(result.message)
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
                
                val targetCellIndex = if (firstPrizeIndex >= 0) {
                    getCellIndexByPrizeIndex(firstPrizeIndex)
                } else {
                    0
                }
                
                startMarqueeAnimation(targetCellIndex)
                
                delay(300)
                
                _isSpinning.value = false
                _lastWonIndex.value = targetCellIndex
                _activeCellIndex.value = targetCellIndex
                
                _spinResult.value = GridSpinResult.BatchSpin(
                    result = result.data,
                    cellIndex = targetCellIndex
                )
                
                val updatedUser = userPreferences.userFlow.firstOrNull()
                _user.value = updatedUser
            }
            is com.lottery.app.data.repository.Result.Error -> {
                _isSpinning.value = false
                _spinResult.value = GridSpinResult.Error(result.message)
            }
            is com.lottery.app.data.repository.Result.Loading -> {
            }
        }
    }
    
    private fun startMarqueeAnimation(targetCellIndex: Int) {
        animationJob?.cancel()
        
        val cellOrder = listOf(0, 1, 2, 5, 8, 7, 6, 3)
        
        val totalSteps = 30 + Random.nextInt(10)
        var speed = 50L
        
        animationJob = viewModelScope.launch {
            _activeCellIndex.value = -1
            
            var currentStep = 0
            var cellIndex = 0
            
            while (currentStep < totalSteps) {
                val currentCell = cellOrder[cellIndex % 8]
                _activeCellIndex.value = currentCell
                
                currentStep++
                cellIndex++
                
                if (currentStep > totalSteps - 8) {
                    speed = 50L + (totalSteps - currentStep) * 30L
                }
                
                delay(speed)
            }
            
            val targetOrderIndex = cellOrder.indexOf(targetCellIndex)
            if (targetOrderIndex >= 0) {
                while (cellIndex % 8 != targetOrderIndex) {
                    val currentCell = cellOrder[cellIndex % 8]
                    _activeCellIndex.value = currentCell
                    cellIndex++
                    speed += 30L
                    delay(speed)
                }
            }
            
            _activeCellIndex.value = targetCellIndex
        }
    }
    
    fun resetSpinResult() {
        _spinResult.value = GridSpinResult.Idle
    }
    
    fun refreshUserInfo() {
        viewModelScope.launch {
            val updatedUser = userPreferences.userFlow.firstOrNull()
            _user.value = updatedUser
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        animationJob?.cancel()
        lightUpdateJob?.cancel()
    }
}
