package com.example.runup.ui.theme.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.runup.R
import com.example.runup.domain.model.LocationPoint
import com.example.runup.ui.theme.ui.theme.RunUpGreen
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

private const val DEFAULT_LATITUDE = 4.6533
private const val DEFAULT_LONGITUDE = -74.0836
private const val DEFAULT_ZOOM = 16.5
private const val ROUTE_WIDTH_PX = 12f
private const val FIT_BORDER_PX = 48
private const val MAX_FIT_ZOOM = 18.0

@Composable
fun RouteMapView(
    route: List<LocationPoint>,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    followRoute: Boolean = false,
    fitRoute: Boolean = false,
    showPositionMarker: Boolean = true,
    showAttribution: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setUseDataConnection(true)
            setMultiTouchControls(interactive)
            if (!interactive) {
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            }
            controller.setZoom(DEFAULT_ZOOM)
            controller.setCenter(GeoPoint(DEFAULT_LATITUDE, DEFAULT_LONGITUDE))
        }
    }

    val routePolyline = remember {
        Polyline().apply {
            outlinePaint.color = RunUpGreen.toArgb()
            outlinePaint.strokeWidth = ROUTE_WIDTH_PX
            outlinePaint.isAntiAlias = true
        }
    }

    val positionMarker = remember {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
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

    LaunchedEffect(route, followRoute, fitRoute, showPositionMarker) {
        val geoPoints = route.map { GeoPoint(it.latitude, it.longitude) }
        routePolyline.setPoints(geoPoints)

        val last = geoPoints.lastOrNull()
        positionMarker.isEnabled = showPositionMarker && last != null
        if (last != null) {
            positionMarker.position = last
            when {
                fitRoute -> mapView.fitTo(geoPoints)
                followRoute -> mapView.controller.animateTo(last)
            }
        }
        mapView.invalidate()
    }

    Box(modifier = modifier) {
        AndroidView(factory = { mapView }, modifier = Modifier.matchParentSize())

        if (!interactive) {
            Box(modifier = Modifier.matchParentSize().pointerInput(Unit) {})
        }

        if (route.isEmpty() && !interactive) {
            MapLabel(
                text = stringResource(R.string.route_map_empty),
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (showAttribution) {
            MapLabel(
                text = stringResource(R.string.map_attribution),
                modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
            )
        }
    }
}

@Composable
private fun MapLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 10.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), MaterialTheme.shapes.small)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

private fun MapView.fitTo(points: List<GeoPoint>) {
    if (points.size == 1) {
        controller.setZoom(DEFAULT_ZOOM)
        controller.setCenter(points.first())
        return
    }
    val box = BoundingBox.fromGeoPointsSafe(points)
    if (width > 0 && height > 0) {
        zoomToFit(box)
    } else {
        addOnFirstLayoutListener { _, _, _, _, _ -> zoomToFit(box) }
    }
}

private fun MapView.zoomToFit(box: BoundingBox) {
    zoomToBoundingBox(box, false, FIT_BORDER_PX)
    if (zoomLevelDouble > MAX_FIT_ZOOM) {
        controller.setZoom(MAX_FIT_ZOOM)
        controller.setCenter(box.centerWithDateLine)
    }
}
