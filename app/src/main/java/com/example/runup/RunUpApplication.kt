package com.example.runup

import android.app.Application
import android.os.Build
import com.example.runup.data.tracking.TrackingRepository
import com.example.runup.di.AppContainer
import org.osmdroid.config.Configuration
import java.io.File

/**
 * Configura osmdroid (User-Agent e rutas de caché propias) y arranca la
 * restauración de sesiones que quedaron sin terminar.
 */
class RunUpApplication : Application() {

    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()

        Configuration.getInstance().apply {
            // Política de uso de teselas de OSM: identificar la app.
            userAgentValue = tileUserAgent()
            osmdroidBasePath = File(filesDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid-tiles")
        }

        // Al crear el repositorio se buscan sesiones en estado no finalizado.
        TrackingRepository.get(this)
    }

    private fun tileUserAgent(): String {
        val versionName = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }
            .getOrNull() ?: DEFAULT_VERSION
        return "$APP_NAME/$versionName (Android ${Build.VERSION.RELEASE})"
    }

    private companion object {
        const val APP_NAME = "RunUp"
        const val DEFAULT_VERSION = "1.0"
    }
}
