package com.example.qfs.model

data class AttendanceResponse(
    val status: String,
    val message: String,
    val data: List<AttendanceItem>
)



data class AttendanceItem(
    val pin: String,
    val indate: String?,
    val intime: String?,
    val ext_date: String?,
    val ext_time: String?,
    val status: String?
)

//data class SimpleResponse(
    //val status: String,
   // val message: String
//)
