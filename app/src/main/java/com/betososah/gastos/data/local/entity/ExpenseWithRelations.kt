package com.betososah.gastos.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/** Gasto con sus entidades relacionadas resueltas por Room (JOIN implícito). */
data class ExpenseWithRelations(
    @Embedded val expense: ExpenseEntity,
    @Relation(parentColumn = "category_id", entityColumn = "id")
    val category: CategoryEntity,
    @Relation(parentColumn = "frequency_id", entityColumn = "id")
    val frequency: FrequencyEntity
)
