package com.example.edu_kt_hw_16.data

import android.content.Context
import androidx.annotation.StringRes
import com.example.edu_kt_hw_16.R

enum class AnimalKind(@param:StringRes val titleRes: Int) {
    PREDATOR(R.string.kind_predator),
    HERBIVORE(R.string.kind_herbivore);

    fun title(context: Context): String = context.getString(titleRes)

    companion object {
        fun fromName(name: String?): AnimalKind? =
            entries.firstOrNull { kind -> kind.name == name }
    }
}
