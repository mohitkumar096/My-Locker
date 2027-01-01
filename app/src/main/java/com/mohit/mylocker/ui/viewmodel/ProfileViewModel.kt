package com.mohit.mylocker.ui.viewmodel

import kotlinx.coroutines.flow.first
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohit.mylocker.data.local.ProfileDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val dataStore: ProfileDataStore
) : ViewModel() {

    val name: StateFlow<String> = dataStore.name.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )
    val email: StateFlow<String> = dataStore.email.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )
    val shortIntro: StateFlow<String> = dataStore.shortIntro.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )
    val longIntro: StateFlow<String> = dataStore.longIntro.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )
    val isOnboarded: StateFlow<Boolean> = dataStore.isOnboarded.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), false
    )
    val lastBackgroundTime: StateFlow<Long> = dataStore.lastBackgroundTime.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), 0L
    )
    val appPin: StateFlow<String> = dataStore.appPin.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )
    val securityType: StateFlow<String> = dataStore.securityType.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )
    val securityWarningDismissed: StateFlow<Boolean> =
        dataStore.securityWarningDismissed.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), false
        )

    suspend fun loadIntro(type: String): String =
        (if (type == "short") dataStore.shortIntro else dataStore.longIntro).first()

    fun saveName(value: String) { viewModelScope.launch { dataStore.saveName(value) } }
    fun saveEmail(value: String) { viewModelScope.launch { dataStore.saveEmail(value) } }
    fun saveShortIntro(value: String) {
        viewModelScope.launch { dataStore.saveShortIntro(value) }
    }
    fun saveLongIntro(value: String) {
        viewModelScope.launch { dataStore.saveLongIntro(value) }
    }
    fun setOnboarded() { viewModelScope.launch { dataStore.setOnboarded(true) } }
    fun saveLastBackgroundTime(time: Long) {
        viewModelScope.launch { dataStore.saveLastBackgroundTime(time) }
    }
    fun saveAppPin(pin: String) { viewModelScope.launch { dataStore.saveAppPin(pin) } }
    fun saveSecurityType(type: String) {
        viewModelScope.launch { dataStore.saveSecurityType(type) }
    }
    fun dismissSecurityWarning() {
        viewModelScope.launch { dataStore.dismissSecurityWarning() }
    }
}