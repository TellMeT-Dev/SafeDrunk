package com.example.safedrunk.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.safedrunk.MainActivity
import com.example.safedrunk.R
import com.example.safedrunk.model.FirebaseRepository
import com.example.safedrunk.model.RoutePoint
import com.example.safedrunk.model.RouteRepository
import com.example.safedrunk.model.UserSession
import com.example.safedrunk.model.geoMath
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Servicio en primer plano que registra la ubicación del usuario mientras
 * el bloqueo (Drunk Mode) está activo. Los puntos se guardan localmente con
 * RouteRepository y se suben a Firebase (que encola el envío si no hay red).
 */
class LocationTrackingService : android.app.Service() {

    private lateinit var fusedClient: FusedLocationProviderClient

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val location = result.lastLocation ?: return
            val point = RoutePoint(
                latitude = location.latitude,
                longitude = location.longitude,
                timeMillis = location.time
            )
            val repository = RouteRepository.get(applicationContext)
            val last = repository.route.value.points.lastOrNull()
            if (last == null || isNewPoint(last, point)) {
                repository.addPoint(point)
                UserSession.get(applicationContext).uid?.let { uid ->
                    FirebaseRepository.saveRoutePoint(uid, point)
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startAsForeground()
        requestLocationUpdates()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): android.os.IBinder? = null

    override fun onDestroy() {
        fusedClient.removeLocationUpdates(locationCallback)
        super.onDestroy()
    }

    private fun startAsForeground() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun requestLocationUpdates() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            UPDATE_INTERVAL_MILLIS
        ).build()

        try {
            fusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.w(TAG, "Sin permiso de ubicación, el seguimiento no se puede iniciar")
            stopSelf()
        }
    }

    private fun buildNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.location_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_location)
            .setContentTitle(getString(R.string.location_notification_title))
            .setContentText(getString(R.string.location_notification_text))
            .setOngoing(true)
            .setContentIntent(openAppIntent)
            .build()
    }

    private fun isNewPoint(last: RoutePoint, new: RoutePoint): Boolean {
        val timeDiff = new.timeMillis - last.timeMillis
        val distance = geoMath.distanceMeters(
            last.latitude, last.longitude, new.latitude, new.longitude
        )
        return timeDiff >= MIN_INTERVAL_MILLIS && distance >= MIN_DISTANCE_METERS
    }

    companion object {
        private const val TAG = "LocationTracking"
        private const val CHANNEL_ID = "location_tracking"
        private const val NOTIFICATION_ID = 2001
        private const val UPDATE_INTERVAL_MILLIS = 30_000L
        private const val MIN_INTERVAL_MILLIS = 25_000L
        private const val MIN_DISTANCE_METERS = 10.0

        fun start(context: Context) {
            val intent = Intent(context, LocationTrackingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, LocationTrackingService::class.java))
        }
    }
}
