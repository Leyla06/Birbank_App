package com.example.birbank_app.domain.repository

import com.example.birbank_app.domain.model.Contact

interface ContactsRepository {
    suspend fun getContacts(): List<Contact>
}