package com.example.lightscripts.data

import java.io.IOException
import retrofit2.HttpException

class BibleRepository(private val api: BibleApiService = BibleApi.service) {

    suspend fun search(input: String): List<VerseResult> {
        val references = input.split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(10) // stay within the API's rate limit

        return references.map { fetch(it) }
    }

    private suspend fun fetch(reference: String): VerseResult =
        try {
            val response = api.getPassage(reference)
            VerseResult(response.reference, response.text.replace(Regex("\\s+"), " ").trim())
        } catch (e: HttpException) {
            val message = when (e.code()) {
                404 -> "Verse not found. Check the spelling."
                429 -> "Too many searches. Wait a moment."
                else -> "Server error (${e.code()})"
            }
            VerseResult(reference, error = message)
        } catch (e: IOException) {
            VerseResult(reference, error = "No internet connection")
        }
}