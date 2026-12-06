package com.example.ternakku.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @GET("hewan")
    suspend fun getAll(): Response<ApiResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getById(@Path("id") id: Int): Response<ApiResponse<Hewan>>

    @POST("hewan")
    suspend fun create(@Body body: HewanRequest): Response<ApiResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body body: HewanRequest,
    ): Response<ApiResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}
