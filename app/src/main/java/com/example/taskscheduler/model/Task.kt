package com.example.taskscheduler.model
data class Task(
    var id: Long = 0,
    val name: String,
    val date: String, // e.g., "2025-11-19"
    val time: String, // e.g., "18:00"
    val isReminded: Boolean = false,
    val category: String, // e.g., "Work", "Life", "Study"
    var isCompleted: Boolean = false
)