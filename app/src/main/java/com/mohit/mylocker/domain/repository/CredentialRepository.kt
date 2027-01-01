package com.mohit.mylocker.domain.repository

import com.mohit.mylocker.domain.model.Credential
import kotlinx.coroutines.flow.Flow

interface CredentialRepository {
    fun getAllCredentials(): Flow<List<Credential>>
    suspend fun getCredentialById(id: Int): Credential?
    suspend fun insertCredential(credential: Credential)
    suspend fun updateCredential(credential: Credential)
    suspend fun deleteCredential(credential: Credential)
}