package com.greensm.driver.location

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.location.Location
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

internal class LocationDatabase(context: Context) :
  SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

  override fun onCreate(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE location_samples (
        sequence INTEGER PRIMARY KEY AUTOINCREMENT,
        session_id TEXT NOT NULL,
        latitude REAL NOT NULL,
        longitude REAL NOT NULL,
        accuracy_meters REAL,
        speed_meters_per_second REAL,
        heading_degrees REAL,
        recorded_at TEXT NOT NULL,
        recorded_at_epoch_ms INTEGER NOT NULL
      )
      """.trimIndent(),
    )
    db.execSQL("CREATE INDEX idx_location_samples_session_sequence ON location_samples(session_id, sequence)")
    db.execSQL("CREATE INDEX idx_location_samples_recorded_at ON location_samples(recorded_at_epoch_ms)")
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    if (oldVersion < 2) {
      db.execSQL("ALTER TABLE location_samples ADD COLUMN recorded_at_epoch_ms INTEGER NOT NULL DEFAULT 0")
      db.execSQL("UPDATE location_samples SET recorded_at_epoch_ms = CAST(strftime('%s', recorded_at) AS INTEGER) * 1000 WHERE recorded_at_epoch_ms = 0")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_location_samples_recorded_at ON location_samples(recorded_at_epoch_ms)")
    }
  }

  fun append(sessionId: String, location: Location): Long {
    val db = writableDatabase
    pruneExpired(db)
    val values = ContentValues().apply {
      put("session_id", sessionId)
      put("latitude", location.latitude)
      put("longitude", location.longitude)
      if (location.hasAccuracy()) put("accuracy_meters", location.accuracy)
      if (location.hasSpeed()) put("speed_meters_per_second", location.speed)
      if (location.hasBearing()) put("heading_degrees", location.bearing)
      put("recorded_at", Instant.ofEpochMilli(location.time).toString())
      put("recorded_at_epoch_ms", location.time)
    }
    return db.insertOrThrow("location_samples", null, values)
  }

  fun pendingBatch(limit: Int): String {
    val db = readableDatabase
    pruneExpired(db)
    val rows = db.query(
      "location_samples",
      arrayOf("sequence", "session_id", "latitude", "longitude", "accuracy_meters", "speed_meters_per_second", "heading_degrees", "recorded_at"),
      null,
      null,
      null,
      null,
      "sequence ASC",
      limit.coerceIn(1, MAX_BATCH_SIZE).toString(),
    )
    return rows.use {
      val result = JSONArray()
      while (it.moveToNext()) {
        val item = JSONObject()
          .put("sequence", it.getLong(0))
          .put("sessionId", it.getString(1))
          .put("latitude", it.getDouble(2))
          .put("longitude", it.getDouble(3))
          .put("recordedAt", it.getString(7))
        item.put("accuracyMeters", if (it.isNull(4)) JSONObject.NULL else it.getDouble(4))
        item.put("speedMetersPerSecond", if (it.isNull(5)) JSONObject.NULL else it.getDouble(5))
        item.put("headingDegrees", if (it.isNull(6)) JSONObject.NULL else it.getDouble(6))
        result.put(item)
      }
      result.toString()
    }
  }

  fun latestRecordedAt(): String? {
    val cursor = readableDatabase.rawQuery(
      "SELECT recorded_at FROM location_samples ORDER BY sequence DESC LIMIT 1",
      null,
    )
    return cursor.use { if (it.moveToFirst()) it.getString(0) else null }
  }

  fun acknowledge(sequenceThrough: Long) {
    writableDatabase.delete(
      "location_samples",
      "sequence <= ?",
      arrayOf(sequenceThrough.coerceAtLeast(0L).toString()),
    )
  }

  private fun pruneExpired(db: SQLiteDatabase) {
    db.delete(
      "location_samples",
      "recorded_at_epoch_ms < ?",
      arrayOf((System.currentTimeMillis() - QUEUE_RETENTION_MS).toString()),
    )
  }

  companion object {
    private const val DATABASE_NAME = "driver-location.db"
    private const val DATABASE_VERSION = 2
    private const val MAX_BATCH_SIZE = 500
    private const val QUEUE_RETENTION_MS = 15 * 60 * 1000L
  }
}
