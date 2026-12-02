package com.example.runup.ui.theme.ui.history

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.runup.R
import com.example.runup.domain.model.HistoryPeriod
import com.example.runup.ui.theme.ui.components.RouteMapView
import com.example.runup.ui.theme.ui.viewmodels.HistoryActivityUi
import com.example.runup.ui.theme.ui.viewmodels.HistoryViewModel

@Composable
fun HistoryScreen(viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    Scaffold(
        containerColor = Color(0xFF0D1321)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(20.dp)
                .fillMaxSize()
        ) {
            Text(
                text = stringResource(R.string.history_title),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                PeriodButton(
                    labelRes = R.string.history_period_week,
                    selected = uiState.selectedPeriod == HistoryPeriod.WEEK,
                    onClick = { viewModel.onPeriodSelected(HistoryPeriod.WEEK) }
                )
                PeriodButton(
                    labelRes = R.string.history_period_month,
                    selected = uiState.selectedPeriod == HistoryPeriod.MONTH,
                    onClick = { viewModel.onPeriodSelected(HistoryPeriod.MONTH) }
                )
                PeriodButton(
                    labelRes = R.string.history_period_year,
                    selected = uiState.selectedPeriod == HistoryPeriod.YEAR,
                    onClick = { viewModel.onPeriodSelected(HistoryPeriod.YEAR) }
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            val errorMessage = uiState.errorMessage
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF10B981))
                }
            } else if (errorMessage != null) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(errorMessage),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        TextButton(onClick = viewModel::refresh) {
                            Text(stringResource(R.string.profile_retry), color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(uiState.summaryTitleRes),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryCard(
                        label = stringResource(R.string.metric_distance),
                        value = uiState.distanceKm,
                        unit = stringResource(R.string.unit_km),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        label = stringResource(R.string.metric_time),
                        value = uiState.duration,
                        unit = null,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.history_recent_activities),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (uiState.activities.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.empty_history),
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.activities, key = { it.id }) { activity ->
                            ActivityCard(activity)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityCard(activity: HistoryActivityUi) {
    val routeDescription = stringResource(R.string.history_route_map)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = activity.dateLabelRes?.let { stringResource(it) } ?: activity.dateLabel,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(12.dp))

            RouteMapView(
                route = activity.route,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .semantics { contentDescription = routeDescription },
                interactive = false,
                followRoute = false,
                fitRoute = true,
                showPositionMarker = false,
                showAttribution = true
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ActivityMetric(
                    labelRes = R.string.metric_distance,
                    value = activity.distanceKm,
                    unitRes = R.string.unit_km
                )
                ActivityMetric(
                    labelRes = R.string.metric_time,
                    value = activity.duration,
                    unitRes = null
                )
                ActivityMetric(
                    labelRes = R.string.metric_calories,
                    value = activity.calories,
                    unitRes = R.string.unit_kcal
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(
    label: String,
    value: String,
    unit: String?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = label, color = Color(0xFF10B981), fontSize = 12.sp)
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            unit?.let { Text(text = it, color = Color.Gray) }
        }
    }
}

@Composable
private fun ActivityMetric(
    @StringRes labelRes: Int,
    value: String,
    @StringRes unitRes: Int?
) {
    Column {
        Text(text = stringResource(labelRes), color = Color.Gray, fontSize = 12.sp)
        Text(text = value, fontWeight = FontWeight.Bold, color = Color(0xFF0F766E))
        unitRes?.let {
            Text(text = stringResource(it), color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PeriodButton(
    @StringRes labelRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
        ) {
            Text(stringResource(labelRes))
        }
    } else {
        TextButton(onClick = onClick) {
            Text(stringResource(labelRes), color = Color.Gray)
        }
    }
}
