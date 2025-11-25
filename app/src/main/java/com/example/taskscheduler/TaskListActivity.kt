package com.example.taskscheduler

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taskscheduler.adapter.CategoryAdapter
import com.example.taskscheduler.adapter.TaskAdapter
import com.example.taskscheduler.data.TaskDAO
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskListActivity : AppCompatActivity() {

    private lateinit var taskDAO: TaskDAO
    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var taskAdapter: TaskAdapter

    // 🔢 Request code to identify permission responses
    private val NOTIFICATION_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_list)

        taskDAO = TaskDAO(this)

        // ✅ REQUEST PERMISSIONS FIRST!
        requestNotificationPermission()

        setupRecyclerViews()
        getDate()
        loadData()

        findViewById<ImageView>(R.id.taskListAddButton).setOnClickListener {
            startActivity(Intent(this, CreateTaskActivity::class.java))
        }
    }

    // 🔐 REQUEST NOTIFICATION PERMISSION
    private fun requestNotificationPermission() {
        // Only needed for Android 13+ (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            // 1️⃣ Check if permission is already granted
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                // 2️⃣ Check if we should show explanation
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
                ) {
                    // User denied before, show why we need it
                    AlertDialog.Builder(this)
                        .setTitle("Notification Permission Needed")
                        .setMessage("This app needs notification permission to remind you about your tasks.")
                        .setPositiveButton("OK") { _, _ ->
                            // 3️⃣ Request the permission
                            ActivityCompat.requestPermissions(
                                this,
                                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                                NOTIFICATION_PERMISSION_CODE
                            )
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                } else {
                    // 3️⃣ First time asking, just request
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        NOTIFICATION_PERMISSION_CODE
                    )
                }
            }
            // If already granted, do nothing - permission is ready!
        }
        // For Android 12 and below, POST_NOTIFICATIONS isn't needed
    }

    // 4️⃣ HANDLE USER'S RESPONSE
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        // Check if this is our notification permission request
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // ✅ Permission granted!
                Toast.makeText(this, "Notifications enabled", Toast.LENGTH_SHORT).show()
            } else {
                // ❌ Permission denied
                Toast.makeText(
                    this,
                    "Notification permission denied. You won't receive task reminders.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun getDate() {
        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("EE, MMMM dd, yyyy", Locale.getDefault())
        val currentDate = sdf.format(calendar.time)
        findViewById<TextView>(R.id.taskListdateText).text = currentDate
    }

    private fun setupRecyclerViews() {
        // Categories (horizontal)
        val categoryRecyclerView = findViewById<RecyclerView>(R.id.categoryRecyclerView)
        categoryRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        categoryAdapter = CategoryAdapter(onCategoryClick = { category ->
            Toast.makeText(this, "Category: ${category.name}", Toast.LENGTH_SHORT).show()
        })
        categoryRecyclerView.adapter = categoryAdapter

        // Ongoing Tasks (vertical)
        val taskRecyclerView = findViewById<RecyclerView>(R.id.ongoingTasksRecyclerView)
        taskRecyclerView.layoutManager = LinearLayoutManager(this)

        taskAdapter = TaskAdapter { task ->
            taskDAO.open()
            taskDAO.updateTaskCompletion(task.id, task.isCompleted)
            taskDAO.close()
            loadData()
        }

        taskRecyclerView.adapter = taskAdapter
    }

    private fun loadData() {
        taskDAO.open()
        categoryAdapter.updateCategories(taskDAO.getCategoriesWithStats())
        taskAdapter.updateTasks(taskDAO.getAllIncompleteTasks())
        taskDAO.close()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}