package com.example.desafio03.model

data class ApplicationRequest(
    val id: Long = 0,
    val userId: String,
    val offerId: String,
    var status: String = "PENDIENTE",
    val date: Long = System.currentTimeMillis(),
    val notes: String? = null,
    val offerTitle: String? = null
)
