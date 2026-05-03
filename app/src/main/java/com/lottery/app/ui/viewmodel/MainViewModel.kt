package com.lottery.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lottery.app.data.local.UserPreferences
import com.lottery.app.data.repository.AuthRepository
import com.lottery.app.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()
    
    private val _startDestination = MutableStateFlow(Screen.Login.route)
    val startDestination: StateFlow<String> = _startDestination.asStateFlow()
    
    init {
        viewModelScope.launch {
            val isLoggedIn = userPreferences.isLoggedInFlow.first()
            _isLoggedIn.value = isLoggedIn
            _startDestination.value = if (isLoggedIn) Screen.Home.route else Screen.Login.route
        }
        
        viewModelScope.launch {
            userPreferences.isLoggedInFlow.collect { loggedIn ->
                _isLoggedIn.value = loggedIn
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _isLoggedIn.value = false
            _startDestination.value = Screen.Login.route
        }
    }
}
