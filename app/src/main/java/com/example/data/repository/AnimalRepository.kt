package com.example.data.repository

import com.example.data.database.AnimalDao
import com.example.data.model.Animal
import kotlinx.coroutines.flow.Flow

class AnimalRepository(private val animalDao: AnimalDao) {
    val allAnimals: Flow<List<Animal>> = animalDao.getAllAnimals()

    fun getAnimalById(id: Int): Flow<Animal?> {
        return animalDao.getAnimalById(id)
    }

    suspend fun insertAnimal(animal: Animal): Long {
        return animalDao.insertAnimal(animal)
    }

    suspend fun deleteAnimal(animal: Animal) {
        animalDao.deleteAnimal(animal)
    }
}
