package com.mohit.mylocker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "links")
data class LinkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val url: String,
    val category: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)