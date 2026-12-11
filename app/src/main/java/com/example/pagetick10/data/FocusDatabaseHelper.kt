package com.example.pagetick10.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.pagetick10.model.FocusMode
import com.example.pagetick10.model.FocusSession
import java.time.LocalDate
import java.time.ZoneId
import kotlin.random.Random

class FocusDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_SESSIONS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                mode TEXT NOT NULL,
                tag TEXT NOT NULL,
                start_time INTEGER NOT NULL,
                end_time INTEGER NOT NULL,
                duration_seconds INTEGER NOT NULL,
                completed INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_sessions_start ON $TABLE_SESSIONS(start_time)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SESSIONS")
        onCreate(db)
    }

    fun insertSession(session: FocusSession): Long {
        val values = ContentValues().apply {
            put("mode", session.mode.name)
            put("tag", session.tag)
            put("start_time", session.startTimeMillis)
            put("end_time", session.endTimeMillis)
            put("duration_seconds", session.durationSeconds)
            put("completed", if (session.completed) 1 else 0)
        }
        return writableDatabase.insert(TABLE_SESSIONS, null, values)
    }

    fun getAllSessions(): List<FocusSession> {
        val list = mutableListOf<FocusSession>()
        readableDatabase.query(
            TABLE_SESSIONS,
            null,
            null,
            null,
            null,
            null,
            "start_time DESC"
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow("id")
            val modeIdx = cursor.getColumnIndexOrThrow("mode")
            val tagIdx = cursor.getColumnIndexOrThrow("tag")
            val startIdx = cursor.getColumnIndexOrThrow("start_time")
            val endIdx = cursor.getColumnIndexOrThrow("end_time")
            val durIdx = cursor.getColumnIndexOrThrow("duration_seconds")
            val compIdx = cursor.getColumnIndexOrThrow("completed")

            while (cursor.moveToNext()) {
                val modeName = cursor.getString(modeIdx)
                val mode = runCatching { FocusMode.valueOf(modeName) }.getOrDefault(FocusMode.POMODORO)
                list.add(
                    FocusSession(
                        id = cursor.getLong(idIdx),
                        mode = mode,
                        tag = cursor.getString(tagIdx),
                        startTimeMillis = cursor.getLong(startIdx),
                        endTimeMillis = cursor.getLong(endIdx),
                        durationSeconds = cursor.getInt(durIdx),
                        completed = cursor.getInt(compIdx) == 1
                    )
                )
            }
        }
        return list
    }

    fun clearAllSessions() {
        writableDatabase.delete(TABLE_SESSIONS, null, null)
    }

    fun seedSampleSessions() {
        val db = writableDatabase
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val rng = Random(2026)
        val tags = listOf("编程学习", "深度阅读", "工作项目", "默认")
        val modes = listOf(FocusMode.POMODORO, FocusMode.SCHOLAR, FocusMode.NORMAL)

        db.beginTransaction()
        try {
            // Seed recent 14 days with rich focus sessions
            for (daysAgo in 0..13) {
                val date = today.minusDays(daysAgo.toLong())
                val count = if (daysAgo == 0) 3 else rng.nextInt(1, 5)
                var baseHour = rng.nextInt(8, 11)
                for (i in 0 until count) {
                    val durationMin = listOf(25, 35, 45, 50, 60)[rng.nextInt(5)]
                    val startDateTime = date.atTime(baseHour.coerceAtMost(22), rng.nextInt(0, 45))
                    val startMs = startDateTime.atZone(zone).toInstant().toEpochMilli()
                    val durSec = durationMin * 60
                    val endMs = startMs + durSec * 1000L

                    val values = ContentValues().apply {
                        put("mode", modes[rng.nextInt(modes.size)].name)
                        put("tag", tags[rng.nextInt(tags.size)])
                        put("start_time", startMs)
                        put("end_time", endMs)
                        put("duration_seconds", durSec)
                        put("completed", 1)
                    }
                    db.insert(TABLE_SESSIONS, null, values)
                    baseHour = (baseHour + rng.nextInt(2, 4)).coerceAtMost(22)
                }
            }

            // Seed earlier months in the current year for the annual bar chart
            for (monthOffset in 1..9) {
                val monthDate = today.minusMonths(monthOffset.toLong()).withDayOfMonth(10)
                if (monthDate.year == today.year) {
                    val sessionsInMonth = rng.nextInt(3, 8)
                    for (k in 0 until sessionsInMonth) {
                        val day = (k * 3 + 2).coerceAtMost(monthDate.lengthOfMonth())
                        val startDt = monthDate.withDayOfMonth(day).atTime(rng.nextInt(9, 21), 15)
                        val durSec = listOf(30, 45, 60, 90)[rng.nextInt(4)] * 60
                        val startMs = startDt.atZone(zone).toInstant().toEpochMilli()
                        val values = ContentValues().apply {
                            put("mode", modes[rng.nextInt(modes.size)].name)
                            put("tag", tags[rng.nextInt(tags.size)])
                            put("start_time", startMs)
                            put("end_time", startMs + durSec * 1000L)
                            put("duration_seconds", durSec)
                            put("completed", 1)
                        }
                        db.insert(TABLE_SESSIONS, null, values)
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    companion object {
        private const val DB_NAME = "pagetick_focus.db"
        private const val DB_VERSION = 1
        private const val TABLE_SESSIONS = "focus_sessions"
    }
}
