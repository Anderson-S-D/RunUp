package com.example.runup.ui.theme.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.runup.R
import com.example.runup.ui.theme.ui.viewmodels.DashboardViewModel

@Composable
fun DashboardScreen(
    onStartActivity: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            Text(stringResource(R.string.dashboard_greeting, uiState.userName), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.dashboard_ready_message), color = Color.LightGray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF43F5E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(140.dp)
            ) {
                Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(stringResource(R.string.dashboard_current_streak), color = Color.White)
                        Text(uiState.streakDays.toString(), color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.dashboard_days), color = Color.White)
                        Text(stringResource(R.string.dashboard_streak_encouragement), color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F766E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.dashboard_today_recommendation), color = Color.LightGray, fontSize = 12.sp)
                    Text(stringResource(uiState.recommendationTitleRes), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(uiState.recommendationDescriptionRes), color = Color.White, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(stringResource(R.string.dashboard_quick_summary), color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                item { MetricCard(stringResource(R.string.metric_distance), uiState.distanceKm, stringResource(R.string.unit_km)) }
                item { MetricCard(stringResource(R.string.metric_time), uiState.duration, stringResource(R.string.unit_hms)) }
                item { MetricCard(stringResource(R.string.metric_calories), uiState.calories, stringResource(R.string.unit_kcal)) }
                item { MetricCard(stringResource(R.string.metric_load_met), uiState.metMinutes, stringResource(R.string.unit_umet)) }
            }

            Button(
                onClick = onStartActivity,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(stringResource(R.string.dashboard_start_activity), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, unit: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.Gray, fontSize = 12.sp)
            Text(value, color = Color.Black, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(unit, color = Color.Gray, fontSize = 12.sp)
        }
    }
}
