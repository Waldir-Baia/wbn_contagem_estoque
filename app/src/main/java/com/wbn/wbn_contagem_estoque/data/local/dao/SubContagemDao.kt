package com.wbn.wbn_contagem_estoque.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.wbn.wbn_contagem_estoque.data.local.entity.SubContagemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubContagemDao {

    @Insert
    suspend fun insert(item: SubContagemEntity): Long

    @Query("SELECT * FROM sub_contagem WHERE countHeaderId = :countHeaderId ORDER BY id DESC")
    fun observeByCount(countHeaderId: Long): Flow<List<SubContagemEntity>>

    @Query(
        "SELECT EXISTS(SELECT 1 FROM sub_contagem " +
            "WHERE countHeaderId = :countHeaderId AND codigoBarrasProduto = :barcode)"
    )
    suspend fun existsByCountAndBarcode(countHeaderId: Long, barcode: String): Boolean

    @Query("DELETE FROM sub_contagem WHERE id = :id")
    suspend fun deleteById(id: Long)
}
