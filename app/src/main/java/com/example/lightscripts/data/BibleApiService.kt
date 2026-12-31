package com.example.lightscripts.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BibleApiService {
    @GET("/{reference}")
    suspend fun getPassage(
        @Path("reference") reference: String,
        @Query("translation") translation: String = "kjv"
    ): BibleResponse
}

object BibleApi {
    val service: BibleApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://bible-api.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BibleApiService::class.java)
    }
}