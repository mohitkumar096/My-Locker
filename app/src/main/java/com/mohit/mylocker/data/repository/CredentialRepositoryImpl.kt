package com.mohit.mylocker.data.repository

import com.mohit.mylocker.data.local.Crypto
import com.mohit.mylocker.data.local.dao.CredentialDao
import com.mohit.mylocker.data.local.entity.CredentialEntity
import com.mohit.mylocker.domain.model.Credential
import com.mohit.mylocker.domain.repository.CredentialRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CredentialRepositoryImpl @Inject constructor(
    private val credentialDao: CredentialDao
) : CredentialRepository {

    override fun getAllCredentials(): Flow<List<Credential>> =
        credentialDao.getAllCredentials().map { it.map { e -> e.toDomain() } }

    override suspend fun getCredentialById(id: Int): Credential? =
        credentialDao.getCredentialById(id)?.toDomain()

    override suspend fun insertCredential(credential: Credential) =
        credentialDao.insertCredential(credential.toEntity())

    override suspend fun updateCredential(credential: Credential) =
        credentialDao.updateCredential(credential.toEntity())

    override suspend fun deleteCredential(credential: Credential) =
        credentialDao.deleteCredential(credential.toEntity())
}

private fun CredentialEntity.toDomain() = Credential(
    id = id,
    label = label,
    username = username,
    password = Crypto.decrypt(password),
    isPinned = isPinned,
    colorHex = colorHex,
    createdAt = createdAt
)

private fun Credential.toEntity() = CredentialEntity(
    id = id,
    label = label,
    username = username,
    password = Crypto.encrypt(password),
    isPinned = isPinned,
    colorHex = colorHex,
    createdAt = createdAt
)