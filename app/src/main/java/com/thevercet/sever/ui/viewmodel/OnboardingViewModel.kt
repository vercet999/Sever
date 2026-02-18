package com.thevercet.sever.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel : ViewModel() {
    private val _currentScreen = MutableStateFlow(1)
    val currentScreen = _currentScreen.asStateFlow()

    fun nextScreen() {
        if (_currentScreen.value < 4) {
            _currentScreen.value++
        }
    }

    fun prevScreen() {
        if (_currentScreen.value > 1) {
            _currentScreen.value--
        }
    }
}