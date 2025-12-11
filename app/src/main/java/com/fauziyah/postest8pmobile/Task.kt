package com.fauziyah.postest8pmobile

data class Task(
    val id: String? = null,
    val title: String = "",
    val description: String = "",
    val date: String = "",
    var isCompleted: Boolean = false
)