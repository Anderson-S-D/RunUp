package com.example.runup.ui.theme.ui.tracking

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.runup.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.runup.data.tracking.TrackingStatus
import com.example.runup.ui.theme.ui.components.RouteMapView
import com.example.runup.ui.theme.ui.viewmodels.LiveTrackingUiState
import com.example.runup.ui.theme.ui.viewmodels.LiveTrackingViewModel
import com.example.runup.ui.theme.ui.viewmodels.TrackingSummaryUi

@Composable
fun LiveTrackingScreen(
    onStop: () -> Unit,
    viewModel: LiveTrackingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        permissionDenied = result[Manifest.permission.ACCESS_FINE_LOCATION] != true
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission(context)) {
            permissionLauncher.launch(requiredPermissions())
        }
    }

    val onStartRequested: () -> Unit = {
        if (hasLocationPermission(context)) {
            viewModel.startTracking()
        } else {
            permissionLauncher.launch(requiredPermissions())
        }
    }

    Scaffold(containerColor = Color(0xFF0D1321)) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {

            RouteMapView(
                route = uiState.route,
                followRoute = uiState.status == TrackingStatus.RECORDING,
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = stringResource(R.string.map_attribution),
                fontSize = 10.sp,
                color = Color(0xFF374151),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 100.dp, end = 12.dp)
                    .background(Color.White.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )

            TrackingTopBar(
                uiState = uiState,
                onClose = onStop,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.status == TrackingStatus.INTERRUPTED) {
                    InterruptedSessionCard(
                        uiState = uiState,
                        onResume = viewModel::resumeInterrupted,
                        onDiscard = viewModel::discardInterrupted
                    )
                } else {
                    MetricsCard(
                        uiState = uiState,
                        onStart = onStartRequested,
                        onPause = viewModel::pauseTracking,
                        onResume = viewModel::resumeTracking,
                        onFinish = viewModel::finishTracking,
                        onDismissSummary = viewModel::dismissSummary
                    )
                }
            }

            if (permissionDenied) {
                PermissionBanner(
                    onRequestPermission = { permissionLauncher.launch(requiredPermissions()) },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 320.dp)
                )
            }

            uiState.summary?.let { summary ->
                SummaryDialog(
                    summary = summary,
                    saveMessage = uiState.saveMessage,
                    isSaving = uiState.isSaving,
                    isSaveError = uiState.isSaveError,
                    onRetrySave = viewModel::retrySave,
                    onDismiss = viewModel::dismissSummary
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Overlays

@Composable
private fun TrackingTopBar(
    uiState: LiveTrackingUiState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0D1321).copy(alpha = 0.92f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(uiState.status.labelRes()),
                color = Color(0xFF10B981),
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.tracking_close),
                    tint = Color.White
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.elapsedTime,
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
            GpsBadge(uiState = uiState)
        }
    }
}

@Composable
private fun GpsBadge(uiState: LiveTrackingUiState) {
    val active = uiState.gpsActive
    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = stringResource(if (active) R.string.tracking_gps_active else R.string.tracking_gps_inactive),
            color = if (active) Color(0xFF10B981) else Color(0xFFF43F5E),
            fontWeight = FontWeight.SemiBold
        )
        uiState.accuracyMeters?.let { accuracy ->
            Text(
                text = stringResource(R.string.tracking_accuracy_format, accuracy),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun MetricsCard(
    uiState: LiveTrackingUiState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onFinish: () -> Unit,
    onDismissSummary: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBlock(stringResource(R.string.metric_distance), uiState.distanceKm, stringResource(R.string.unit_km), Color(0xFF0F766E))
                MetricBlock(stringResource(R.string.metric_pace), uiState.pace, stringResource(R.string.unit_min_per_km), Color(0xFF10B981))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBlock(stringResource(R.string.metric_calories), uiState.calories, stringResource(R.string.unit_kcal), Color(0xFFF59E0B))
                MetricBlock(stringResource(R.string.metric_met), uiState.met, stringResource(R.string.unit_mets), Color(0xFFF43F5E))
            }

            if (uiState.status == TrackingStatus.IDLE) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.tracking_start_hint),
                    color = Color.DarkGray,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            TrackingControls(
                status = uiState.status,
                onStart = onStart,
                onPause = onPause,
                onResume = onResume,
                onFinish = onFinish,
                onDismissSummary = onDismissSummary
            )
        }
    }
}

