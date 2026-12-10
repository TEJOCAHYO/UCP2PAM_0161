package com.example.peternakanku.data.remote

import com.example.peternakanku.data.model.HewanRequest
import com.example.peternakanku.data.model.LoginRequest
import com.example.peternakanku.data.model.RegisterRequest
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<JsonElement>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<JsonElement>

    @GET("hewan")
    suspend fun getAllHewan(
        @Query("search") search: String? = null,
        @Query("jenis") jenis: String? = null
    ): Response<JsonElement>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<JsonElement>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<JsonElement>

    @PUT("hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body request: HewanRequest): Response<JsonElement>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<JsonElement>
}
