package com.androidaccelerator.p10.ch06

import androidx.room3.ColumnInfo
import androidx.room3.ColumnTypeConverter
import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Relation
import androidx.room3.RoomDatabase
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "recipe")
data class RecipeRow(
    @PrimaryKey val id: String,
    val title: String,
    val minutes: Int,
    @ColumnInfo(name = "created_at", index = true) val createdAt: Instant,
)

@Entity(
    tableName = "ingredient",
    foreignKeys = [ForeignKey(RecipeRow::class, ["id"], ["recipe_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("recipe_id")], // 👈 otherwise deleting a recipe reads the whole table
)
data class IngredientRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "recipe_id") val recipeId: String,
    val name: String,
)

/** SQLite knows numbers, text and bytes. It doesn't know an Instant. */
class TimeConverters {
    @ColumnTypeConverter fun toMillis(time: Instant): Long = time.toEpochMilliseconds()
    @ColumnTypeConverter fun toInstant(millis: Long): Instant = Instant.fromEpochMilliseconds(millis)
}

data class RecipeWithIngredients(
    @Embedded val recipe: RecipeRow,
    @Relation(parentColumns = ["id"], entityColumns = ["recipe_id"]) val ingredients: List<IngredientRow>,
)

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipe ORDER BY created_at DESC")
    fun recipes(): Flow<List<RecipeRow>>

    @Transaction // 👈 two queries, one moment
    @Query("SELECT * FROM recipe WHERE id = :id")
    fun recipe(id: String): Flow<RecipeWithIngredients?>

    @Query("SELECT * FROM recipe WHERE minutes <= :max")
    suspend fun quickerThan(max: Int): List<RecipeRow>

    @Upsert suspend fun save(recipe: RecipeRow)
    @Insert suspend fun add(ingredients: List<IngredientRow>)
    @Query("DELETE FROM recipe WHERE id = :id") suspend fun delete(id: String)

    @Transaction
    suspend fun saveAll(recipe: RecipeRow, ingredients: List<String>) {
        save(recipe)
        add(ingredients.map { IngredientRow(recipeId = recipe.id, name = it) }) // fails? Then no recipe either
    }
}

@Database(entities = [RecipeRow::class, IngredientRow::class, ArticleRow::class, ArticleIndex::class], version = 1)
@ColumnTypeConverters(TimeConverters::class)
abstract class Cookbook : RoomDatabase() {
    abstract fun recipes(): RecipeDao
    abstract fun articles(): ArticleDao
}
