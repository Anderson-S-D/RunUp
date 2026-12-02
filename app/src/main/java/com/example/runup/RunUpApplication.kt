package com.example.runup

import android.app.Application
import com.example.runup.data.tracking.TrackingRepository
import org.osmdroid.config.Configuration
import java.io.File

/**
 * Configura osmdroid (User-Agent e rutas de caché propias) y arranca la
 * restauración de sesiones que quedaron sin terminar.
 */
class RunUpApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        Configuration.getInstance().apply {
            // Política de uso de teselas de OSM: identificar la app.
            userAgentValue = packageName
            osmdroidBasePath = File(filesDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid-tiles")
        }

        // Al crear el repositorio se buscan sesiones en estado no finalizado.
        TrackingRepository.get(this)
    }
}
