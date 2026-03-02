package com.wbn.wbn_contagem_estoque.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sub_contagem",
    indices = [Index("countHeaderId")],
    foreignKeys = [
        ForeignKey(
            entity = CountHeaderEntity::class,
            parentColumns = ["id"],
            childColumns = ["countHeaderId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class SubContagemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val countHeaderId: Long,
    @ColumnInfo(name = "codigoBarrasProduto") val codigoBarrasProduto: String,
    @ColumnInfo(name = "nomeProduto") val nomeProduto: String,
    @ColumnInfo(name = "quantidadeContada") val quantidadeContada: Int
)
