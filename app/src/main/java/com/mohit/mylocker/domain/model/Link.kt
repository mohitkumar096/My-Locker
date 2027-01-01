package com.mohit.mylocker.domain.model

data class Link(
    val id: Int = 0,
    val title: String,
    val url: String,
    val category: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)