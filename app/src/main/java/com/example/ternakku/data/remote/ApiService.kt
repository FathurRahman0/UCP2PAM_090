
package com.example.ternakku.data.remote

import com.example.ternakku.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // =========================
    // AUTHENTICATION
    // =========================

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    // =========================
    // HEWAN
    // =========================

    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<HewanResponse>

    @POST("hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<HewanResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<Unit>
}
