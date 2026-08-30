package com.example.livraisonia.data.remote.api

import com.example.livraisonia.data.model.ForgotPasswordRequest
import com.example.livraisonia.data.model.LoggedUser
import com.example.livraisonia.data.model.LoginRequest
import com.example.livraisonia.data.model.LoginResponse
import com.example.livraisonia.data.model.MessageResponse
import com.example.livraisonia.data.model.ResetPasswordRequest
import com.example.livraisonia.data.model.VerifyEmailRequest
import com.example.livraisonia.data.model.VerifyEmailResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {
    @POST("resto_api/users/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("resto_api/users/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): Response<VerifyEmailResponse>

    @POST("resto_api/users/forgotPassword")
    suspend fun forgotPassword(@Body request : ForgotPasswordRequest) : Response <MessageResponse>

    @POST("resto_api/users/resetPassword")
    suspend fun  resetPassword(@Body request: ResetPasswordRequest): Response<MessageResponse>


    @GET("resto_api/users/me")
    suspend fun getCurrentUser(@Header("Authorization") token: String): Response<LoggedUser>

}