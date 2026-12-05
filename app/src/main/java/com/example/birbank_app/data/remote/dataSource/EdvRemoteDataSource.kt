package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.remote.FirestoreCollections.EDV_RECEIPTS
import com.example.birbank_app.data.remote.FirestoreCollections.USERS
import com.example.birbank_app.domain.model.EdvAccount
import com.example.birbank_app.domain.model.EdvReceipt
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class EdvRemoteDataSource @Inject constructor(private val firestore: FirebaseFirestore) {
    private fun user(phoneNumber: String) = firestore.collection(USERS).document(phoneNumber)
    fun observeAccount(phoneNumber: String): Flow<EdvAccount> = callbackFlow {
        val registration = user(phoneNumber).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.toEdvAccount() ?: EdvAccount())
        }
        awaitClose { registration.remove() }
    }
    fun observeReceipts(phoneNumber: String): Flow<List<EdvReceipt>> = callbackFlow {
        val registration = user(phoneNumber)
            .collection(EDV_RECEIPTS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.documents.orEmpty().map { it.toEdvReceipt() })
            }
        awaitClose { registration.remove() }
    }
    suspend fun updateUserField(phoneNumber: String, field: String, value: Any) {
        user(phoneNumber).set(mapOf(field to value), SetOptions.merge()).await()
    }
    private fun DocumentSnapshot.toEdvAccount() = EdvAccount(
        isJoined = get("edvJoined") as? Boolean ?: true,
        isHiddenOnHome = get("edvHidden") as? Boolean ?: false,
        autoAddReceipts = get("edvAutoReceipts") as? Boolean ?: false,
        fiscalId = get("fiscalId") as? String ?: ""
    )
    private fun DocumentSnapshot.toEdvReceipt() = EdvReceipt(
        id = id,
        title = getString("title").orEmpty(),
        amount = (get("amount") as? Number)?.toDouble() ?: 0.0,
        createdAtMillis = getTimestamp("createdAt")?.toDate()?.time ?: 0L,
        isPending = getString("status").equals("PENDING", ignoreCase = true)
    )
}