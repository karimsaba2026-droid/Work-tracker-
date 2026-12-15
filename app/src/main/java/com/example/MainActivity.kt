package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.alarm.AlarmAudioPlayer
import com.example.data.TaskDatabase
import com.example.data.TaskRepository
import com.example.ui.TaskTrackerScreen
import com.example.ui.TaskViewModel
import com.example.ui.theme.TaskTrackerTheme

class MainActivity : ComponentActivity() {

  private val alarmAudioPlayer by lazy { AlarmAudioPlayer() }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = TaskDatabase.getInstance(applicationContext)
    val repository = TaskRepository(database.taskDao())

    setContent {
      TaskTrackerTheme {
        val viewModel: TaskViewModel =
          viewModel(factory = TaskViewModel.factory(repository, alarmAudioPlayer))
        TaskTrackerScreen(viewModel = viewModel)
      }
    }
  }
}
