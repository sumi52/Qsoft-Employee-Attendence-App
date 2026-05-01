package com.example.qfs.model

data class StoreResponse(
    val status: String,
    val message: String,
    val data: List<StoreResponseData>
)

data class StoreResponseData(
    val id: Int,
    val pin: String,
    val indate: String?,
    val intime: String?,
    val ext_date: String?,
    val ext_time: String?,
    val status: String?
)
