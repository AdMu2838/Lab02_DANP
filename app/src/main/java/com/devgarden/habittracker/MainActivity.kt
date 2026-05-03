package com.devgarden.habittracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.devgarden.habittracker.ui.theme.HabitTrackerTheme
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

data class Habit(
    val id: Int,
    val title: String,
    val isCompletedToday: Boolean
)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitTrackerTheme {
                HabitTrackerApp()
            }
        }
    }
}
@Composable
fun TituloApp() {
    Text(
        text = "Gestor de Tareas",
        style =
            MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary
    )
}
@Preview(showBackground = true)
@Composable
fun PreviewApp() {
    MaterialTheme {
        HabitTrackerApp()
    }
}
@Composable
fun HabitItem(
    habit: Habit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.weight(1f)) {
            Checkbox(
                checked = habit.isCompletedToday,
                onCheckedChange = onToggle
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = habit.title,
                style = if (habit.isCompletedToday)
                    MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                else
                    MaterialTheme.typography.bodyLarge
            )
        }
        Button(onClick = onDelete) {
            Text("Eliminar")
        }
    }
}

@Composable
fun HabitTrackerApp() {
    var input by remember { mutableStateOf("") }
    val habits = remember {
        mutableStateListOf<Habit>() }
// Cálculo derivado (recomposición inteligente)
    val completedCount = habits.count {
        it.isCompletedToday }
    val progress = if (habits.isNotEmpty()) {
        completedCount.toFloat() / habits.size
    } else 0f
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Habit Tracker",
            style =
                MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))
// Barra de progreso
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Progreso: ${(progress *
                100).toInt()}%")
        Spacer(modifier = Modifier.height(16.dp))
// Input
        Row {
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Nuevo hábito") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (input.isNotBlank()) {
                    habits.add(

                        Habit(
                            id = habits.size,
                            title = input,
                            isCompletedToday = false
                        )
                    )
                    input = ""
                }
            }) {
                Text("Agregar")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(habits, key = { it.id }) { habit ->
                HabitItem(
                    habit = habit,
                    onToggle = { checked ->
                        val index = habits.indexOf(habit)
                        if (index != -1) {
                            habits[index] =
                                habit.copy(isCompletedToday = checked)
                        }
                    },
                    onDelete = {
                        habits.remove(habit)
                    }
                )
            }
        }
    }
}