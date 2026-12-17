package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_qa_rules")
data class CustomQaRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val question: String,
    val keywords: String = "",
    val answer: String,
    val createdAt: Long = System.currentTimeMillis()
)
