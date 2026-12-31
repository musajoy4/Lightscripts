package com.example.lightscripts.data

// The parts of the API response we need
data class BibleResponse(
    val reference: String,
    val text: String
)

// One result for the app: either a verse or an error
data class VerseResult(
    val reference: String,
    val text: String = "",
    val error: String? = null
)