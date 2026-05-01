package com.example.qfs.model

data class LoginResponse(
    val status: String,
    val message: String,
    val data: UserData?
)



data class UserData(
    val id: Int,
    val name: String,
    val pin: String,
    val card_no: Int,
    val department: String,
    val token: String,
    val created_at: String,
    val updated_at: String
)
