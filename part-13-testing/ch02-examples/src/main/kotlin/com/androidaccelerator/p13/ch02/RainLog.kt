package com.androidaccelerator.p13.ch02

import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "rain")
data class RainyDay(@PrimaryKey val day: String, val city: String, val millimeters: Int)

@Dao
interface RainDao {
    @Upsert suspend fun save(day: RainyDay)
    @Query("SELECT city FROM rain GROUP BY city HAVING SUM(millimeters) > :limit ORDER BY SUM(millimeters) DESC")
    fun wetterThan(limit: Int): Flow<List<String>>
}

@Database(entities = [RainyDay::class], version = 1, exportSchema = false)
abstract class RainLog : RoomDatabase() {
    abstract fun rain(): RainDao
}
