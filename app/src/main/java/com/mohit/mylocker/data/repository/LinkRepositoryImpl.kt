package com.mohit.mylocker.data.repository

import com.mohit.mylocker.data.local.dao.LinkDao
import com.mohit.mylocker.data.local.entity.LinkEntity
import com.mohit.mylocker.domain.model.Link
import com.mohit.mylocker.domain.repository.LinkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LinkRepositoryImpl @Inject constructor(
    private val linkDao: LinkDao
) : LinkRepository {

    override fun getAllLinks(): Flow<List<Link>> =
        linkDao.getAllLinks().map { it.map { e -> e.toDomain() } }

    override suspend fun getLinkById(id: Int): Link? =
        linkDao.getLinkById(id)?.toDomain()

    override suspend fun insertLink(link: Link) =
        linkDao.insertLink(link.toEntity())

    override suspend fun updateLink(link: Link) =
        linkDao.updateLink(link.toEntity())

    override suspend fun deleteLink(link: Link) =
        linkDao.deleteLink(link.toEntity())
}

private fun LinkEntity.toDomain() = Link(
    id = id,
    title = title,
    url = url,
    category = category,
    isPinned = isPinned,
    createdAt = createdAt
)

private fun Link.toEntity() = LinkEntity(
    id = id,
    title = title,
    url = url,
    category = category,
    isPinned = isPinned,
    createdAt = createdAt
)