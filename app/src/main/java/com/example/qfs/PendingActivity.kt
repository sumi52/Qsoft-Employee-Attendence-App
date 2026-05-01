package com.example.qfs

import DataModel.User
import DataModel.UserDatabase
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.ImageView
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.qfs.databinding.ActivityPendingBinding
import com.example.qfs.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File


class PendingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPendingBinding
    private lateinit var db: UserDatabase
    private var pin: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPendingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = UserDatabase.getDBInstance(this)

        pin = intent.getStringExtra("pin") ?: ""
        Log.d("PendingDebug", "Received PIN = $pin")

        binding.submitBtn.setOnClickListener {
            submitPendingData()
        }

        loadPendingData()
    }

    private fun loadPendingData() {
        lifecycleScope.launch {
            val pendingList = withContext(Dispatchers.IO) {
                db.userInfoDAO().getAllUserInfo()
            }

            Log.d("PendingDebug", "DB Data Size = ${pendingList.size}")

            val mappedList = pendingList.map {
                User().apply {
                    setPin(it.pin)
                    setIndate(it.indate)
                    setIntime(it.intime)
                    setExt_date(it.ext_date)
                    setExt_time(it.ext_time)
                    setStatus(it.status)
                    setPhoto_path(it.photo_path)
                }
            }

            showTable(mappedList)
        }
    }

    private fun showTable(list: List<User>) {
        binding.tableLayout.removeAllViews()
        addTableHeader()

        if (list.isEmpty()) {
            val row = TableRow(this)
            val tv = TextView(this).apply {
                text = "No Pending Data"
                gravity = Gravity.CENTER
                setPadding(20, 40, 20, 40)
            }
            row.addView(tv)
            binding.tableLayout.addView(row)
            return
        }

        list.forEach { user ->
            val row = TableRow(this)

            fun cell(text: String): TextView {
                return TextView(this).apply {
                    this.text = text
                    gravity = Gravity.CENTER
                    textSize = 12f
                    setPadding(8, 8, 8, 8)
                    layoutParams = TableRow.LayoutParams(0, 130, 1f)
                }
            }

            row.addView(cell(user.indate ?: "-"))
            row.addView(cell(user.intime ?: "-"))
            row.addView(cell(user.ext_time ?: "-"))

            val statusText = when (user.status) {
                "U" -> "Pending"
                "P" -> "Present"
                "A" -> "Absent"
                "L" -> "Late"
                "H" -> "Half Day"
                else -> "-"
            }

            row.addView(cell(statusText))

            val imageView = ImageView(this).apply {
                layoutParams = TableRow.LayoutParams(0, 130, 1f)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }

            if (!user.photo_path.isNullOrEmpty()) {
                Glide.with(this)
                    .load(user.photo_path)
                    .placeholder(android.R.color.darker_gray)
                    .error(android.R.color.darker_gray)
                    .into(imageView)
            }

            row.addView(imageView)
            binding.tableLayout.addView(row)
        }
    }

    private fun addTableHeader() {
        val row = TableRow(this)
        row.setBackgroundColor(0xFF1976D2.toInt())

        val headers = arrayOf("Date", "In Time", "Exit Time", "Status", "Image")

        headers.forEach { title ->
            val tv = TextView(this).apply {
                text = title
                setTextColor(0xFFFFFFFF.toInt())
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                textSize = 12f
                setPadding(20, 20, 20, 20)
                layoutParams = TableRow.LayoutParams(0, 100, 1f)
            }
            row.addView(tv)
        }

        binding.tableLayout.addView(row)
    }

    private fun submitPendingData() {
        lifecycleScope.launch {

            val firstItem = withContext(Dispatchers.IO) {
                db.userInfoDAO().getFirstPending()   // 👉 only first item
            }

            if (firstItem == null) {
                Toast.makeText(this@PendingActivity, "No Pending Data", Toast.LENGTH_SHORT).show()
                return@launch
            }

            Log.d("SubmitDebug", "SENDING FIRST ITEM ID = ${firstItem.id}")

            try {
                val actionBody = "store_attendance"
                    .toRequestBody("text/plain".toMediaTypeOrNull())

                val userIdBody = "1"
                    .toRequestBody("text/plain".toMediaTypeOrNull())

                val cardBody = "15"
                    .toRequestBody("text/plain".toMediaTypeOrNull())

                val pinValue = firstItem.pin?.trim() ?: ""

                if (pinValue.isBlank()) {
                    Log.e("SubmitDebug", "INVALID PIN -> SKIPPING")
                    return@launch
                }

                val pinBody = pinValue
                    .toRequestBody("text/plain".toMediaTypeOrNull())

                var imagePart: MultipartBody.Part? = null

                if (!firstItem.photo_path.isNullOrEmpty()) {
                    val file = File(firstItem.photo_path!!)

                    if (file.exists()) {
                        val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())

                        imagePart = MultipartBody.Part.createFormData(
                            "image_data",
                            file.name,
                            requestFile
                        )
                    } else {
                        Log.e("SubmitDebug", "IMAGE FILE NOT FOUND")
                    }
                }

                val response = RetrofitClient.api.submitAttendance(
                    actionBody,
                    userIdBody,
                    cardBody,
                    pinBody,
                    imagePart
                )

                Log.d("SubmitDebug", "RESPONSE = ${response.body()}")

                if (response.isSuccessful && response.body()?.status == "success") {

                    withContext(Dispatchers.IO) {
                        db.userInfoDAO().deleteUserInfoId(firstItem.id)
                    }

                    Log.d("SubmitDebug", "DELETED ID = ${firstItem.id}")

                    Toast.makeText(this@PendingActivity, "1 Item Submitted", Toast.LENGTH_SHORT).show()

                } else {
                    Log.e("SubmitDebug", "FAILED = ${response.errorBody()?.string()}")
                }

            } catch (e: Exception) {
                Log.e("SubmitDebug", "EXCEPTION = ${e.message}")
            }

            loadPendingData()
        }
    }


