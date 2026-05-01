import android.util.Log
import com.example.qfs.model.StoreResponse
import com.example.qfs.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File

class AttendanceRepository {

    suspend fun submitAttendance(
        userId: Int,
        card: Int,
        pin: String,
        imageFile: File
    ): Response<StoreResponse> {

        try {
            // 🔍 Log input data
            Log.d("API_DEBUG", "userId: $userId")
            Log.d("API_DEBUG", "card: $card")
            Log.d("API_DEBUG", "pin: $pin")
            Log.d("API_DEBUG", "image path: ${imageFile.absolutePath}")
            Log.d("API_DEBUG", "image exists: ${imageFile.exists()}")

            // 1. Convert to RequestBody
            val actionBody = "store_attendance"
                .toRequestBody("text/plain".toMediaTypeOrNull())

            val userIdBody = userId.toString()
                .toRequestBody("text/plain".toMediaTypeOrNull())

            val cardBody = card.toString()
                .toRequestBody("text/plain".toMediaTypeOrNull())

            val pinBody = pin.toString()
                .toRequestBody("text/plain".toMediaTypeOrNull())

            // 2. Image
            val requestFile = imageFile
                .asRequestBody("image/jpeg".toMediaTypeOrNull())

            val imagePart = MultipartBody.Part.createFormData(
                "image_data",
                imageFile.name,
                requestFile
            )

            Log.d("API_DEBUG", "Multipart created successfully")

            // 3. API call
            val response = RetrofitClient.api.submitAttendance(
                action = actionBody,
                userId = userIdBody,
                card = cardBody,
                pin = pinBody,
                image_data = imagePart
            )

            // 🔍 Log response
            Log.d("API_DEBUG", "Response Code: ${response.code()}")

            if (response.isSuccessful) {
                Log.d("API_DEBUG", "Response Body: ${response.body()}")
            } else {
                Log.e("API_DEBUG", "Error Body: ${response.errorBody()?.string()}")
            }

            return response

        } catch (e: Exception) {
            Log.e("API_DEBUG", "Exception: ${e.message}", e)
            throw e
        }
    }

    suspend fun fetchAttendance(pin: String, date: String): Response<StoreResponse> {

        try {
            Log.d("API_DEBUG", "Fetching attendance: pin=$pin date=$date")

            val response = RetrofitClient.api.fetchAttendance("attendance", pin, date)

            Log.d("API_DEBUG", "Fetch Response Code: ${response.code()}")

            if (response.isSuccessful) {
                Log.d("API_DEBUG", "Fetch Body: ${response.body()}")
            } else {
                Log.e("API_DEBUG", "Fetch Error: ${response.errorBody()?.string()}")
            }

            return response

        } catch (e: Exception) {
            Log.e("API_DEBUG", "Fetch Exception: ${e.message}", e)
            throw e
        }
    }
}