package com.surakshasetu.v2.data.guardian

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class GuardianRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val currentUserId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: "ANONYMOUS"

    fun getGuardians(): Flow<List<GuardianMember>> = callbackFlow {
        val listener = firestore.collection("guardian_network")
            .document(currentUserId)
            .collection("guardians")
            .orderBy("addedTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val guardians = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(GuardianMember::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(guardians)
            }
        awaitClose { listener.remove() }
    }

    suspend fun addGuardian(guardian: GuardianMember): Result<Unit> {
        return try {
            val existing = firestore.collection("guardian_network")
                .document(currentUserId)
                .collection("guardians")
                .whereEqualTo("contactNumber", guardian.contactNumber)
                .get()
                .await()

            if (!existing.isEmpty) {
                return Result.failure(Exception("Duplicate Guardian detected!"))
            }

            firestore.collection("guardian_network")
                .document(currentUserId)
                .collection("guardians")
                .add(guardian)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGuardian(guardian: GuardianMember): Result<Unit> {
        return try {
            if (guardian.id.isNotEmpty()) {
                firestore.collection("guardian_network")
                    .document(currentUserId)
                    .collection("guardians")
                    .document(guardian.id)
                    .set(guardian)
                    .await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteGuardian(guardianId: String): Result<Unit> {
        return try {
            firestore.collection("guardian_network")
                .document(currentUserId)
                .collection("guardians")
                .document(guardianId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
