package com.example.birbank_app.domain.usecase

import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.repository.ContactsRepository
import javax.inject.Inject

class GetContactsUseCase @Inject constructor(private val repository: ContactsRepository) {
    suspend operator fun invoke(): List<Contact> = repository.getContacts()
}