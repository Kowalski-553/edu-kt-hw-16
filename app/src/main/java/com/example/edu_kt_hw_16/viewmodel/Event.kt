package com.example.edu_kt_hw_16.viewmodel

class Event<out T>(private val content: T) {

    private var isHandled = false

    fun consume(): T? = if (isHandled) {
        null
    } else {
        isHandled = true
        content
    }
}
