package com.example.data.database

import androidx.room.*
import com.example.data.model.Animal
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimalDao {
    @Query("SELECT * FROM animals ORDER BY timestamp DESC")
    fun getAllAnimals(): Flow<List<Animal>>

    @Query("SELECT * FROM animals WHERE id = :id")
    fun getAnimalById(id: Int): Flow<Animal?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimal(animal: Animal): Long

    @Delete
    suspend fun deleteAnimal(animal: Animal)
}
