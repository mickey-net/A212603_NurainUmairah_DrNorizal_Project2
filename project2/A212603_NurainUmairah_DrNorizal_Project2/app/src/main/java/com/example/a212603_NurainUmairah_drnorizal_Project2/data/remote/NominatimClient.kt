
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NominatimClient {

    private const val BASE_URL =
        "https://nominatim.openstreetmap.org/"

    val api: NominatimApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) //convert json kepada kotlin
            .build()
            .create(NominatimApi::class.java)
    }
}
