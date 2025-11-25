package com.example.taskscheduler.data
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.taskscheduler.model.Category
import com.example.taskscheduler.model.Task

class TaskDAO(private val context: Context) {

    private var db: SQLiteDatabase? = null
    private val dbHelper = TaskDatabaseHelper(context)

    fun open() {
        db = dbHelper.writableDatabase
    }

    fun close() {
        db?.close()
    }

    fun insertTask(task: Task): Long {
        val values = ContentValues().apply {
            put(TaskDatabaseHelper.COLUMN_NAME, task.name)
            put(TaskDatabaseHelper.COLUMN_DATE, task.date)
            put(TaskDatabaseHelper.COLUMN_TIME, task.time)
            put(TaskDatabaseHelper.COLUMN_REMINDED, if (task.isReminded) 1 else 0)
            put(TaskDatabaseHelper.COLUMN_CATEGORY, task.category)
            put(TaskDatabaseHelper.COLUMN_COMPLETED, if (task.isCompleted) 1 else 0)
        }
        return db?.insert(TaskDatabaseHelper.TABLE_TASKS, null, values) ?: -1
    }



    fun getCategoriesWithStats(): List<Category> {
        val categories = mutableListOf<Category>()

        val catCursor = db?.rawQuery(
            "SELECT DISTINCT ${TaskDatabaseHelper.COLUMN_CATEGORY} FROM ${TaskDatabaseHelper.TABLE_TASKS}",
            null
        )
        catCursor?.use { catIt ->
            while (catIt.moveToNext()) {
                val categoryName = catIt.getString(0)

                // Total tasks
                val totalCursor = db?.rawQuery(
                    "SELECT COUNT(*) FROM ${TaskDatabaseHelper.TABLE_TASKS} WHERE ${TaskDatabaseHelper.COLUMN_CATEGORY} = ?",
                    arrayOf(categoryName)
                )
                val totalTasks = totalCursor?.use {
                    if (it.moveToFirst()) it.getInt(0) else 0
                } ?: 0

                // Completed tasks
                val completedCursor = db?.rawQuery(
                    "SELECT COUNT(*) FROM ${TaskDatabaseHelper.TABLE_TASKS} WHERE ${TaskDatabaseHelper.COLUMN_CATEGORY} = ? AND ${TaskDatabaseHelper.COLUMN_COMPLETED} = 1",
                    arrayOf(categoryName)
                )
                val completedTasks = completedCursor?.use {
                    if (it.moveToFirst()) it.getInt(0) else 0
                } ?: 0

                // Latest date
                val dateCursor = db?.rawQuery(
                    "SELECT MAX(${TaskDatabaseHelper.COLUMN_DATE}) FROM ${TaskDatabaseHelper.TABLE_TASKS} WHERE ${TaskDatabaseHelper.COLUMN_CATEGORY} = ?",
                    arrayOf(categoryName)
                )
                val latestDate = dateCursor?.use {
                    if (it.moveToFirst() && !it.isNull(0)) it.getString(0) ?: "" else ""
                } ?: ""

                categories.add(Category(categoryName, totalTasks, completedTasks, latestDate))
            }
        }
        return categories
    }


    fun updateTaskCompletion(taskId: Long, isCompleted: Boolean): Int {
        val values = ContentValues().apply {
            put(TaskDatabaseHelper.COLUMN_COMPLETED, if (isCompleted) 1 else 0)
        }
        return db?.update(
            TaskDatabaseHelper.TABLE_TASKS,
            values,
            "${TaskDatabaseHelper.COLUMN_ID} = ?",
            arrayOf(taskId.toString())
        ) ?: 0
    }

    // TaskDAO.kt
    fun getAllIncompleteTasks(): List<Task> {
        val tasks = mutableListOf<Task>()
        val query = """
        SELECT * FROM ${TaskDatabaseHelper.TABLE_TASKS}
        WHERE ${TaskDatabaseHelper.COLUMN_COMPLETED} = 0
        ORDER BY ${TaskDatabaseHelper.COLUMN_DATE}, ${TaskDatabaseHelper.COLUMN_TIME}
    """.trimIndent()

        val cursor = db?.rawQuery(query, null)
        cursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(it.getColumnIndexOrThrow(TaskDatabaseHelper.COLUMN_ID))
                val name = it.getString(it.getColumnIndexOrThrow(TaskDatabaseHelper.COLUMN_NAME))
                val date = it.getString(it.getColumnIndexOrThrow(TaskDatabaseHelper.COLUMN_DATE))
                val time = it.getString(it.getColumnIndexOrThrow(TaskDatabaseHelper.COLUMN_TIME))
                val isReminded = it.getInt(it.getColumnIndexOrThrow(TaskDatabaseHelper.COLUMN_REMINDED)) == 1
                val category = it.getString(it.getColumnIndexOrThrow(TaskDatabaseHelper.COLUMN_CATEGORY))
                val isCompleted = it.getInt(it.getColumnIndexOrThrow(TaskDatabaseHelper.COLUMN_COMPLETED)) == 1

                tasks.add(Task(id, name, date, time, isReminded, category, isCompleted))
            }
        }
        return tasks
    }
}