package com.wbn.wbn_contagem_estoque.di

import android.content.Context
import androidx.room.Room
import com.wbn.wbn_contagem_estoque.data.local.AppDatabase
import com.wbn.wbn_contagem_estoque.data.local.dao.CountHeaderDao
import com.wbn.wbn_contagem_estoque.data.local.dao.ProductDao
import com.wbn.wbn_contagem_estoque.data.local.dao.StockItemDao
import com.wbn.wbn_contagem_estoque.data.local.dao.SubContagemDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "inventory_database"
        ).fallbackToDestructiveMigration(true).build()
    }

    @Provides
    fun provideStockItemDao(database: AppDatabase): StockItemDao {
        return database.stockItemDao()
    }

    @Provides
    fun provideProductDao(database: AppDatabase): ProductDao {
        return database.productDao()
    }

    @Provides
    fun provideCountHeaderDao(database: AppDatabase): CountHeaderDao {
        return database.countHeaderDao()
    }

    @Provides
    fun provideSubContagemDao(database: AppDatabase): SubContagemDao {
        return database.subContagemDao()
    }
}
