package com.example.todoapp.model

import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val endDate: String,
    val status: TaskStatus = TaskStatus.TODO
) {
    val isDone: Boolean
        get() = status == TaskStatus.DONE
}
