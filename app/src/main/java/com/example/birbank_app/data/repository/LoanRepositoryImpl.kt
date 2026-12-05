package com.example.birbank_app.data.repository

import com.example.birbank_app.data.remote.FirestoreCollections.LOANS
import com.example.birbank_app.data.remote.FirestoreCollections.USERS
import com.example.birbank_app.domain.repository.LoanRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

class LoanRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : LoanRepository {
    override suspend fun createCashLoan(
        phoneNumber: String,
        amount: Double,
        monthlyPayment: Double
    ) {
        val nextMonth = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }.time
        val loan = mapOf(
            "title" to "Cash loan",
            "remainingAmount" to amount,
            "monthlyPayment" to monthlyPayment,
            "nextPaymentDate" to SimpleDateFormat("dd.MM.yyyy", Locale.US).format(nextMonth),
            "currency" to "AZN"
        )
        firestore.collection(USERS).document(phoneNumber)
            .collection(LOANS)
            .add(loan)
            .await()
    }
}