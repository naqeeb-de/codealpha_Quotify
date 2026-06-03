package com.igris.quotify.data.api

import com.google.gson.annotations.SerializedName

data class QuoteDto(
    @SerializedName("q") val content: String,
    @SerializedName("a") val author: String
)