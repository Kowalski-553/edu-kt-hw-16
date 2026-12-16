package com.example.edu_kt_hw_16.data

data class Animal(
    val id: String,
    val name: String,
    val kind: AnimalKind,
)

data class AnimalDraft(
    val name: String,
    val kind: AnimalKind,
)
