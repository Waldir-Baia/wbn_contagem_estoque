package com.wbn.wbn_contagem_estoque.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "count_headers")
data class CountHeaderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAtMillis: Long,
    val status: String
)
