package com.example.todoapp.repository

import com.example.todoapp.data.local.TaskDatabaseHelper
import com.example.todoapp.model.Task
import com.example.todoapp.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TaskRepository(private val dbHelper: TaskDatabaseHelper) {

    private val _tasksFlow = MutableStateFlow<List<Task>>(dbHelper.getAllTasks())
    val tasks: Flow<List<Task>> = _tasksFlow.asStateFlow()

    private fun refresh() {
        _tasksFlow.value = dbHelper.getAllTasks()
    }

    suspend fun addTask(task: Task) {
        dbHelper.insertTask(task)
        refresh()
    }

    suspend fun updateTask(updatedTask: Task) {
        dbHelper.updateTask(updatedTask)
        refresh()
    }

    suspend fun updateTaskStatus(taskId: String, newStatus: TaskStatus) {
        dbHelper.updateTaskStatus(taskId, newStatus)
        refresh()
    }

    suspend fun toggleTaskStatus(taskId: String) {
        val task = dbHelper.getTaskById(taskId) ?: return
        val nextStatus = if (task.status == TaskStatus.DONE) TaskStatus.TODO else TaskStatus.DONE
        dbHelper.updateTaskStatus(taskId, nextStatus)
        refresh()
    }

    suspend fun deleteTask(taskId: String) {
        dbHelper.deleteTask(taskId)
        refresh()
    }

    suspend fun getTaskById(taskId: String): Task? {
        return dbHelper.getTaskById(taskId)
    }
}
