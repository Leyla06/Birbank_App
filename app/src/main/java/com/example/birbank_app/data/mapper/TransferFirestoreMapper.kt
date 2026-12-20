package com.example.birbank_app.data.mapper

import com.example.birbank_app.domain.model.Transfer
import com.google.firebase.firestore.FieldValue

fun Transfer.toFirestoreMap(): Map<String, Any> = hashMapOf(
    "senderPhone" to senderPhone,
    "recipient" to recipient,
    "recipientType" to recipientType.name,
    "amountMinor" to amountMinor,
    "currency" to currency.name,
    "purpose" to purpose.name,
    "sourceCardId" to sourceCardId,
    "sourceCardLast4" to sourceCardLast4,
    "createdAt" to FieldValue.serverTimestamp()
)
fun Transfer.toHistoryMap(): Map<String, Any> = hashMapOf(
    "title" to recipient,
    "category" to "TRANSFER",
    "type" to "EXPENSE",
    "amount" to amountMinor / 100.0,
    "currency" to currency.name,
    "createdAt" to FieldValue.serverTimestamp()
)