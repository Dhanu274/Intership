package com.surakshasetu.v2.data.response

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ResponseRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun registerResponder(responder: Responder): Result<Unit> {
        return try {
            firestore.collection("response_grid")
                .document("active_responders")
                .collection("list")
                .document(responder.id.ifEmpty { "USER_123" })
                .set(responder)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getActiveResponders(): Flow<List<Responder>> = callbackFlow {
        val listener = firestore.collection("response_grid")
            .document("active_responders")
            .collection("list")
            .whereEqualTo("isAvailable", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val responders = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Responder::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(responders)
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateLocation(id: String, lat: Double, lng: Double) {
        try {
            firestore.collection("response_grid")
                .document("active_responders")
                .collection("list")
                .document(id)
                .update(
                    mapOf(
                        "latitude" to lat,
                        "longitude" to lng,
                        "lastUpdated" to System.currentTimeMillis()
                    )
                ).await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
