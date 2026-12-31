package com.example.lightscripts.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lightscripts.data.BibleVerse

@Composable
fun VerseLines(verses: List<BibleVerse>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        verses.forEach { verse ->
            Text(buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        baselineShift = BaselineShift.Superscript
                    )
                ) { append("${verse.verse} ") }
                append(verse.text)
            })
        }
    }
}