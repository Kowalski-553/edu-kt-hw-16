package com.example.edu_kt_hw_16.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.edu_kt_hw_16.R
import com.example.edu_kt_hw_16.data.Animal
import com.example.edu_kt_hw_16.data.AnimalDraft
import com.example.edu_kt_hw_16.data.AnimalRepository
import java.util.UUID

/**
 * делаю по MVVM - оба экрана, список и редактор карточки, используют единое
 * осстояние списка. после редактирования список обновляется по LiveData
 */
class AnimalListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AnimalRepository by lazy { AnimalRepository(getApplication()) }

    private val _animals = MutableLiveData<List<Animal>>()
    val animals: LiveData<List<Animal>> = _animals

    private val _message = MutableLiveData<Event<Int>>()
    val message: LiveData<Event<Int>> = _message

    init {
        _animals.value = repository.load()
    }

    fun animal(animalId: String): Animal? =
        _animals.value?.firstOrNull { animal -> animal.id == animalId }

    fun saveAnimal(animalId: String?, draft: AnimalDraft) {
        val savedAnimal = Animal(
            id = animalId ?: UUID.randomUUID().toString(),
            name = draft.name,
            kind = draft.kind,
        )
        updateAnimals { animals ->
            val index = animals.indexOfFirst { animal -> animal.id == savedAnimal.id }
            if (index >= 0) {
                animals.toMutableList().apply { this[index] = savedAnimal }
            } else {
                animals + savedAnimal
            }
        }
        showMessage(R.string.message_saved)
    }

    fun deleteAnimal(animalId: String) {
        updateAnimals { animals -> animals.filterNot { animal -> animal.id == animalId } }
        showMessage(R.string.message_deleted)
    }

    private fun updateAnimals(transform: (List<Animal>) -> List<Animal>) {
        val updated = transform(_animals.value.orEmpty())
        repository.save(updated)
        _animals.value = updated
    }

    private fun showMessage(@StringRes messageRes: Int) {
        _message.value = Event(messageRes)
    }
}
