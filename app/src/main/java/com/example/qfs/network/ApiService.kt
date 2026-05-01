package com.example.qfs.network

import com.example.qfs.model.LoginResponse
import com.example.qfs.model.StoreResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {


    @FormUrlEncoded
    @POST("Api.php")
    suspend fun login(
        @Field("action") action: String = "login",
        @Field("pin") pin: String,
        @Field("password") password: String
    ): Response<LoginResponse>



    @Multipart
    @POST("Api.php")
    suspend fun submitAttendance(
        @Part("action") action: RequestBody,
        @Part("user_id") userId: RequestBody,
       // @Part("card_number") cardNumber: RequestBody,
        @Part("card") card: RequestBody,
        @Part("pin") pin: RequestBody,
        @Part image_data: MultipartBody.Part?
    ): Response<StoreResponse>


    @FormUrlEncoded
    @POST("Api.php")
    suspend fun fetchAttendance(
        @Field("action") action: String = "attendance",
        @Field("pin") pin: String,
        @Field("getdate") getdate: String
    ): Response<StoreResponse>

}