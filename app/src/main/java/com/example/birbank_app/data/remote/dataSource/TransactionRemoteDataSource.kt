package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.remote.FirestoreCollections.CARDS
import com.example.birbank_app.data.remote.FirestoreCollections.TRANSACTIONS
import com.example.birbank_app.data.remote.FirestoreCollections.USERS
import com.example.birbank_app.data.remote.dto.TransactionDto
import com.example.birbank_app.data.remote.observeObjects
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeCardTransactions(
        phoneNumber: String,
        cardId: String,
        limit: Long
    ): Flow<List<TransactionDto>> =
        firestore.collection(USERS).document(phoneNumber)
            .collection(CARDS).document(cardId)
            .collection(TRANSACTIONS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .observeObjects<TransactionDto>()
}