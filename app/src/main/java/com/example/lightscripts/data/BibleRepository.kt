package com.example.lightscripts.data

import android.util.Log
import java.io.IOException
import retrofit2.HttpException

class BibleRepository(private val api: BibleApiService = BibleApi.service) {

    suspend fun search(input: String, translation: String): List<VerseResult> =
        input.split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(10)
            .map { fetch(it, translation) }

    suspend fun fetch(reference: String, translation: String): VerseResult =
        try {
            val response = api.getPassage(reference, translation)
            val verses = response.verses.map {
                it.copy(text = it.text.replace(Regex("\\s+"), " ").trim())
            }
            VerseResult(response.reference, verses, translation)
        } catch (e: HttpException) {
            val message = when (e.code()) {
                404 -> "Verse not found. Check the spelling."
                429 -> "Too many searches. Wait a moment."
                else -> "Server error (${e.code()})"
            }
            VerseResult(reference, translation = translation, error = message)
        } catch (e: IOException) {
            Log.e("LightScripts", "Request failed for $reference", e)
            VerseResult(reference, translation = translation, error = "Could not connect")
        }
}