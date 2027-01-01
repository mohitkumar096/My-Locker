package com.mohit.mylocker.domain.repository

import com.mohit.mylocker.domain.model.Link
import kotlinx.coroutines.flow.Flow

interface LinkRepository {
    fun getAllLinks(): Flow<List<Link>>
    suspend fun getLinkById(id: Int): Link?
    suspend fun insertLink(link: Link)
    suspend fun updateLink(link: Link)
    suspend fun deleteLink(link: Link)
}