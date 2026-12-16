package com.example.edu_kt_hw_16.data

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

/**
 * храню животных, как хранил планеты в предыдущем проекте, SharedPreferences + JSON
 */
class AnimalRepository(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun load(): List<Animal> {
        val raw = preferences.getString(KEY_ANIMALS, null) ?: return emptyList()
        return runCatching { parse(raw) }.getOrDefault(emptyList())
    }

    fun save(animals: List<Animal>) {
        val array = JSONArray()
        animals.forEach { animal ->
            array.put(
                JSONObject()
                    .put(KEY_ID, animal.id)
                    .put(KEY_NAME, animal.name)
                    .put(KEY_KIND, animal.kind.name)
            )
        }
        preferences.edit { putString(KEY_ANIMALS, array.toString()) }
    }

    private fun parse(raw: String): List<Animal> {
        val array = JSONArray(raw)
        val animals = mutableListOf<Animal>()
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val id = item.optString(KEY_ID)
            val name = item.optString(KEY_NAME)
            val kind = AnimalKind.fromName(item.optString(KEY_KIND)) ?: continue
            if (id.isEmpty() || name.isEmpty()) continue

            animals += Animal(id = id, name = name, kind = kind)
        }
        return animals
    }

    private companion object {
        const val PREFERENCES_NAME = "animals"
        const val KEY_ANIMALS = "animals"
        const val KEY_ID = "id"
        const val KEY_NAME = "name"
        const val KEY_KIND = "kind"
    }
}
