package com.mohit.mylocker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohit.mylocker.domain.model.Credential
import com.mohit.mylocker.domain.repository.CredentialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CredentialViewModel @Inject constructor(
    private val repository: CredentialRepository
) : ViewModel() {

    val credentials: StateFlow<List<Credential>> = repository.getAllCredentials()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _visiblePasswords = MutableStateFlow<Set<Int>>(emptySet())
    val visiblePasswords: StateFlow<Set<Int>> = _visiblePasswords.asStateFlow()

    fun insertCredential(label: String, username: String, password: String) {
        viewModelScope.launch {
            repository.insertCredential(
                Credential(label = label, username = username, password = password)
            )
        }
    }

    fun updateCredential(credential: Credential) {
        viewModelScope.launch { repository.updateCredential(credential) }
    }

    fun deleteCredential(credential: Credential) {
        viewModelScope.launch { repository.deleteCredential(credential) }
    }

    fun togglePin(credential: Credential) {
        viewModelScope.launch {
            repository.updateCredential(credential.copy(isPinned = !credential.isPinned))
        }
    }

    fun togglePasswordVisibility(id: Int) {
        _visiblePasswords.update { current ->
            if (current.contains(id)) current - id else current + id
        }
    }

    fun insertCredential(
        label: String,
        username: String,
        password: String,
        colorHex: String = "#FFFFFF",
        isPinned: Boolean = false
    ) {
        viewModelScope.launch {
            repository.insertCredential(
                Credential(
                    label = label,
                    username = username,
                    password = password,
                    colorHex = colorHex,
                    isPinned = isPinned
                )
            )
        }
    }
}