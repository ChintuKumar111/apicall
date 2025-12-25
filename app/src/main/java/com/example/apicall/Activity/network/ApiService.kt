package com.example.apicall.Activity.network

import com.example.apicall.Activity.UserModels.UserResponse
import retrofit2.Response
import retrofit2.http.GET

interface ApiService {

    @GET("android-assesment/profile/refs/heads/main/data.json")
    suspend fun getUserProfile(): Response<UserResponse>
}
