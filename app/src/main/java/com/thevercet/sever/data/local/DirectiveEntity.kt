package com.thevercet.sever.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "directives")
data class DirectiveEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val note: String,
    val category: String,
    val threatLevel: String,
    val startImmediately: Boolean,
    val startDateTime: Long?, // Timestamp
    val deadlineDateTime: Long, // Timestamp
    val status: String = "ACTIVE", // ACTIVE, PENDING, FAILED, COMPLETED
    val createdAt: Long = System.currentTimeMillis()
)
