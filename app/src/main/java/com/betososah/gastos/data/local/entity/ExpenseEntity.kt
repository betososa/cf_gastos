package com.betososah.gastos.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["category_id"],
            onUpdate = ForeignKey.CASCADE,
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FrequencyEntity::class,
            parentColumns = ["id"],
            childColumns = ["frequency_id"],
            onUpdate = ForeignKey.CASCADE,
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("category_id"), Index("frequency_id"), Index("timestamp")]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "amount") val amount: Double,
    // Unix Epoch en milisegundos: precisión de límites en consultas,
    // orden cronológico estricto y escalabilidad para automatizaciones futuras.
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    @ColumnInfo(name = "note") val note: String? = null,
    @ColumnInfo(name = "category_id") val categoryId: Int,
    @ColumnInfo(name = "frequency_id") val frequencyId: Int
)