@Composable
private fun MetricBlock(label: String, value: String, unit: String, valueColor: Color) {
    Column {
        Text(text = label, color = Color.Gray)
        Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = valueColor)
        Text(text = unit, color = Color.Gray)
    }
}

@Composable
private fun TrackingControls(
    status: TrackingStatus,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onFinish: () -> Unit,
    onDismissSummary: () -> Unit
) {
    val finishColors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF43F5E))

    when (status) {
        TrackingStatus.IDLE -> Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
        ) {
            Text(stringResource(R.string.tracking_start), fontWeight = FontWeight.SemiBold)
        }

        TrackingStatus.RECORDING -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onPause, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.tracking_pause))
            }
            Button(onClick = onFinish, modifier = Modifier.weight(1f), colors = finishColors) {
                Text(stringResource(R.string.tracking_finish))
            }
        }

        TrackingStatus.PAUSED -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onResume,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text(stringResource(R.string.tracking_resume))
            }
            OutlinedButton(onClick = onFinish, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.tracking_finish))
            }
        }

        TrackingStatus.FINISHED -> Button(
            onClick = onDismissSummary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.tracking_close_summary))
        }

        TrackingStatus.INTERRUPTED -> Unit
    }
}

@Composable
private fun InterruptedSessionCard(
    uiState: LiveTrackingUiState,
    onResume: () -> Unit,
    onDiscard: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.tracking_interrupted_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F766E)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.tracking_interrupted_message,
                    uiState.distanceKm,
                    uiState.elapsedTime
                ),
                color = Color.DarkGray,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onResume,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text(stringResource(R.string.tracking_resume))
                }
                OutlinedButton(onClick = onDiscard, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.tracking_discard))
                }
            }
        }
    }
}

@Composable
private fun PermissionBanner(onRequestPermission: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.tracking_permission_message),
                color = Color(0xFF92400E),
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onRequestPermission) {
                Text(stringResource(R.string.tracking_permission_request))
            }
        }
    }
}

@Composable
private fun SummaryDialog(
    summary: TrackingSummaryUi,
    saveMessage: Int?,
    isSaving: Boolean,
    isSaveError: Boolean,
    onRetrySave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.tracking_summary_done)) }
        },
        dismissButton = if (isSaveError) {
            { TextButton(onClick = onRetrySave) { Text(stringResource(R.string.tracking_save_retry)) } }
        } else {
            null
        },
        title = { Text(stringResource(R.string.tracking_summary_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryRow(
                    stringResource(R.string.metric_distance),
                    stringResource(R.string.tracking_summary_distance_value, summary.distanceKm)
                )
                SummaryRow(stringResource(R.string.tracking_summary_duration), summary.duration)
                SummaryRow(
                    stringResource(R.string.tracking_summary_average_pace),
                    stringResource(R.string.tracking_summary_pace_value, summary.pace)
                )
                SummaryRow(
                    stringResource(R.string.tracking_summary_estimated_calories),
                    stringResource(R.string.tracking_summary_calories_value, summary.calories)
                )
                saveMessage?.let { message ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isSaving) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = stringResource(message),
                            fontSize = 13.sp,
                            color = if (isSaveError) Color(0xFFF43F5E) else Color(0xFF0F766E)
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray)
        Text(text = value, fontWeight = FontWeight.SemiBold)
    }
}

// ---------------------------------------------------------------- Utilidades

@StringRes
private fun TrackingStatus.labelRes(): Int = when (this) {
    TrackingStatus.IDLE -> R.string.tracking_status_idle
    TrackingStatus.RECORDING -> R.string.tracking_status_recording
    TrackingStatus.PAUSED -> R.string.tracking_status_paused
    TrackingStatus.INTERRUPTED -> R.string.tracking_status_interrupted
    TrackingStatus.FINISHED -> R.string.tracking_status_finished
}

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

private fun requiredPermissions(): Array<String> = buildList {
    add(Manifest.permission.ACCESS_FINE_LOCATION)
    add(Manifest.permission.ACCESS_COARSE_LOCATION)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.POST_NOTIFICATIONS)
    }
}.toTypedArray()
