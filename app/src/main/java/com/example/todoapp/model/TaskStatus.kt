package com.example.todoapp.model

enum class TaskStatus(val label: String) {
    TODO("À faire"),
    IN_PROGRESS("En cours"),
    DONE("Terminé");

    override fun toString(): String = label

    companion object {
        fun fromLabel(label: String): TaskStatus {
            return entries.find { it.label.equals(label, ignoreCase = true) } ?: TODO
        }
    }
}
