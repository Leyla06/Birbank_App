package com.example.birbank_app.data.repository

import com.example.birbank_app.core.suspendRunCatching
import com.example.birbank_app.data.remote.dto.QueueReservationDto
import com.example.birbank_app.domain.model.CustomerType
import com.example.birbank_app.domain.model.QueueReservation
import com.example.birbank_app.domain.repository.QueueRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.random.Random

class QueueRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : QueueRepository {
    private val collection = firestore.collection("queue_reservations")
    override fun observeReservations(phone: String): Flow<List<QueueReservation>> = callbackFlow {
        val normalizedPhone = phone.trim()
        val query = if (normalizedPhone.isNotBlank()) {
            collection.whereEqualTo("phone", normalizedPhone)
        } else {
            collection
        }
        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val list = snapshot?.documents
                ?.mapNotNull { doc ->
                    doc.toObject(QueueReservationDto::class.java)?.copy(id = doc.id)?.toDomain()
                }
                ?.sortedByDescending { it.createdAtMillis }
                .orEmpty()
            trySend(list)
        }
        awaitClose { registration.remove() }
    }
    override suspend fun createReservation(
        phone: String,
        customerType: CustomerType,
        serviceType: String,
        branchName: String,
        date: String,
        time: String
    ): Result<QueueReservation> = suspendRunCatching {
        val docRef = collection.document()
        val now = System.currentTimeMillis()
        val prefix = if (customerType == CustomerType.INDIVIDUALS) "A" else "B"
        val ticket = "$prefix-${Random.nextInt(100, 999)}"
        val dto = QueueReservationDto(
            id = docRef.id,
            ticketNumber = ticket,
            phone = phone.trim(),
            customerType = customerType.name,
            serviceType = serviceType,
            branchName = branchName,
            date = date,
            time = time,
            createdAtMillis = now
        )
        docRef.set(dto).await()
        dto.toDomain()
    }
}