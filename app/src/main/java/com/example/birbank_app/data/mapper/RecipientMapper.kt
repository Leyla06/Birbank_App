package com.example.birbank_app.data.mapper

import com.example.birbank_app.data.remote.dto.RecipientDto
import com.example.birbank_app.domain.model.Recipient
import com.example.birbank_app.domain.model.TransferType

fun RecipientDto.toDomain() = Recipient(
    id = id,
    name = name,
    target = target,
    type = TransferType.entries.firstOrNull { it.name == type } ?: TransferType.TO_CARD
)