package com.example.birbank_app.domain.model

class InsufficientFundsException : Exception("Kartda kifayət qədər vəsait yoxdur")
class CardNotFoundException : Exception("Kart tapılmadı")
class CurrencyMismatchException : Exception("Kartın valyutası köçürmə valyutası ilə uyğun deyil")