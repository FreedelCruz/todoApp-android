package com.example.todoapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapp.data.local.TaskDatabaseHelper
import com.example.todoapp.model.Task
import com.example.todoapp.model.TaskStatus
import com.example.todoapp.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository

    val tasks: StateFlow<List<Task>>

    init {
        val dbHelper = TaskDatabaseHelper(application)
        repository = TaskRepository(dbHelper)
        tasks = repository.tasks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun addTask(title: String, description: String, endDate: String, status: TaskStatus) {
        viewModelScope.launch {
            val newTask = Task(
                title = title,
                description = description,
                endDate = endDate,
                status = status
            )
            repository.addTask(newTask)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    fun updateTaskStatus(taskId: String, newStatus: TaskStatus) {
        viewModelScope.launch {
            repository.updateTaskStatus(taskId, newStatus)
        }
    }

    fun toggleTaskStatus(taskId: String) {
        viewModelScope.launch {
            repository.toggleTaskStatus(taskId)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    suspend fun getTaskById(taskId: String): Task? {
        return repository.getTaskById(taskId)
    }
}
