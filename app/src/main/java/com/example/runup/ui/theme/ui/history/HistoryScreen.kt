package com.example.runup.ui.theme.ui.history


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.runup.domain.model.HistoryPeriod
import com.example.runup.ui.theme.ui.viewmodels.HistoryViewModel

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            Text("Historial", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                PeriodButton(
                    label = "Semana",
                    selected = uiState.selectedPeriod == HistoryPeriod.WEEK,
                    onClick = { viewModel.onPeriodSelected(HistoryPeriod.WEEK) }
                )
                PeriodButton(
                    label = "Mes",
                    selected = uiState.selectedPeriod == HistoryPeriod.MONTH,
                    onClick = { viewModel.onPeriodSelected(HistoryPeriod.MONTH) }
                )
                PeriodButton(
                    label = "Año",
                    selected = uiState.selectedPeriod == HistoryPeriod.YEAR,
                    onClick = { viewModel.onPeriodSelected(HistoryPeriod.YEAR) }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text(uiState.summaryTitle, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Distancia", color = Color(0xFF10B981), fontSize = 12.sp)
                        Text(uiState.distanceKm, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("km", color = Color.Gray)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Tiempo", color = Color.Gray, fontSize = 12.sp)
                        Text(uiState.duration, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("h:m:s", color = Color.Gray)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text("Actividades recientes", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.activities.isEmpty()) {
                Text("Aún no hay actividades registradas.", color = Color.Gray, fontSize = 14.sp)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.activities, key = { it.id }) { activity ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(activity.dateLabel, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Text(
                                        "${activity.distanceKm} km • ${activity.duration} • ${activity.calories} kcal",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(">", color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeriodButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
        ) {
            Text(label)
        }
    } else {
        TextButton(onClick = onClick) {
            Text(label, color = Color.Gray)
        }
    }
}
