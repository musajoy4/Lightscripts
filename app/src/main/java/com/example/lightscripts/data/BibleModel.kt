package com.example.lightscripts.data

data class BibleVerse(
    val chapter: Int,
    val verse: Int,
    val text: String
)

data class BibleResponse(
    val reference: String,
    val verses: List<BibleVerse>
)

data class VerseResult(
    val reference: String,
    val verses: List<BibleVerse> = emptyList(),
    val translation: String = "kjv",
    val error: String? = null
)