package dev.nicholasnamle.just_balance

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** The log, kept in the app's private storage. Rows are only ever added. */
class Store private constructor(private val context: Context) :
    SQLiteOpenHelper(context, "log.db", null, 1) {

    /** Called after every new row, so an open screen can refresh. */
    var onChange: (() -> Unit)? = null

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE events (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                at INTEGER NOT NULL,
                alert_key TEXT,
                stated_cents INTEGER,
                text TEXT NOT NULL,
                UNIQUE (alert_key, at, text)
            )""",
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    /**
     * Android can hand over the same alert twice: after a reconnect (same time), or when the bank
     * app refreshes it moments later. Both are dropped.
     */
    fun addAlert(key: String, at: Long, text: String) {
        val saved = AlertParser.hideCodes(text)
        val repeated = readableDatabase.rawQuery(
            "SELECT 1 FROM events WHERE alert_key = ? AND text = ? AND ABS(at - $at) < $REPEAT_MS LIMIT 1",
            arrayOf(key, saved),
        ).use { it.moveToFirst() }
        if (!repeated) add(ContentValues().apply {
            put("at", at)
            put("alert_key", key)
            put("text", saved)
        })
    }

    fun setBalance(cents: Long, note: String) = add(ContentValues().apply {
        put("at", System.currentTimeMillis())
        put("stated_cents", cents)
        put("text", note)
    })

    private fun add(values: ContentValues) {
        writableDatabase.insertOrThrow("events", null, values)
        BalanceWidget.refresh(context)
        onChange?.invoke()
    }

    fun ledger(): Ledger {
        val events = readableDatabase.rawQuery("SELECT id, at, stated_cents, text FROM events", null).use {
            buildList {
                while (it.moveToNext()) {
                    add(Event(it.getLong(0), it.getLong(1), if (it.isNull(2)) null else it.getLong(2), it.getString(3)))
                }
            }
        }
        return Ledger.from(events)
    }

    companion object {
        private const val REPEAT_MS = 10_000L

        @Volatile private var instance: Store? = null

        fun get(context: Context): Store = instance ?: synchronized(this) {
            instance ?: Store(context.applicationContext).also { instance = it }
        }
    }
}