//    private fun submitPendingData() {
//        lifecycleScope.launch {
//
//            val pendingList = withContext(Dispatchers.IO) {
//                db.userInfoDAO().getAllUserInfo()
//                //db.userInfoDAO().getAllUserInfoByPin(pin)
//            }
//
//            Log.d("SubmitDebug", "TOTAL PENDING = ${pendingList.size}")
//
//            if (pendingList.isEmpty()) {
//                Toast.makeText(this@PendingActivity, "No Pending Data", Toast.LENGTH_SHORT).show()
//                return@launch
//            }
//
//            for (item in pendingList) {
//
//                Log.d("SubmitDebug", "---- SENDING ITEM ----")
//                Log.d("SubmitDebug", "ID = ${item.id}")
//                Log.d("SubmitDebug", "PIN = ${item.pin}")
//                Log.d("SubmitDebug", "IMAGE = ${item.photo_path}")
//
//                try {
//                    val actionBody = "store_attendance"
//                        .toRequestBody("text/plain".toMediaTypeOrNull())
//
//                    val userIdBody = "1"
//                        .toRequestBody("text/plain".toMediaTypeOrNull())
//
//                    val cardBody = "15"
//                        .toRequestBody("text/plain".toMediaTypeOrNull())
//
////                    val pinValue = item.pin ?: ""
////                    if (pinValue.isEmpty()) {
////                        Log.e("SubmitDebug", "SKIPPED EMPTY PIN")
////                        continue
////                    }
//                    val pinValue = item.pin?.trim()
//
//                    if (pinValue.isNullOrBlank()) {
//                        Log.e("SubmitDebug", "SKIP ID=${item.id} PIN INVALID")
//                        continue
//                    }
////                    val pinValue = item.pin?.trim() ?: ""
////
////                    if (pinValue.isBlank()) {
////                        Log.e("SubmitDebug", "INVALID PIN -> SKIPPING ID = ${item.id}")
////                        continue
////                    }
//
//                    val pinBody = pinValue
//                        .toRequestBody("text/plain".toMediaTypeOrNull())
//
//                    var imagePart: MultipartBody.Part? = null
//
//                    if (!item.photo_path.isNullOrEmpty()) {
//                        val file = File(item.photo_path!!)
//
//                        Log.d("SubmitDebug", "FILE EXISTS = ${file.exists()}")
//
//                        if (file.exists()) {
//                            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
//
//                            imagePart = MultipartBody.Part.createFormData(
//                                "image_data",
//                                file.name,
//                                requestFile
//                            )
//                        } else {
//                            Log.e("SubmitDebug", "IMAGE FILE NOT FOUND")
//                        }
//                    }
//
//                    Log.d("SubmitDebug", "CALLING API...")
//
//                    val response = RetrofitClient.api.submitAttendance(
//                        actionBody,
//                        userIdBody,
//                        cardBody,
//                        pinBody,
//                        imagePart
//                    )
//
//                    Log.d("SubmitDebug", "RESPONSE CODE = ${response.code()}")
//                    Log.d("SubmitDebug", "RESPONSE BODY = ${response.body()}")
//
//                    if (response.isSuccessful && response.body()?.status == "success") {
//
//                        withContext(Dispatchers.IO) {
//                            db.userInfoDAO().deleteUserInfoId(item.id)
//                        }
//
//                        Log.d("SubmitDebug", "SUCCESS + DELETED ID = ${item.id}")
//
//                    } else {
//                        Log.e("SubmitDebug", "FAILED RESPONSE = ${response.errorBody()?.string()}")
//                    }
//
//                } catch (e: Exception) {
//                    Log.e("SubmitDebug", "EXCEPTION = ${e.message}")
//                }
//            }
//
//            loadPendingData()
//
//            Toast.makeText(
//                this@PendingActivity,
//                "Submit Completed",
//                Toast.LENGTH_SHORT
//            ).show()
//        }
//    }

}