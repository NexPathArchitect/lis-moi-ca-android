package com.lismoica.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

const val URL_BASE = "https://health-products.canada.ca/api/"
const val DELAI_RESEAU_SECONDES: Long = 10

val json = Json { ignoreUnknownKeys = true }

fun creerSanteCanadaApi(): SanteCanadaApi {
    val client = OkHttpClient.Builder()
        .connectTimeout(DELAI_RESEAU_SECONDES, TimeUnit.SECONDS)
        .readTimeout(DELAI_RESEAU_SECONDES, TimeUnit.SECONDS)
        .callTimeout(DELAI_RESEAU_SECONDES, TimeUnit.SECONDS)
        .build()

    val contentType = "application/json".toMediaType()

    val retrofit = Retrofit.Builder()
        .baseUrl(URL_BASE)
        .client(client)
        .addConverterFactory(json.asConverterFactory(contentType))
        .build()

    return retrofit.create(SanteCanadaApi::class.java)
}
