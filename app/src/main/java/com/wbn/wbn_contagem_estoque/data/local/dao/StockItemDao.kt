package com.wbn.wbn_contagem_estoque.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.wbn.wbn_contagem_estoque.data.local.entity.StockItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StockItemDao {

    @Query("SELECT * FROM stock_items ORDER BY name ASC")
    fun getAll(): Flow<List<StockItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: StockItemEntity)

    @Query("DELETE FROM stock_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}
