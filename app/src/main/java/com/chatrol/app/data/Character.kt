package com.chatrol.app.data

data class Character(
    val id: String,
    val name: String,
    val hook: String,
    val description: String,
    val situation: String,
    val greetings: List<String>,
    val resistance: String,
    val tags: List<String>,
    val style: String,
    val chats: Int = 0,
    val photoUri: String? = null,
    val recipe: String = "",
    val temperature: Float = 0.85f,
    val model: String = "",
    val pronoun: String = "ella"
)
