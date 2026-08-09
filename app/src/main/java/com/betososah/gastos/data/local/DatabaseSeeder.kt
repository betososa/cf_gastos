package com.betososah.gastos.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Semilla ejecutada una sola vez, en la creación física de la base (OnCreate).
 * Inserta las 5 frecuencias obligatorias y un set inicial de categorías
 * para que el registro rápido sea usable desde el primer arranque.
 */
class DatabaseSeeder : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        seedFrequencies(db)
        seedCategories(db)
    }

    private fun seedFrequencies(db: SupportSQLiteDatabase) {
        // name, duration_days, is_sporadic (0/1)
        val rows = listOf(
            Triple("Diario", 1, 0),
            Triple("Quincenal", 15, 0),
            Triple("Mensual", 30, 0),
            Triple("Anual", 365, 0),
            Triple("Esporádico", 0, 1)
        )
        rows.forEach { (name, days, sporadic) ->
            db.execSQL(
                "INSERT INTO frequencies (name, duration_days, is_sporadic) VALUES (?, ?, ?)",
                arrayOf<Any>(name, days, sporadic)
            )
        }
    }

    private fun seedCategories(db: SupportSQLiteDatabase) {
        // name, color_hex, icon_name
        val rows = listOf(
            Triple("Comida", "#E76F51", "restaurant"),
            Triple("Transporte", "#2A9D8F", "directions_car"),
            Triple("Hogar", "#264653", "home"),
            Triple("Ocio", "#E9C46A", "sports_esports"),
            Triple("Salud", "#F4A261", "favorite")
        )
        rows.forEach { (name, color, icon) ->
            db.execSQL(
                "INSERT INTO categories (name, color_hex, icon_name) VALUES (?, ?, ?)",
                arrayOf<Any>(name, color, icon)
            )
        }
    }
}
