package com.smartticket.app.network

import com.smartticket.app.models.Ticket
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

private const val BASE_URL = "http://192.168.1.100:5000/"

interface ApiService {
    @GET("api/tickets")
    suspend fun getTickets(): Response<List<Ticket>>
}

object RetrofitClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
