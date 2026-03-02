package com.wbn.wbn_contagem_estoque.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wbn.wbn_contagem_estoque.data.local.dao.CountHeaderDao
import com.wbn.wbn_contagem_estoque.data.local.dao.ProductDao
import com.wbn.wbn_contagem_estoque.data.local.dao.StockItemDao
import com.wbn.wbn_contagem_estoque.data.local.dao.SubContagemDao
import com.wbn.wbn_contagem_estoque.data.local.entity.CountHeaderEntity
import com.wbn.wbn_contagem_estoque.data.local.entity.ProductEntity
import com.wbn.wbn_contagem_estoque.data.local.entity.StockItemEntity
import com.wbn.wbn_contagem_estoque.data.local.entity.SubContagemEntity

@Database(
    entities = [
        StockItemEntity::class,
        ProductEntity::class,
        CountHeaderEntity::class,
        SubContagemEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stockItemDao(): StockItemDao
    abstract fun productDao(): ProductDao
    abstract fun countHeaderDao(): CountHeaderDao
    abstract fun subContagemDao(): SubContagemDao
}
