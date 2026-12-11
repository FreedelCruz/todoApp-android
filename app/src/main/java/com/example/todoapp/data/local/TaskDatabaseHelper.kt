package com.example.todoapp.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.todoapp.model.Task
import com.example.todoapp.model.TaskStatus

class TaskDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "todo_app.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TASKS = "tasks"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_END_DATE = "end_date"
        private const val COLUMN_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_TASKS (
                $COLUMN_ID TEXT PRIMARY KEY,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_END_DATE TEXT,
                $COLUMN_STATUS TEXT NOT NULL
            )
        """
        db.execSQL(createTableQuery)

        val initialTasks = listOf(
            Triple("1", "titre 1", TaskStatus.DONE),
            Triple("2", "titre 2", TaskStatus.TODO),
            Triple("3", "titre 3", TaskStatus.IN_PROGRESS)
        )

        for ((id, title, status) in initialTasks) {
            val values = ContentValues().apply {
                put(COLUMN_ID, id)
                put(COLUMN_TITLE, title)
                put(COLUMN_DESCRIPTION, "Lorem ipsum dolor sit amet, consectetur adipiscing elit.")
                put(COLUMN_END_DATE, if (id == "1") "02 nov à 09h31" else "01 dec à 20h00")
                put(COLUMN_STATUS, status.name)
            }
            db.insert(TABLE_TASKS, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        onCreate(db)
    }

    fun getAllTasks(): List<Task> {
        val tasks = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, null, null, null, null, null, "$COLUMN_ID DESC")
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getString(it.getColumnIndexOrThrow(COLUMN_ID))
                val title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE))
                val description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION))
                val endDate = it.getString(it.getColumnIndexOrThrow(COLUMN_END_DATE))
                val statusName = it.getString(it.getColumnIndexOrThrow(COLUMN_STATUS))
                val status = try { TaskStatus.valueOf(statusName) } catch (e: Exception) { TaskStatus.TODO }

                tasks.add(Task(id, title, description, endDate, status))
            }
        }
        return tasks
    }

    fun insertTask(task: Task) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, task.id)
            put(COLUMN_TITLE, task.title)
            put(COLUMN_DESCRIPTION, task.description)
            put(COLUMN_END_DATE, task.endDate)
            put(COLUMN_STATUS, task.status.name)
        }
        db.insertWithOnConflict(TABLE_TASKS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun updateTask(task: Task) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, task.title)
            put(COLUMN_DESCRIPTION, task.description)
            put(COLUMN_END_DATE, task.endDate)
            put(COLUMN_STATUS, task.status.name)
        }
        db.update(TABLE_TASKS, values, "$COLUMN_ID = ?", arrayOf(task.id))
    }

    fun updateTaskStatus(taskId: String, status: TaskStatus) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_STATUS, status.name)
        }
        db.update(TABLE_TASKS, values, "$COLUMN_ID = ?", arrayOf(taskId))
    }

    fun deleteTask(taskId: String) {
        val db = writableDatabase
        db.delete(TABLE_TASKS, "$COLUMN_ID = ?", arrayOf(taskId))
    }

    fun getTaskById(taskId: String): Task? {
        val db = readableDatabase
        val cursor = db.query(TABLE_TASKS, null, "$COLUMN_ID = ?", arrayOf(taskId), null, null, null)
        cursor.use {
            if (it.moveToFirst()) {
                val id = it.getString(it.getColumnIndexOrThrow(COLUMN_ID))
                val title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE))
                val description = it.getString(it.getColumnIndexOrThrow(COLUMN_DESCRIPTION))
                val endDate = it.getString(it.getColumnIndexOrThrow(COLUMN_END_DATE))
                val statusName = it.getString(it.getColumnIndexOrThrow(COLUMN_STATUS))
                val status = try { TaskStatus.valueOf(statusName) } catch (e: Exception) { TaskStatus.TODO }
                return Task(id, title, description, endDate, status)
            }
        }
        return null
    }
}
