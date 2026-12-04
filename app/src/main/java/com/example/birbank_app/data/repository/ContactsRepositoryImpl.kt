package com.example.birbank_app.data.repository

import android.content.Context
import android.provider.ContactsContract
import com.example.birbank_app.domain.model.Contact
import com.example.birbank_app.domain.model.PhoneNumber.normalizePhone
import com.example.birbank_app.domain.repository.ContactsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ContactsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ContactsRepository {
    override suspend fun getContacts(): List<Contact> = withContext(Dispatchers.IO) {
        val result = LinkedHashMap<String, Contact>()
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} COLLATE LOCALIZED ASC"
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(projection[0])
            val nameIdx = cursor.getColumnIndexOrThrow(projection[1])
            val numberIdx = cursor.getColumnIndexOrThrow(projection[2])
            while (cursor.moveToNext()) {
                val phone = normalizePhone(cursor.getString(numberIdx).orEmpty()) ?: continue
                if (phone in result) continue
                result[phone] = Contact(
                    id = cursor.getString(idIdx).orEmpty(),
                    name = cursor.getString(nameIdx).orEmpty().ifBlank { phone },
                    phone = phone
                )
            }
        }
        result.values.toList()
    }
}