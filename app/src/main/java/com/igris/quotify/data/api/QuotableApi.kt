package com.igris.quotify.data.api

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

interface QuotableApi {
    @GET("api/quotes")
    suspend fun getQuotes(): List<QuoteDto>
}

data class QuoteResponse(
    @SerializedName("results") val results: List<QuoteDto>,
    @SerializedName("count")   val count: Int,
    @SerializedName("page")    val page: Int
)