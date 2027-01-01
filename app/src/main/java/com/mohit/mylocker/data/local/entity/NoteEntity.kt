package com.mohit.mylocker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val body: String,
    val isPinned: Boolean = false,
    val colorHex: String = "#FFFFFF",
    val createdAt: Long = System.currentTimeMillis()
)