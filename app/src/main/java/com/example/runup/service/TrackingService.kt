package com.example.runup.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.runup.MainActivity
import com.example.runup.R
import com.example.runup.data.tracking.LocationSample
import com.example.runup.data.tracking.TrackingRepository
import com.example.runup.data.tracking.TrackingStatus
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Servicio en primer plano de tipo `location`.
 *
 * No decide el ciclo de vida de la sesión: solo bombea ubicaciones mientras la
 * sesión está en RECORDING y se detiene cuando pasa a FINISHED/IDLE.
 */
class TrackingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private lateinit var repository: TrackingRepository
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var observer: Job? = null
    private var updatesRequested = false
    private var lastNotifiedDistance = -1.0

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            val sample = LocationSample(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else -1f,
                timestampMillis = location.time.takeIf { it > 0 } ?: System.currentTimeMillis()
            )
            serviceScope.launch { repository.onLocation(sample) }
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = TrackingRepository.get(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        createNotificationChannel()
        try {
            startForegroundCompat(buildNotification(TrackingStatus.RECORDING))
        } catch (_: SecurityException) {
            // Sin permiso de ubicación el sistema no deja crear un FGS de tipo
            // location: se cierra el servicio en lugar de dejar la app caída.
            stopSelf()
            return
        }

        observer = serviceScope.launch {
            repository.snapshot.collectLatest { snapshot ->
                when (snapshot.status) {
                    TrackingStatus.RECORDING -> {
                        ensureLocationUpdates()
                        refreshNotification(snapshot.status, snapshot.distanceMeters)
                    }

                    TrackingStatus.PAUSED -> {
                        stopLocationUpdates()
                        refreshNotification(snapshot.status, snapshot.distanceMeters)
                    }

                    TrackingStatus.IDLE, TrackingStatus.FINISHED -> stopSelf()

                    // Nunca debería arrancar en este estado; se resuelve desde la UI.
                    TrackingStatus.INTERRUPTED -> stopSelf()
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            serviceScope.launch { repository.finish() }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopLocationUpdates()
        observer?.cancel()
        serviceScope.cancel()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun ensureLocationUpdates() {
        if (updatesRequested) return

        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted) {
            // Sin permiso no se puede registrar: se pausa y se deja la sesión
            // recuperable en lugar de cerrarla con datos falsos.
            serviceScope.launch { repository.pause() }
            stopSelf()
            return
        }

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            UPDATE_INTERVAL_MS
        )
            .setMinUpdateIntervalMillis(UPDATE_INTERVAL_MS)
            .setMinUpdateDistanceMeters(0f)
            .setMaxUpdateDelayMillis(UPDATE_INTERVAL_MS * 2)
            .setWaitForAccurateLocation(false)
            .build()

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback,
            Looper.getMainLooper()
        )
        updatesRequested = true
    }

    private fun stopLocationUpdates() {
        if (!updatesRequested) return
        fusedLocationClient.removeLocationUpdates(locationCallback)
        updatesRequested = false
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.tracking_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.tracking_channel_description)
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(status: TrackingStatus): Notification {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopTracking = PendingIntent.getService(
            this,
            1,
            Intent(this, TrackingService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = if (status == TrackingStatus.PAUSED) {
            getString(R.string.tracking_notification_paused)
        } else {
            getString(R.string.tracking_notification_recording)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle(getString(R.string.tracking_notification_title))
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setContentIntent(openApp)
            .addAction(0, getString(R.string.tracking_notification_stop), stopTracking)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun startForegroundCompat(notification: Notification) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
    }

    /** Evita reescribir la notificación por cada punto (cada ~1 s). */
    private fun refreshNotification(status: TrackingStatus, distanceMeters: Double) {
        if (abs(distanceMeters - lastNotifiedDistance) < NOTIFICATION_DISTANCE_STEP) return
        lastNotifiedDistance = distanceMeters

        val notification = buildNotification(status)
        if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
            try {
                NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
            } catch (_: SecurityException) {
                // Sin POST_NOTIFICATIONS: la notificación del servicio sigue viva.
            }
        } else {
            startForegroundCompat(notification)
        }
    }

    companion object {
        private const val CHANNEL_ID = "tracking"
        private const val NOTIFICATION_ID = 1001
        private const val UPDATE_INTERVAL_MS = 1_000L
        private const val NOTIFICATION_DISTANCE_STEP = 25.0
        private const val ACTION_STOP = "com.example.runup.action.STOP_TRACKING"

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, TrackingService::class.java)
            )
        }
    }
}
