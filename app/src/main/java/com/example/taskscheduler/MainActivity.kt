package com.example.taskscheduler

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.taskscheduler.R

class MainActivity : AppCompatActivity() {

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_main)

            findViewById<android.widget.Button>(R.id.getStartedButton).setOnClickListener {
                startActivity(Intent(this, TaskListActivity::class.java))
                finish()
            }
        }
    }
