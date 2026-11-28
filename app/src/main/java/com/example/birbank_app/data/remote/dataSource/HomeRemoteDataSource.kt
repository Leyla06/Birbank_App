package com.example.birbank_app.data.remote.dataSource

import android.system.Os.close
import com.example.birbank_app.data.remote.dto.BankCardDto
import com.example.birbank_app.data.remote.dto.LoanDto
import com.example.birbank_app.data.remote.dto.MarketProductDto
import com.example.birbank_app.data.remote.dto.MobileNumberDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.jvm.java

class HomeRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    fun observeCards(phoneNumber: String): Flow<List<BankCardDto>> =
        observeUserCollection(phoneNumber, "cards")

    fun observeLoans(phoneNumber: String): Flow<List<LoanDto>> =
        observeUserCollection(phoneNumber, "loans")

    fun observeMobileNumbers(phoneNumber: String): Flow<List<MobileNumberDto>> =
        observeUserCollection(phoneNumber, "mobile_numbers")

    suspend fun getMarketProducts(): List<MarketProductDto> =
        firestore
            .collection("market_products")
            .get()
            .await()
            .toObjects(MarketProductDto::class.java)

    private inline fun <reified T : Any> observeUserCollection(
        phoneNumber: String,
        collection: String
    ): Flow<List<T>> = callbackFlow {
        val registration = firestore
            .collection("users")
            .document(phoneNumber)
            .collection(collection)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObjects(T::class.java).orEmpty())
            }
        awaitClose { registration.remove() }
    }
}