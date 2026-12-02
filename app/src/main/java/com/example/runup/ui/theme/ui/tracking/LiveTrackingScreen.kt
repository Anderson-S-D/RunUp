package com.example.runup.ui.theme.ui.tracking

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.runup.data.tracking.TrackingStatus
import com.example.runup.ui.theme.ui.viewmodels.LiveTrackingUiState
import com.example.runup.ui.theme.ui.viewmodels.LiveTrackingViewModel
import com.example.runup.ui.theme.ui.viewmodels.RoutePoint
import com.example.runup.ui.theme.ui.viewmodels.TrackingSummaryUi
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

private const val DEFAULT_LATITUDE = 4.6533
private const val DEFAULT_LONGITUDE = -74.0836
private const val DEFAULT_ZOOM = 16.5
private const val ROUTE_COLOR = 0xFF10B981.toInt()
private const val ROUTE_WIDTH_PX = 12f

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

            OsmMap(
                route = uiState.route,
                followUser = uiState.status == TrackingStatus.RECORDING,
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = "© OpenStreetMap",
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

// ---------------------------------------------------------------- Mapa

@Composable
private fun OsmMap(
    route: List<RoutePoint>,
    followUser: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setUseDataConnection(true)
            controller.setZoom(DEFAULT_ZOOM)
            controller.setCenter(GeoPoint(DEFAULT_LATITUDE, DEFAULT_LONGITUDE))
        }
    }

    val routePolyline = remember {
        Polyline().apply {
            outlinePaint.color = ROUTE_COLOR
            outlinePaint.strokeWidth = ROUTE_WIDTH_PX
            outlinePaint.isAntiAlias = true
        }
    }

    val positionMarker = remember {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            isEnabled = false
        }
    }

    DisposableEffect(mapView) {
        mapView.overlays.add(routePolyline)
        mapView.overlays.add(positionMarker)
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(route, followUser) {
        val geoPoints = route.map { GeoPoint(it.latitude, it.longitude) }
        routePolyline.setPoints(geoPoints)

        val last = geoPoints.lastOrNull()
        if (last != null) {
            positionMarker.position = last
            positionMarker.isEnabled = true
            if (followUser) mapView.controller.animateTo(last)
        }
        mapView.invalidate()
    }

    AndroidView(factory = { mapView }, modifier = modifier)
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
                text = uiState.status.label(),
                color = Color(0xFF10B981),
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cerrar pantalla de seguimiento",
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
            text = if (active) "GPS ●" else "GPS ○",
            color = if (active) Color(0xFF10B981) else Color(0xFFF43F5E),
            fontWeight = FontWeight.SemiBold
        )
        uiState.accuracyLabel?.let { accuracy ->
            Text(text = accuracy, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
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
                MetricBlock("Distancia", uiState.distanceKm, "km", Color(0xFF0F766E))
                MetricBlock("Ritmo", uiState.pace, "min/km", Color(0xFF10B981))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBlock("Calorías", uiState.calories, "kcal", Color(0xFFF59E0B))
                MetricBlock("MET", uiState.met, "METs", Color(0xFFF43F5E))
            }

            if (uiState.status == TrackingStatus.IDLE) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Presiona Iniciar para registrar tu ruta con GPS.",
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
            Text("Iniciar actividad", fontWeight = FontWeight.SemiBold)
        }

        TrackingStatus.RECORDING -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onPause, modifier = Modifier.weight(1f)) {
                Text("Pausar")
            }
            Button(onClick = onFinish, modifier = Modifier.weight(1f), colors = finishColors) {
                Text("Finalizar")
            }
        }

        TrackingStatus.PAUSED -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onResume,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("Reanudar")
            }
            OutlinedButton(onClick = onFinish, modifier = Modifier.weight(1f)) {
                Text("Finalizar")
            }
        }

        TrackingStatus.FINISHED -> Button(
            onClick = onDismissSummary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar resumen")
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
                text = "Sesión sin terminar",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F766E)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Encontramos una actividad que no se cerró (la app se detuvo o el " +
                    "teléfono apagó el proceso). Llevas ${uiState.distanceKm} km en " +
                    "${uiState.elapsedTime}.",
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
                    Text("Reanudar")
                }
                OutlinedButton(onClick = onDiscard, modifier = Modifier.weight(1f)) {
                    Text("Descartar")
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
                text = "Sin permiso de ubicación no podemos dibujar tu ruta.",
                color = Color(0xFF92400E),
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onRequestPermission) {
                Text("Permitir ubicación")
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
            TextButton(onClick = onDismiss) { Text("Listo") }
        },
        dismissButton = if (isSaveError) {
            { TextButton(onClick = onRetrySave) { Text(stringResource(R.string.tracking_save_retry)) } }
        } else {
            null
        },
        title = { Text("Actividad finalizada") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryRow("Distancia", "${summary.distanceKm} km")
                SummaryRow("Duración", summary.duration)
                SummaryRow("Ritmo medio", "${summary.pace} min/km")
                SummaryRow("Calorías estimadas", "${summary.calories} kcal")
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

private fun TrackingStatus.label(): String = when (this) {
    TrackingStatus.IDLE -> "Listo para empezar"
    TrackingStatus.RECORDING -> "Actividad en curso"
    TrackingStatus.PAUSED -> "Actividad en pausa"
    TrackingStatus.INTERRUPTED -> "Sesión sin terminar"
    TrackingStatus.FINISHED -> "Actividad finalizada"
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
