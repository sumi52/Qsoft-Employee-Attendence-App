package com.example.qfs.repository

import com.example.qfs.model.LoginResponse
import com.example.qfs.network.RetrofitClient
import retrofit2.Response


class AuthRepository {

    suspend fun login(pin: String, password: String): Response<LoginResponse> {
        return RetrofitClient.api.login(pin = pin, password = password)
    }
}