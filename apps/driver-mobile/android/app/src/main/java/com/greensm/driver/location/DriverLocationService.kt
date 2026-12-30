package com.greensm.driver.location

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
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.HandlerThread
import android.os.IBinder
import android.util.Log

class DriverLocationService : Service(), LocationListener {
  private lateinit var locationManager: LocationManager
  private lateinit var locationDatabase: LocationDatabase
  private lateinit var locationThread: HandlerThread
  private var activeSessionId: String? = null

  override fun onCreate() {
    super.onCreate()
    locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    locationDatabase = LocationDatabase(applicationContext)
    locationThread = HandlerThread("green-sm-driver-location").apply { start() }
    isRunning = true
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      clearActiveSession()
      stopSelf()
      return START_NOT_STICKY
    }

    val requestedSessionId = intent?.getStringExtra(EXTRA_SESSION_ID)
      ?: getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY_ACTIVE_SESSION, null)

    if (requestedSessionId.isNullOrBlank()) {
      stopSelf()
      return START_NOT_STICKY
    }

    if (!hasLocationPermission()) {
      Log.e(TAG, "Location permission is not granted")
      stopSelf()
      return START_NOT_STICKY
    }

    activeSessionId = requestedSessionId
    getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_ACTIVE_SESSION, requestedSessionId)
      .apply()

    try {
      val notification = buildNotification()
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(
          NOTIFICATION_ID,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION,
        )
      } else {
        startForeground(NOTIFICATION_ID, notification)
      }
      requestLocationUpdates()
    } catch (exception: SecurityException) {
      Log.e(TAG, "Location permission was revoked while starting the service", exception)
      clearActiveSession()
      stopSelf()
      return START_NOT_STICKY
    } catch (exception: RuntimeException) {
      Log.e(TAG, "Unable to start the location foreground service", exception)
      clearActiveSession()
      stopSelf()
      return START_NOT_STICKY
    }

    return START_STICKY
  }

  private fun requestLocationUpdates() {
    if (!hasLocationPermission()) {
      throw SecurityException("Location permission is not granted")
    }

    val provider = when {
      locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
      locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
      else -> null
    } ?: throw IllegalStateException("No enabled location provider is available")

    locationManager.requestLocationUpdates(
      provider,
      LOCATION_INTERVAL_MS,
      MIN_DISTANCE_METERS,
      this,
      locationThread.looper,
    )
  }

  override fun onLocationChanged(location: Location) {
    val sessionId = activeSessionId ?: return
    if (!hasLocationPermission()) {
      Log.w(TAG, "Location permission was revoked while tracking")
      clearActiveSession()
      stopSelf()
      return
    }

    val now = System.currentTimeMillis()
    if (location.time <= 0L || location.time < now - MAX_LOCATION_AGE_MS || location.time > now + MAX_FUTURE_CLOCK_SKEW_MS) {
      Log.w(TAG, "Discarding a location sample outside the accepted time window")
      return
    }
    if (!location.hasAccuracy() || location.accuracy < 0f || location.accuracy > MAX_ACCEPTED_ACCURACY_METERS) {
      Log.w(TAG, "Discarding a location sample with insufficient accuracy")
      return
    }

    try {
      locationDatabase.append(sessionId, location)
    } catch (exception: RuntimeException) {
      Log.e(TAG, "Unable to persist a location sample", exception)
    }
  }

  override fun onProviderDisabled(provider: String) {
    Log.w(TAG, "Location provider disabled: $provider")
  }

  override fun onProviderEnabled(provider: String) = Unit

  @Deprecated("Deprecated by Android; retained for platform callback compatibility")
  override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onDestroy() {
    runCatching { locationManager.removeUpdates(this) }
    activeSessionId = null
    isRunning = false
    locationDatabase.close()
    locationThread.quitSafely()
    super.onDestroy()
  }

  private fun clearActiveSession() {
    activeSessionId = null
    getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
      .edit()
      .remove(KEY_ACTIVE_SESSION)
      .apply()
  }

  private fun hasLocationPermission(): Boolean {
    val fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "Driver location sharing",
        NotificationManager.IMPORTANCE_LOW,
      ).apply {
        description = "Visible while you are Online and sharing your location"
      }
      getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }
  }

  private fun buildNotification(): Notification {
    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      Notification.Builder(this, CHANNEL_ID)
    } else {
      @Suppress("DEPRECATION")
      Notification.Builder(this)
    }
    val stopIntent = Intent(this, DriverLocationService::class.java).setAction(ACTION_STOP)
    val stopPendingIntent = PendingIntent.getService(
      this,
      STOP_REQUEST_CODE,
      stopIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    return builder
      .setSmallIcon(android.R.drawable.ic_menu_mylocation)
      .setContentTitle("Green SM Driver is Online")
      .setContentText("Location sharing is active. Go Offline to stop.")
      .setOngoing(true)
      .setCategory(Notification.CATEGORY_SERVICE)
      .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Go Offline", stopPendingIntent)
      .build()
  }

  companion object {
    const val ACTION_START = "com.greensm.driver.location.START"
    const val ACTION_STOP = "com.greensm.driver.location.STOP"
    const val EXTRA_SESSION_ID = "session_id"
    const val PREFERENCES = "driver_location_state"
    const val KEY_ACTIVE_SESSION = "active_session_id"
    @Volatile var isRunning: Boolean = false
      private set

    private const val TAG = "DriverLocationService"
    private const val CHANNEL_ID = "driver-location"
    private const val NOTIFICATION_ID = 4102
    private const val STOP_REQUEST_CODE = 4104
    private const val LOCATION_INTERVAL_MS = 5_000L
    private const val MIN_DISTANCE_METERS = 10f
    private const val MAX_LOCATION_AGE_MS = 15 * 60 * 1000L
    private const val MAX_FUTURE_CLOCK_SKEW_MS = 60 * 1000L
    private const val MAX_ACCEPTED_ACCURACY_METERS = 100f
  }
}
