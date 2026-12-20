
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.remote

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

data class NominatimResponse(
    val display_name: String?
)

data class NominatimSearchResult(
    val lat: String?,
    val lon: String?,
    val display_name: String?
)

interface NominatimApi {

    @GET("reverse")
    suspend fun reverseGeocode(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("format") format: String = "jsonv2",
        @Query("addressdetails") addressDetails: Int = 1,
        @Header("User-Agent") userAgent: String
    ): NominatimResponse

    @GET("search")
    suspend fun searchLocation(
        @Query("q") query: String,
        @Query("format") format: String = "jsonv2",
        @Query("limit") limit: Int = 5,
        @Header("User-Agent") userAgent: String
    ): List<NominatimSearchResult>
}
