package com.devgarden.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.devgarden.habittracker.ui.theme.HabitTrackerTheme
import com.devgarden.habittracker.ui.HabitTrackerScreen
import com.devgarden.habittracker.ui.HabitsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(
            this,
            HabitsViewModel.provideFactory(applicationContext)
        )[HabitsViewModel::class.java]
        setContent {
            HabitTrackerTheme {
                HabitTrackerApp(viewModel)
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun HabitTrackerApp(viewModel: HabitsViewModel) {
    HabitTrackerScreen(viewModel = viewModel)
}