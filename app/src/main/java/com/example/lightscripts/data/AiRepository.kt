package com.example.lightscripts.data

class AiRepository {
    // TEMPORARY: Gemini will replace this
    suspend fun findReferences(quote: String): List<String> =
        listOf("John 3:16", "Psalms 23:1")
}