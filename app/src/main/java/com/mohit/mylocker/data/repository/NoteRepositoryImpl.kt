package com.mohit.mylocker.data.repository

import com.mohit.mylocker.data.local.dao.NoteDao
import com.mohit.mylocker.data.local.entity.NoteEntity
import com.mohit.mylocker.domain.model.Note
import com.mohit.mylocker.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao
) : NoteRepository {

    override fun getAllNotes(): Flow<List<Note>> =
        noteDao.getAllNotes().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getNoteById(id: Int): Note? =
        noteDao.getNoteById(id)?.toDomain()

    override suspend fun insertNote(note: Note) =
        noteDao.insertNote(note.toEntity())

    override suspend fun updateNote(note: Note) =
        noteDao.updateNote(note.toEntity())

    override suspend fun deleteNote(note: Note) =
        noteDao.deleteNote(note.toEntity())
}

private fun NoteEntity.toDomain() = Note(
    id = id,
    title = title,
    body = body,
    isPinned = isPinned,
    colorHex = colorHex,
    createdAt = createdAt
)

private fun Note.toEntity() = NoteEntity(
    id = id,
    title = title,
    body = body,
    isPinned = isPinned,
    colorHex = colorHex,
    createdAt = createdAt
)