package com.csmayur.windhands.api


import com.csmayur.windhands.model.LoginRequest
import com.csmayur.windhands.model.RegisterRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("auth/register")
    fun registerUser(
        @Body request: RegisterRequest
    ): Call<Any>

    @POST("auth/login")
    fun loginUser(
        @Body request: LoginRequest
    ): Call<Any>

}
