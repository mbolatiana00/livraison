package com.example.livraisonia.data.remote.dto

import com.squareup.moshi.JsonClass


@JsonClass(generateAdapter = true)
data class SendOtpRequest(
    val phone : String
)


@JsonClass(generateAdapter = true)
data class SendOtpResponse(
    val message : String?=null,
    val success : Boolean
)

@JsonClass(generateAdapter = true)

data class VerifyOtpRequest(
    val phone: String,
    val otp : String
)

@JsonClass(generateAdapter = true)
data class VerifyOtpResponse(
    val token : String,
    val livreur : LivreurDTO
)

@JsonClass(generateAdapter = true)
data class LivreurDTO(
    val id : Int,
    val nom : String,
    val prenom : String,
    val phone: String?=null,
    val email : String,
    val vehicule : String,
    val status : String?=null
)

@JsonClass(generateAdapter = true)
data class ResendOtpRequest(
    val phone : String
)

