package com.gideongeny.scrollable.data.repository

import android.util.Log
import com.gideongeny.scrollable.data.local.ArticleDao
import com.gideongeny.scrollable.data.local.ArticleEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Syncs saved articles with Firestore so Google-signed-in users
 * keep their library across devices and reinstalls.
 */
@Singleton
class FirestoreRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val articleDao: ArticleDao
) {
    private val tag = "FirestoreRepo"

    private fun userId() = auth.currentUser?.uid

    // ── Save an article to Firestore (for Google users only) ──────────
    suspend fun syncSave(article: ArticleEntity) {
        val uid = userId() ?: return
        if (auth.currentUser?.isAnonymous == true) return
        try {
            val data = mapOf(
                "url"         to article.url,
                "title"       to article.title,
                "description" to (article.description ?: ""),
                "imageUrl"    to (article.imageUrl ?: ""),
                "sourceName"  to article.sourceName,
                "publishedAt" to article.publishedAt,
                "content"     to (article.content ?: ""),
                "savedAt"     to article.savedAt
            )
            firestore.collection("users")
                .document(uid)
                .collection("saved_articles")
                .document(article.url.hashCode().toString())
                .set(data, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.e(tag, "syncSave failed", e)
        }
    }

    // ── Delete an article from Firestore ──────────────────────────────
    suspend fun syncDelete(article: ArticleEntity) {
        val uid = userId() ?: return
        if (auth.currentUser?.isAnonymous == true) return
        try {
            firestore.collection("users")
                .document(uid)
                .collection("saved_articles")
                .document(article.url.hashCode().toString())
                .delete()
                .await()
        } catch (e: Exception) {
            Log.e(tag, "syncDelete failed", e)
        }
    }

    // ── Pull all saved articles from Firestore into local Room DB ─────
    suspend fun pullSavedArticles() {
        val uid = userId() ?: return
        if (auth.currentUser?.isAnonymous == true) return
        withContext(Dispatchers.IO) {
            try {
                val snapshot = firestore.collection("users")
                    .document(uid)
                    .collection("saved_articles")
                    .get()
                    .await()

                val articles = snapshot.documents.mapNotNull { doc ->
                    val url = doc.getString("url") ?: return@mapNotNull null
                    val title = doc.getString("title") ?: return@mapNotNull null
                    ArticleEntity(
                        url         = url,
                        title       = title,
                        description = doc.getString("description"),
                        imageUrl    = doc.getString("imageUrl"),
                        sourceName  = doc.getString("sourceName") ?: "Unknown",
                        publishedAt = doc.getString("publishedAt") ?: "",
                        content     = doc.getString("content"),
                        savedAt     = (doc.getLong("savedAt") ?: System.currentTimeMillis())
                    )
                }
                // Merge into local DB (upsert)
                articles.forEach { articleDao.saveArticle(it) }
                Log.d(tag, "Pulled ${articles.size} articles from Firestore")
            } catch (e: Exception) {
                Log.e(tag, "pullSavedArticles failed", e)
            }
        }
    }
}
