package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.db.RoutineEntity

@Composable
fun RoutinesDialog(viewModel: VoiceViewModel, onDismiss: () -> Unit) {
    val routines by viewModel.allRoutines.collectAsState(initial = emptyList())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Saved Routines") },
        text = {
            if (routines.isEmpty()) {
                Text("No routines found. Tell Jarvis to create one!")
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(routines) { routine ->
                        RoutineItem(
                            routine = routine,
                            onDelete = { viewModel.deleteRoutine(routine.id) },
                            onTest = { /* TODO: test routine */ }
                        )
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun RoutineItem(routine: RoutineEntity, onDelete: () -> Unit, onTest: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(routine.routineName, fontWeight = FontWeight.Bold)
            Text("Triggers on: \"${routine.triggerPhrase}\"", style = MaterialTheme.typography.bodySmall)
            Text("Actions: ${routine.actionsJson}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
        }
        IconButton(onClick = onTest) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Test Routine")
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete Routine", tint = MaterialTheme.colorScheme.error)
        }
    }
}
