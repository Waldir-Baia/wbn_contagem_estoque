package com.wbn.wbn_contagem_estoque.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.wbn.wbn_contagem_estoque.data.local.entity.CountHeaderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CountHeaderDao {

    @Insert
    suspend fun insert(item: CountHeaderEntity): Long

    @Query("SELECT * FROM count_headers ORDER BY id DESC")
    fun observeAll(): Flow<List<CountHeaderEntity>>
}
