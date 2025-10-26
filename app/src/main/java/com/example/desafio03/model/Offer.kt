package com.example.desafio03.model

data class Offer(
    val id: String,
    val title: String,
    val company: String,
    val location: String? = null,
    val description: String? = null
)
