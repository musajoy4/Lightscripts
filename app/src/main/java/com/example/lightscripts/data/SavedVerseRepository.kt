package com.example.lightscripts.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

data class SavedVerse(
    val id: String,
    val reference: String,
    val translation: String,
    val text: String
)

data class HistoryItem(
    val id: String,
    val query: String,
    val translation: String
)

class SavedVerseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Signs in anonymously the first time, then returns this user's folder
    private suspend fun collection(name: String): CollectionReference {
        val uid = signInLock.withLock {
            auth.currentUser?.uid ?: auth.signInAnonymously().await().user!!.uid
        }
        return db.collection("users").document(uid).collection(name)
    }

    suspend fun save(verse: VerseResult) {
        val text = verse.verses.joinToString("\n") { "${it.verse} ${it.text}" }
        collection("saved")
            .document(verseId(verse.reference, verse.translation))
            .set(
                mapOf(
                    "reference" to verse.reference,
                    "translation" to verse.translation,
                    "text" to text,
                    "savedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    suspend fun addHistory(query: String, translation: String) {
        collection("history")
            .add(
                mapOf(
                    "query" to query,
                    "translation" to translation,
                    "searchedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    suspend fun deleteSaved(id: String) {
        collection("saved").document(id).delete().await()
    }

    suspend fun deleteHistory(id: String) {
        collection("history").document(id).delete().await()
    }

    fun savedVerses(): Flow<List<SavedVerse>> = callbackFlow {
        val listener = collection("saved")
            .orderBy("savedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else {
                    trySend(snapshot?.documents.orEmpty().map {
                        SavedVerse(
                            it.id,
                            it.getString("reference").orEmpty(),
                            it.getString("translation").orEmpty(),
                            it.getString("text").orEmpty()
                        )
                    })
                }
            }
        awaitClose { listener.remove() }
    }

    fun history(): Flow<List<HistoryItem>> = callbackFlow {
        val listener = collection("history")
            .orderBy("searchedAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else {
                    trySend(snapshot?.documents.orEmpty().map {
                        HistoryItem(
                            it.id,
                            it.getString("query").orEmpty(),
                            it.getString("translation").orEmpty()
                        )
                    })
                }
            }
        awaitClose { listener.remove() }
    }

    companion object {
        private val signInLock = Mutex()
        fun verseId(reference: String, translation: String) = "${reference}_$translation"
    }
}