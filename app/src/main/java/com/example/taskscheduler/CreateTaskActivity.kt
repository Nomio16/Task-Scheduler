package com.example.taskscheduler
// CreateTaskActivity.kt
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.example.taskscheduler.R
import com.example.taskscheduler.ReminderReceiver
import com.example.taskscheduler.data.TaskDAO
import com.example.taskscheduler.model.Task
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class CreateTaskActivity : AppCompatActivity() {

    private lateinit var taskDAO: TaskDAO
    private var selectedDateInMillis: Long = 0
    private var selectedHour: Int = 0
    private var selectedMinute: Int = 0

    private val TAG = "CreateTaskActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate started")
        try{
            setContentView(R.layout.activity_create_task)
            Log.d(TAG, "Layout set successfully")

            taskDAO = TaskDAO(this)
            Log.d(TAG, "TaskDAO initialized")

            initViews()
            setupCurrentDateTime()

            Log.d(TAG, "onCreate completed successfully")
        }
        catch (e: Exception) {
            Log.e(TAG, "Error in onCreate", e)
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initViews() {
        // Back button
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            finish()
        }

        // Calendar card click
        findViewById<ImageView>(R.id.dateIcon).setOnClickListener {
            showDatePicker()
        }

        // Time card click
        findViewById<ImageView>(R.id.timeIcon).setOnClickListener {
            showTimePicker()
        }

        // Create button
        findViewById<android.widget.Button>(R.id.createTaskButton).setOnClickListener {
            saveTask()
        }
    }

    private fun setupCurrentDateTime() {
        val calendar = Calendar.getInstance()
        selectedDateInMillis = calendar.timeInMillis
        selectedHour = calendar.get(Calendar.HOUR_OF_DAY)
        selectedMinute = calendar.get(Calendar.MINUTE)

        updateDateDisplay()
        updateTimeDisplay()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                selectedDateInMillis = calendar.timeInMillis
                updateDateDisplay()

                // Optional: Auto-enable reminder when date is set
                // findViewById<SwitchCompat>(R.id.remindSwitch).isChecked = true
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                selectedHour = hourOfDay
                selectedMinute = minute
                updateTimeDisplay()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true // 24-hour format
        ).show()
    }

    private fun updateDateDisplay() {
        val sdf = SimpleDateFormat("EE, MMMM dd, yyyy", Locale.getDefault())
        findViewById<android.widget.TextView>(R.id.selectedDate).text = sdf.format(Date(selectedDateInMillis))
    }

    private fun updateTimeDisplay() {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
        }
        findViewById<android.widget.TextView>(R.id.selectedTime).text = sdf.format(calendar.time)
    }

    private fun saveTask() {
        val name = findViewById<TextInputEditText>(R.id.nameInput).text.toString().trim()
        val category = getSelectedCategory()
        val isReminded = findViewById<SwitchCompat>(R.id.remindSwitch).isChecked

        if (name.isEmpty()) {
            Toast.makeText(this, "Task name is required", Toast.LENGTH_SHORT).show()
            return
        }

        // Format date as "yyyy-MM-dd" for database consistency
        val sdfDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateStr = sdfDate.format(selectedDateInMillis)

        // Format time as "HH:mm"
        val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())
        val calendar = Calendar.getInstance().apply {
            timeInMillis = selectedDateInMillis
            set(Calendar.HOUR_OF_DAY, selectedHour)
            set(Calendar.MINUTE, selectedMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val timeStr = sdfTime.format(calendar.time)

        val newTask = Task(
            name = name,
            date = dateStr,
            time = timeStr,
            isReminded = isReminded,
            category = category
        )

        taskDAO.open()
        val id = taskDAO.insertTask(newTask)
        taskDAO.close()

        if (id != -1L) {
            // ✅ Schedule reminder if enabled
            if (isReminded) {
                scheduleReminder(calendar.timeInMillis, name)
            }
            Toast.makeText(this, "Task created!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to save task", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getSelectedCategory(): String {
        val chipGroup = findViewById<ChipGroup>(R.id.categoryChipGroup)
        return when (chipGroup.checkedChipId) {
            R.id.chipWork -> "Work"
            R.id.chipStudy -> "Study"
            else -> "Life"
        }
    }

    // 🔔 Schedule a system notification using AlarmManager
    private fun scheduleReminder(reminderTimeMillis: Long, taskName: String) {
        if (reminderTimeMillis <= System.currentTimeMillis()) return

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("task_name", taskName)
            putExtra("notification_id", System.currentTimeMillis().toInt())
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Check if exact alarms are allowed
            if (!alarmManager.canScheduleExactAlarms()) {
                // Redirect user to settings to allow exact alarms
                val intentSettings = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                startActivity(intentSettings)
                return
            }
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminderTimeMillis, pendingIntent)
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, reminderTimeMillis, pendingIntent)
        }
    }

}