package com.example.birbank_app.domain.model

class InsufficientFundsException : Exception("Insufficient funds on the card")
class CardNotFoundException : Exception("Card not found")
class CurrencyMismatchException : Exception("Card currency does not match transfer currency")