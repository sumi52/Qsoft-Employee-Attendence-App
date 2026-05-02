package com.example.qfs.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qfs.model.LoginResponse
import com.example.qfs.repository.AuthRepository
import kotlinx.coroutines.launch
import retrofit2.Response


class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginResult = MutableLiveData<Result<LoginResponse>>()
    val loginResult: LiveData<Result<LoginResponse>> = _loginResult

    fun login(pin: String, password: String) {

        viewModelScope.launch {
            try {
                val response: Response<LoginResponse> =
                    repository.login(pin, password)

                if (response.isSuccessful && response.body() != null) {
                    _loginResult.value = Result.success(response.body()!!)
                } else {
                    _loginResult.value =
                        Result.failure(Exception("Login failed"))
                }

            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            }
        }
    }
}
