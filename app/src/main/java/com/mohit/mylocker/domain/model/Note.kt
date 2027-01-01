package com.mohit.mylocker.domain.model

data class Note(
    val id: Int = 0,
    val title: String,
    val body: String,
    val isPinned: Boolean = false,
    val colorHex: String = "#FFFFFF",
    val createdAt: Long = System.currentTimeMillis()
)