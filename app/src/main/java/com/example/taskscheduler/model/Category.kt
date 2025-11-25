package com.example.taskscheduler.model

data class Category(
    val name: String,
    val totalTasks: Int,
    val completedTasks: Int,
    val latestDate: String // e.g., "2025-11-19"
)