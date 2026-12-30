package com.chatrol.app.data

object CharacterRepo {
    val all: List<Character> by lazy { seedA() + seedB() + seedC() }

    fun byId(id: String): Character? = all.find { it.id == id }
}
