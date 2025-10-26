package com.example.desafio03.data.api

import com.example.desafio03.model.Offer
import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.http.GET

data class OfferDto(
    @SerializedName("id") val id: String?,
    @SerializedName("puesto") val puesto: String?,
    @SerializedName("empresa") val empresa: String?,
    @SerializedName("ubicacion") val ubicacion: String?,
    @SerializedName("descripcion") val descripcion: String?
) {
    fun toOffer(): Offer = Offer(
        id = id ?: "",
        title = puesto ?: "(sin título)",
        company = empresa ?: "(sin empresa)",
        location = ubicacion,
        description = descripcion
    )
}

typealias OffersResponse = List<OfferDto>

interface OffersApiService {
    @GET("jobs")
    fun getOffers(): Call<OffersResponse>
}
