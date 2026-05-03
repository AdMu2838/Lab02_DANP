package com.devgarden.habittracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devgarden.habittracker.ui.theme.HabitTrackerTheme

@Composable
fun HabitTrackerScreen(
    viewModel: HabitsViewModel
) {
    val state by viewModel.uiState.collectAsState()

    HabitTrackerContent(
        state = state,
        onInputChange = viewModel::onInputChanged,
        onAddHabit = viewModel::addHabit,
        onFilterChange = viewModel::onFilterChanged,
        onToggleHabit = viewModel::toggleHabitCompletion,
        onDeleteHabit = viewModel::deleteHabit
    )
}

@Composable
fun HabitTrackerContent(
    state: HabitsScreenState,
    onInputChange: (String) -> Unit,
    onAddHabit: () -> Unit,
    onFilterChange: (HabitFilter) -> Unit,
    onToggleHabit: (Long, Boolean) -> Unit,
    onDeleteHabit: (Long) -> Unit
) {
    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Habit Tracker",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Persistencia, historial, rachas y filtros en tiempo real.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                SummaryCard(
                    completedCount = state.completedCount,
                    totalHabits = state.totalHabits,
                    progress = state.progress
                )
            }

            item {
                AddHabitCard(
                    inputText = state.inputText,
                    onInputChange = onInputChange,
                    onAddHabit = onAddHabit
                )
            }

            item {
                FilterRow(
                    selectedFilter = state.selectedFilter,
                    onFilterChange = onFilterChange
                )
            }

            item {
                HistorySection(history = state.history)
            }

            item {
                Text(
                    text = "Tus hábitos",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (state.habits.isEmpty()) {
                item {
                    EmptyState()
                }
            } else {
                items(state.habits, key = { it.id }) { habit ->
                    HabitItem(
                        habit = habit,
                        onToggle = { checked -> onToggleHabit(habit.id, checked) },
                        onDelete = { onDeleteHabit(habit.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    completedCount: Int,
    totalHabits: Int,
    progress: Float
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Progreso de hoy",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "$completedCount / $totalHabits completados",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AddHabitCard(
    inputText: String,
    onInputChange: (String) -> Unit,
    onAddHabit: () -> Unit
) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Nuevo hábito",
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Escribe un hábito") },
                    singleLine = true
                )
                Button(
                    onClick = onAddHabit,
                    enabled = inputText.isNotBlank()
                ) {
                    Text("Agregar")
                }
            }
        }
    }
}

@Composable
private fun FilterRow(
    selectedFilter: HabitFilter,
    onFilterChange: (HabitFilter) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selectedFilter == HabitFilter.ALL,
            onClick = { onFilterChange(HabitFilter.ALL) },
            label = { Text("Todos") }
        )
        FilterChip(
            selected = selectedFilter == HabitFilter.COMPLETED,
            onClick = { onFilterChange(HabitFilter.COMPLETED) },
            label = { Text("Completados") }
        )
        FilterChip(
            selected = selectedFilter == HabitFilter.PENDING,
            onClick = { onFilterChange(HabitFilter.PENDING) },
            label = { Text("Pendientes") }
        )
    }
}

@Composable
private fun HistorySection(history: List<DaySummaryUi>) {
    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Historial de 7 días",
                style = MaterialTheme.typography.titleMedium
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(history, key = { it.dayKey }) { day ->
                    DaySummaryItem(day)
                }
            }
        }
    }
}

@Composable
private fun DaySummaryItem(day: DaySummaryUi) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = day.label,
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = "${day.completedCount}/${day.totalHabits}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HabitItem(
    habit: HabitUiModel,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val containerColor = if (habit.isCompletedToday) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (habit.isCompletedToday) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = habit.isCompletedToday,
                onCheckedChange = onToggle
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = habit.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (habit.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None,
                        color = contentColor
                    )
                )
                Text(
                    text = "Racha actual: ${habit.currentStreak} · Mejor racha: ${habit.bestStreak}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor
                )
            }
            TextButton(onClick = onDelete) {
                Text("Eliminar")
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Card {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Todavía no tienes hábitos. Agrega tu primero arriba.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HabitTrackerContentPreview() {
    HabitTrackerTheme {
        Surface {
            HabitTrackerContent(
                state = HabitsScreenState(
                    inputText = "",
                    selectedFilter = HabitFilter.ALL,
                    habits = listOf(
                        HabitUiModel(1, "Tomar agua", true, 4, 7),
                        HabitUiModel(2, "Caminar 20 min", false, 2, 5)
                    ),
                    history = listOf(
                        DaySummaryUi(1, "Lun 01/01", 1, 2),
                        DaySummaryUi(2, "Mar 02/01", 2, 2)
                    ),
                    completedCount = 1,
                    totalHabits = 2,
                    progress = 0.5f
                ),
                onInputChange = {},
                onAddHabit = {},
                onFilterChange = {},
                onToggleHabit = { _, _ -> },
                onDeleteHabit = {}
            )
        }
    }
}




