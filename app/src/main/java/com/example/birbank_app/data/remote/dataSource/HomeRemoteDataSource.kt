package com.example.birbank_app.data.remote.dataSource

import com.example.birbank_app.data.remote.FirestoreCollections.LOANS
import com.example.birbank_app.data.remote.FirestoreCollections.MARKET_PRODUCTS
import com.example.birbank_app.data.remote.FirestoreCollections.MOBILE_NUMBERS
import com.example.birbank_app.data.remote.FirestoreCollections.USERS
import com.example.birbank_app.data.remote.dto.LoanDto
import com.example.birbank_app.data.remote.dto.MarketProductDto
import com.example.birbank_app.data.remote.dto.MobileNumberDto
import com.example.birbank_app.data.remote.observeObjects
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class HomeRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeLoans(phoneNumber: String): Flow<List<LoanDto>> =
        userCollection(phoneNumber, LOANS).observeObjects<LoanDto>()
    fun observeMobileNumbers(phoneNumber: String): Flow<List<MobileNumberDto>> =
        userCollection(phoneNumber, MOBILE_NUMBERS).observeObjects<MobileNumberDto>()
    suspend fun getMarketProducts(): List<MarketProductDto> =
        firestore.collection(MARKET_PRODUCTS)
            .get()
            .await()
            .toObjects(MarketProductDto::class.java)
    private fun userCollection(phoneNumber: String, name: String): CollectionReference =
        firestore.collection(USERS).document(phoneNumber).collection(name)

    suspend fun addMobileNumber(
        phoneNumber: String,
        number: String,
        name: String,
        operator: String
    ): Boolean {
        val collection = userCollection(phoneNumber, MOBILE_NUMBERS)
        val alreadyExists = !collection.whereEqualTo("number", number).limit(1).get().await().isEmpty
        if (alreadyExists) return false
        collection.add(
            mapOf(
                "number" to number,
                "name" to name,
                "operator" to operator,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        return true
    }
}