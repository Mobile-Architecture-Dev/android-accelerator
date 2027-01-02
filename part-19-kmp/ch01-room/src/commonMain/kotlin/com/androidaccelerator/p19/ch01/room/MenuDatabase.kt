package com.androidaccelerator.p19.ch01.room

import androidx.room3.ConstructedBy
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Entity
data class DishRow(@PrimaryKey val id: String, val name: String, val priceCents: Long)

@Dao
interface DishDao {
    @Query("SELECT * FROM DishRow ORDER BY name") fun watch(): Flow<List<DishRow>>
    @Query("DELETE FROM DishRow") suspend fun clear()
    @Insert suspend fun insert(rows: List<DishRow>)

    @Transaction suspend fun replaceAll(rows: List<DishRow>) {
        clear()
        insert(rows)
    }
}

@Database(entities = [DishRow::class], version = 1, exportSchema = false)
@ConstructedBy(MenuDatabaseConstructor::class)
abstract class MenuDatabase : RoomDatabase() {
    abstract fun dishes(): DishDao
}

/** Room writes the actual side of this, for each target. */
@Suppress("KotlinNoActualForExpect")
expect object MenuDatabaseConstructor : RoomDatabaseConstructor<MenuDatabase> {
    override fun initialize(): MenuDatabase
}
