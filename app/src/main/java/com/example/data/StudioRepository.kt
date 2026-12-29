package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudioRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(expectedUid: String): String {
        val current = auth.currentUser?.uid
            ?: throw IllegalStateException("Firestore অ্যাক্সেস করতে Google দিয়ে সাইন-ইন করুন।")
        check(current == expectedUid) { "ইউজার সেশন পরিবর্তিত হয়েছে।" }
        return current
    }

    private fun handleStreamError(error: Throwable, operation: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
    }

    fun observeSessions(userId: String): Flow<List<ChatSession>> = flow {
        val path = "users/$userId/sessions"
        emitAll(
            db.collection("users").document(userId).collection("sessions")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeMessages(userId: String, sessionId: String): Flow<List<ChatMessage>> = flow {
        val path = "users/$userId/sessions/$sessionId/messages"
        emitAll(
            db.collection("users").document(userId)
                .collection("sessions").document(sessionId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeSnippets(userId: String): Flow<List<CodeSnippet>> = flow {
        val path = "users/$userId/snippets"
        emitAll(
            db.collection("users").document(userId).collection("snippets")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CodeSnippet::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeGuideProgress(userId: String): Flow<Map<String, GuideProgress>> = flow {
        val path = "users/$userId/guideProgress"
        emitAll(
            db.collection("users").document(userId).collection("guideProgress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        GuideProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.stepKey.ifBlank { it.id } }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun createSession(userId: String, title: String): Result<String> {
        var docPath = "users/$userId/sessions"
        return try {
            val uid = requireUserId(userId)
            val safeTitle = title.trim().ifBlank { "নতুন কোডিং চ্যাট" }.take(120)
            val docRef = db.collection("users").document(uid).collection("sessions").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "lastMessagePreview" to "",
                "messageCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun renameSession(userId: String, sessionId: String, newTitle: String): Result<Unit> {
        val docPath = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId(userId)
            val safeTitle = newTitle.trim().take(120)
            require(safeTitle.isNotEmpty()) { "শিরোনাম খালি রাখা যাবে না।" }
            db.collection("users").document(uid)
                .collection("sessions").document(sessionId)
                .update(
                    mapOf(
                        "title" to safeTitle,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(userId: String, sessionId: String): Result<Unit> {
        val docPath = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId(userId)
            val sessionRef = db.collection("users").document(uid)
                .collection("sessions").document(sessionId)
            val messagesSnap = sessionRef.collection("messages").get().await()
            val batch = db.batch()
            for (doc in messagesSnap.documents) {
                batch.delete(doc.reference)
            }
            batch.delete(sessionRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun appendMessage(
        userId: String,
        sessionId: String,
        role: String,
        text: String,
        hasImage: Boolean = false,
        modelName: String? = null,
        updateSessionTitle: String? = null
    ): Result<Unit> {
        val docPath = "users/$userId/sessions/$sessionId/messages"
        return try {
            val uid = requireUserId(userId)
            val cleanText = text.trim().take(30000)
            require(cleanText.isNotEmpty()) { "মেসেজ খালি হতে পারে না।" }
            require(role == "user" || role == "model") { "অবৈধ মেসেজ রোল।" }

            val sessionRef = db.collection("users").document(uid)
                .collection("sessions").document(sessionId)
            val msgRef = sessionRef.collection("messages").document()

            val msgPayload = buildMap<String, Any> {
                put("userId", uid)
                put("sessionId", sessionId)
                put("role", role)
                put("text", cleanText)
                put("hasImage", hasImage)
                if (!modelName.isNullOrBlank()) {
                    put("modelName", modelName.take(80))
                }
                put("createdAt", FieldValue.serverTimestamp())
            }

            val sessionUpdate = buildMap<String, Any> {
                put("lastMessagePreview", cleanText.replace("\n", " ").take(280))
                put("messageCount", FieldValue.increment(1))
                put("updatedAt", FieldValue.serverTimestamp())
                if (!updateSessionTitle.isNullOrBlank()) {
                    put("title", updateSessionTitle.trim().take(120))
                }
            }

            val batch = db.batch()
            batch.set(msgRef, msgPayload)
            batch.update(sessionRef, sessionUpdate)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(userId: String, sessionId: String, messageId: String): Result<Unit> {
        val docPath = "users/$userId/sessions/$sessionId/messages/$messageId"
        return try {
            val uid = requireUserId(userId)
            val sessionRef = db.collection("users").document(uid)
                .collection("sessions").document(sessionId)
            val msgRef = sessionRef.collection("messages").document(messageId)
            val batch = db.batch()
            batch.delete(msgRef)
            batch.update(
                sessionRef,
                mapOf(
                    "messageCount" to FieldValue.increment(-1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveSnippet(
        userId: String,
        snippetId: String? = null,
        title: String,
        language: String,
        code: String,
        description: String,
        favorite: Boolean
    ): Result<Unit> {
        val basePath = "users/$userId/snippets"
        var docPath = basePath
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim().take(120)
            val cleanLang = language.trim().lowercase().ifBlank { "text" }.take(40)
            val cleanCode = code.trim().take(30000)
            val cleanDesc = description.trim().take(500)
            require(cleanTitle.isNotEmpty()) { "স্নিপেটের নাম দিন।" }
            require(cleanCode.isNotEmpty()) { "কোড লিখুন।" }

            val colRef = db.collection("users").document(uid).collection("snippets")
            if (snippetId.isNullOrBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("title", cleanTitle)
                    put("language", cleanLang)
                    put("code", cleanCode)
                    if (cleanDesc.isNotEmpty()) {
                        put("description", cleanDesc)
                    }
                    put("favorite", favorite)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val docRef = colRef.document(snippetId)
                docPath = docRef.path
                val updates = buildMap<String, Any> {
                    put("title", cleanTitle)
                    put("language", cleanLang)
                    put("code", cleanCode)
                    put("description", cleanDesc)
                    put("favorite", favorite)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (snippetId == null) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleSnippetFavorite(userId: String, snippetId: String, newFavorite: Boolean): Result<Unit> {
        val docPath = "users/$userId/snippets/$snippetId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("snippets").document(snippetId)
                .update(
                    mapOf(
                        "favorite" to newFavorite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSnippet(userId: String, snippetId: String): Result<Unit> {
        val docPath = "users/$userId/snippets/$snippetId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid)
                .collection("snippets").document(snippetId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleGuideStep(
        userId: String,
        stepKey: String,
        completed: Boolean,
        existingProgress: Boolean,
        notes: String? = null
    ): Result<Unit> {
        val docPath = "users/$userId/guideProgress/$stepKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("guideProgress").document(stepKey)
            if (existingProgress) {
                val updates = buildMap<String, Any> {
                    put("completed", completed)
                    if (notes != null) {
                        put("notes", notes.trim().take(1000))
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("stepKey", stepKey)
                    put("completed", completed)
                    if (!notes.isNullOrBlank()) {
                        put("notes", notes.trim().take(1000))
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingProgress) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
