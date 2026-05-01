package com.example.qfs.viewmodel

import AttendanceRepository
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qfs.model.StoreResponse
import kotlinx.coroutines.launch
import java.io.File


class AttendanceViewModel : ViewModel() {
    private val repository = AttendanceRepository()

    private val _attendanceResult =
        MutableLiveData<Result<StoreResponse>>()

    val attendanceResult: LiveData<Result<StoreResponse>> = _attendanceResult

    private val _attendanceList =
        MutableLiveData<Result<StoreResponse>>()

    val attendanceList: LiveData<Result<StoreResponse>> = _attendanceList

    fun fetchAttendance(pin: String, date: String) {

        viewModelScope.launch {
            try {
                val response = repository.fetchAttendance(pin, date)

                if (response.isSuccessful && response.body() != null) {
                    _attendanceList.value = Result.success(response.body()!!)
                } else {
                    _attendanceList.value =
                        Result.failure(Exception("Fetch failed"))
                }

            } catch (e: Exception) {
                _attendanceList.value = Result.failure(e)
            }
        }
    }

    fun submitAttendance(userId: Int, card: Int, pin : String, file: File) {

        viewModelScope.launch {

            Log.d("AttendanceAPI", "submitAttendance called")
            Log.d("AttendanceAPI", "userId=$userId, card=$card, file=${file.name}")
            Log.d("AttendanceAPI", "pin=$pin")

            try {
                val response = repository.submitAttendance(userId, card, pin, file)

                Log.d("AttendanceAPI", "Response received: code=${response.code()}")

                if (response.isSuccessful && response.body() != null) {

                    Log.d("AttendanceAPI", "Success: ${response.body()}")

                    _attendanceResult.value = Result.success(response.body()!!)

                } else {

                    val errorBody = response.errorBody()?.string()

                    Log.e("AttendanceAPI", "Server error: $errorBody")

                    _attendanceResult.value =
                        Result.failure(Exception("Server error: $errorBody"))
                }

            } catch (e: Exception) {

                Log.e("AttendanceAPI", "Exception occurred", e)

                _attendanceResult.value = Result.failure(e)
            }
        }
    }

}