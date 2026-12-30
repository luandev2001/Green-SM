package com.greensm.driver.location

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.modules.core.PermissionAwareActivity
import com.facebook.react.modules.core.PermissionListener
import com.greensm.driver.NativeLocationTrackingSpec
import org.json.JSONObject

@ReactModule(name = NativeLocationTrackingModule.NAME)
class NativeLocationTrackingModule(
  private val context: ReactApplicationContext,
) : NativeLocationTrackingSpec(context), PermissionListener {

  private var permissionPromise: Promise? = null

  override fun getName(): String = NAME

  override fun getStatus(promise: Promise) {
    try {
      val granted = hasLocationPermission()
      val precise = hasPreciseLocationPermission()
      val preferences = context.getSharedPreferences(DriverLocationService.PREFERENCES, android.content.Context.MODE_PRIVATE)
      val sessionId = preferences.getString(DriverLocationService.KEY_ACTIVE_SESSION, null)
      val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
      val locationEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
      val state = when {
        !granted || !precise -> "permission-required"
        !locationEnabled && !sessionId.isNullOrBlank() -> "degraded"
        DriverLocationService.isRunning -> "active"
        !sessionId.isNullOrBlank() -> "degraded"
        else -> "stopped"
      }
      val reason = when (state) {
        "permission-required" -> if (granted && !precise) "Precise location permission is required for driver tracking." else "Location permission is not granted."
        "degraded" -> if (!locationEnabled) "Device location services are disabled." else "The service was interrupted and must be restarted from the visible app."
        else -> null
      }
      val database = LocationDatabase(context)
      val lastRecordedAt = try {
        database.latestRecordedAt()
      } finally {
        database.close()
      }
      promise.resolve(
        JSONObject()
          .put("state", state)
          .put("permission", when { !granted -> "denied"; !precise -> "approximate"; else -> "foreground" })
          .put("lastRecordedAt", lastRecordedAt ?: JSONObject.NULL)
          .put("reason", reason ?: JSONObject.NULL)
          .toString(),
      )
    } catch (exception: RuntimeException) {
      promise.reject("E_LOCATION_STATUS", "Unable to read native location tracking status.", exception)
    }
  }

  override fun requestPermission(promise: Promise) {
    if (hasPreciseLocationPermission()) {
      promise.resolve("foreground")
      return
    }
    if (hasLocationPermission()) {
      promise.resolve("approximate")
      return
    }

    val activity = currentActivity
    if (activity == null || activity.isFinishing || activity.isDestroyed) {
      promise.reject("E_PERMISSION_ACTIVITY", "A visible activity is required to request location permission.")
      return
    }
    val permissionActivity = activity as? PermissionAwareActivity
    if (permissionActivity == null) {
      promise.reject("E_PERMISSION_ACTIVITY", "The current activity cannot receive Android runtime permission results.")
      return
    }
    if (permissionPromise != null) {
      promise.reject("E_PERMISSION_IN_PROGRESS", "A location permission request is already in progress.")
      return
    }

    permissionPromise = promise
    permissionActivity.requestPermissions(
      arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
      LOCATION_PERMISSION_REQUEST,
      this,
    )
  }

  override fun onRequestPermissionsResult(
    requestCode: Int,
    permissions: Array<out String>,
    grantResults: IntArray,
  ): Boolean {
    if (requestCode != LOCATION_PERMISSION_REQUEST) return false
    val promise = permissionPromise
    permissionPromise = null
    when {
      hasPreciseLocationPermission() -> promise?.resolve("foreground")
      hasLocationPermission() -> promise?.resolve("approximate")
      else -> promise?.resolve("denied")
    }
    return true
  }

  override fun start(sessionId: String, promise: Promise) {
    if (sessionId.isBlank()) {
      promise.reject("E_INVALID_SESSION", "A non-empty authorized tracking session ID is required.")
      return
    }
    if (!hasLocationPermission()) {
      promise.reject("E_LOCATION_PERMISSION", "Location permission must be granted before going Online.")
      return
    }
    if (!hasPreciseLocationPermission()) {
      promise.reject("E_LOCATION_PRECISION", "Precise location permission is required before going Online.")
      return
    }

    val locationManager = context.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
    val locationEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
      locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    if (!locationEnabled) {
      promise.reject("E_LOCATION_DISABLED", "Enable device location services before going Online.")
      return
    }

    val activity = currentActivity
    if (activity == null || activity.isFinishing || activity.isDestroyed || activity.window?.decorView?.isShown != true) {
      promise.reject("E_FOREGROUND_REQUIRED", "Start tracking from the visible Driver app after the driver chooses Online.")
      return
    }

    try {
      val intent = Intent(context, DriverLocationService::class.java)
        .setAction(DriverLocationService.ACTION_START)
        .putExtra(DriverLocationService.EXTRA_SESSION_ID, sessionId)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent) else context.startService(intent)
      promise.resolve(null)
    } catch (exception: SecurityException) {
      promise.reject("E_FOREGROUND_SERVICE_PERMISSION", "Android rejected the location foreground service start.", exception)
    } catch (exception: RuntimeException) {
      promise.reject("E_LOCATION_SERVICE_START", "Unable to start location tracking.", exception)
    }
  }

  override fun stop(promise: Promise) {
    val cleared = context.getSharedPreferences(DriverLocationService.PREFERENCES, android.content.Context.MODE_PRIVATE)
      .edit()
      .remove(DriverLocationService.KEY_ACTIVE_SESSION)
      .commit()
    context.stopService(Intent(context, DriverLocationService::class.java))
    if (cleared) {
      promise.resolve(null)
    } else {
      promise.reject("E_SESSION_CLEAR", "Location tracking was stopped, but the persisted session state could not be cleared.")
    }
  }

  override fun getPendingBatch(limit: Double, promise: Promise) {
    val database = LocationDatabase(context)
    try {
      promise.resolve(database.pendingBatch(limit.toInt()))
    } catch (exception: RuntimeException) {
      promise.reject("E_LOCATION_QUEUE_READ", "Unable to read pending location samples.", exception)
    } finally {
      database.close()
    }
  }

  override fun acknowledgeBatch(sequenceThrough: Double, promise: Promise) {
    val database = LocationDatabase(context)
    try {
      database.acknowledge(sequenceThrough.toLong())
      promise.resolve(null)
    } catch (exception: RuntimeException) {
      promise.reject("E_LOCATION_QUEUE_ACK", "Unable to acknowledge uploaded location samples.", exception)
    } finally {
      database.close()
    }
  }

  private fun hasLocationPermission(): Boolean {
    val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  private fun hasPreciseLocationPermission(): Boolean =
    context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

  companion object {
    const val NAME = "NativeLocationTracking"
    private const val LOCATION_PERMISSION_REQUEST = 4103
  }
}
