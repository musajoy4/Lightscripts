package com.example.lightscripts.data

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

class AiRepository {
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel("gemini-3.5-flash-lite")

    // Finds text such as "1 Samuel 2:16" or "Song of Solomon 2:1"
    private val referencePattern =
        Regex("""(?:[1-3] )?[A-Z][a-z]+(?: (?:of )?[A-Z][a-z]+)* \d+:\d+(?:-\d+)?""")

    suspend fun findReferences(quote: String): List<String> {
        val prompt = """
            Someone half-remembers a Bible verse. List up to 5 references that
            best match it, best match first. Reply with references only, one per
            line, like: John 3:16
            If nothing in the Bible matches, reply: NONE

            What they remember: $quote
        """.trimIndent()

        val answer = model.generateContent(prompt).text.orEmpty()
        return referencePattern.findAll(answer)
            .map { it.value }
            .distinct()
            .take(5)
            .toList()
    }
}