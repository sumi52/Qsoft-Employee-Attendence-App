package com.example.qfs

import DataModel.User
import DataModel.UserDatabase
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.Gravity
import android.widget.ImageView
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.qfs.databinding.ActivityFourBinding
import com.example.qfs.viewmodel.AttendanceViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FourActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFourBinding
    private lateinit var db: UserDatabase
//    private lateinit var submitBtn: Button
//    private lateinit var imageView: ImageView
    private val viewModel: AttendanceViewModel by viewModels()

    private var selectedDate: String = ""   // yyyy-MM
    private val REQUEST_IMAGE = 100

    private var userId = 0
    private var card = 0
    private var pin: String? = ""

    private var allAttendanceList: List<User> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFourBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = UserDatabase.getDBInstance(this)

        userId = intent.getIntExtra("id", 0)
        card = intent.getIntExtra("card_number", 0)
        pin = intent.getStringExtra("pin")
        Log.d("pin_check", "onCreate: "+ pin )

        if (pin.isNullOrEmpty()) {
            Toast.makeText(this, "Invalid PIN", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        Log.d("pin_check", "onCreate: "+ pin )



        setupDatePickers()
        val calendar = Calendar.getInstance()

        selectedDate = String.format(
            "%04d-%02d",
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1
        )

        // val calendar = Calendar.getInstance()

        binding.yearPicker.value = calendar.get(Calendar.YEAR)
        binding.monthPicker.value = calendar.get(Calendar.MONTH)

        observeViewModel()
        //loadLocalData()
        loadCombinedData()

        // ✅ BUTTON CLICK OPENS CAMERA
        binding.createNewButtonId.setOnClickListener {
            openCamera()
        }

        binding.btnOk.setOnClickListener {
            val year = binding.yearPicker.value
            val month = binding.monthPicker.value + 1
            loadAttendanceForMonth(year, month)
        }
//        binding.submitBtn.setOnClickListener {
//            val intent = Intent(this, PendingActivity::class.java)
//            intent.putExtra("pin", pin)
//            startActivity(intent)
//        }

//        binding.submitBtn.setOnClickListener {
//            val intent = Intent(this, PendingActivity::class.java)
//            intent.putExtra("pin", pin)
//            startActivity(intent)
//        }
    }

    private fun loadAttendanceForMonth(year: Int, month: Int) {

        val selectedMonth = String.format("%04d-%02d", year, month)
        selectedDate = selectedMonth

        val apiDate = "$selectedMonth-01"

        viewModel.fetchAttendance(pin!!, apiDate)

    }

    // ================= CAMERA LAUNCHER =================
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->

            if (result.resultCode == Activity.RESULT_OK) {
                val bitmap = result.data?.extras?.get("data") as Bitmap
                saveImageAndAttendance(bitmap)
            }
        }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 1)
            return
        }

        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        cameraLauncher.launch(intent)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 1 &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        }
    }
    // ================== CAMERA ==================
//    private fun openCamera() {
//        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
//            != PackageManager.PERMISSION_GRANTED
//        ) {
//            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 1)
//        } else {
//            startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), REQUEST_IMAGE)
//        }
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//
//        if (requestCode == REQUEST_IMAGE && resultCode == Activity.RESULT_OK) {
//            val bitmap = data?.extras?.get("data") as Bitmap
//            saveImageAndAttendance(bitmap)
//        }
//    }

    // ================== SAVE ==================

    private fun saveImageAndAttendance(bitmap: Bitmap) {
        lifecycleScope.launch {

            val file = File(
                getExternalFilesDir(null),
                "attendance_${System.currentTimeMillis()}.jpg"
            )

            try {
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                    out.flush()
                }

                if (!file.exists() || file.length() <= 0) {
                    Toast.makeText(this@FourActivity, "Image save failed", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

                val date = dateFormat.format(Date())
                val time = timeFormat.format(Date())

               // val safePin = this@FourActivity.pin ?: ""

                val safePin = intent.getStringExtra("pin") ?: ""

                if (safePin.isBlank()) {
                    Toast.makeText(this@FourActivity, "PIN missing", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val userInfo = DataModel.UserInfo().apply {
                    setPin(safePin)   // ✅ ALWAYS use safePin
                    setIndate(date)
                    setIntime(time)
                    setExt_date("")
                    setExt_time("")
                    setStatus("U")
                    setPhoto_path(file.absolutePath)
                    setSync_status("Pending")
                }

                val success = withContext(Dispatchers.IO) {
                    try {
                        db.userInfoDAO().insertUserInfo(userInfo)
                        true
                    } catch (e: Exception) {
                        Log.e("DB", "Insert failed: ${e.message}")
                        false
                    }
                }

                if (success) {
                    loadCombinedData()
                    viewModel.submitAttendance(userId, card, pin!!, file)
                }

            } catch (e: Exception) {
                Log.e("IMG", "SAVE ERROR: ${e.message}")
            }
        }
    }

    private fun loadCombinedData() {
        Log.d("dataxx", "loadCombined")

        lifecycleScope.launch {
            val apiUsers = withContext(Dispatchers.IO) {
                db.userDAO().getAllUsersByPin(pin!!)
            }

            val localInfos = withContext(Dispatchers.IO) {
                db.userInfoDAO().getAllUserInfo()
            }

            val merged = apiUsers.map { apiUser ->
                val localMatch = localInfos.find {
                    it.indate == apiUser.indate &&
                            it.intime == apiUser.intime
                }

                if (localMatch != null) {
                    apiUser.setPhoto_path(localMatch.photo_path)
                }

                apiUser
            }

            val localOnly = localInfos.filter { local ->
                merged.none {
                    it.indate == local.indate &&
                            it.intime == local.intime
                }
            }.map {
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

            allAttendanceList = (merged + localOnly).distinctBy {
                it.indate + it.intime + it.pin + it.photo_path
            }

            filterAttendanceByDate(selectedDate)
        }
    }

    // ================== LOAD ==================
    private fun loadLocalData() {
        lifecycleScope.launch {
            val list = withContext(Dispatchers.IO) {
                db.userDAO().getAllUsersByPin(pin!!)
            }
            allAttendanceList = list
            filterAttendanceByDate(selectedDate)
        }
    }


    // ================== FILTER ==================
    private fun filterAttendanceByDate(date: String) {

        binding.main.removeAllViews()
        addTableHeader()

        val monthPrefix = date.substring(0, 7)

        val filtered = allAttendanceList.filter {
            it.indate?.startsWith(monthPrefix) == true
        }

        if (filtered.isEmpty()) {
            showNoData()
            return
        }

        filtered.forEachIndexed { index, user ->
            addAttendanceRow(user, index)
        }
    }


    // ================== EMPTY ==================
    private fun showNoData() {
        val row = TableRow(this)
        val tv = TextView(this).apply {
            text = "No data for this month"
            gravity = Gravity.CENTER
            setPadding(20, 40, 20, 40)
        }
        row.addView(tv)
        binding.main.addView(row)
    }

    // ================== TABLE ==================
//    private fun addTableHeader() {
//
//        val row = TableRow(this)
//        row.setBackgroundColor(0xFF2F80ED.toInt()) // blue header
//
//        val headers = arrayOf("Date", "In Time", "Exit Time", "Status")
//
//        headers.forEach {
//            val tv = TextView(this).apply {
//                text = it
//                setTextColor(0xFFFFFFFF.toInt())
//                setTypeface(null, Typeface.BOLD)
//                setPadding(20, 20, 20, 20)
//                gravity = Gravity.CENTER
//            }
//            row.addView(tv)
//        }
//
//        binding.main.addView(row)
//    }


    private fun addTableHeader() {

        val row = TableRow(this)
        row.setBackgroundColor(0xFF1976D2.toInt())

        val headers = arrayOf("Date", "In Time", "Exit Time", "Status", "Image")

        headers.forEachIndexed { index, title ->

            val weight = if (index == 4) 1f else 1.5f

            val tv = TextView(this).apply {
                text = title
                setTextColor(0xFFFFFFFF.toInt())
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                textSize = 13f
                setPadding(8, 8, 8, 8)

                layoutParams = TableRow.LayoutParams(
                    0,
                    100,
                    weight
                )
            }

            row.addView(tv)
        }

        binding.main.addView(row)
    }

    private fun addAttendanceRow(user: User, index: Int) {

        val row = TableRow(this)

//        val inDate = user.indate
//        val inTime = user.intime
//        val exitTime = user.ext_time
        val inDate = user.indate ?: "-"
        val inTime = user.intime ?: "-"
        val exitTime = user.ext_time ?: "-"
        //



        val safeDate = if (!inDate.isNullOrBlank() && inDate.length >= 10) {
            val parts = inDate.substring(0, 10).split("-")
            if (parts.size == 3) "${parts[2]}-${parts[1]}-${parts[0]}" else "-"
        } else "-"

        val safeInTime = if (!inTime.isNullOrBlank() && inTime.length >= 5)
            inTime.substring(0, 5) else "-"

        val safeExitTime = if (!exitTime.isNullOrBlank() && exitTime.length >= 5)
            exitTime.substring(0, 5) else "-"

        // FINAL STATUS LOGIC

//        val status = if (!user.photo_path.isNullOrEmpty() && exitTime.isNullOrBlank()) {
//            "Pending"
//        } else {
//            formatStatus(user.status)
//        }

        val status = if (!user.photo_path.isNullOrEmpty() &&
            (user.status.isNullOrEmpty() || user.status == "U")
        ) {
            "Pending"
        } else {
            formatStatus(user.status)
        }


        //row.setOnClickListener {  //pass data
//            val intent = Intent(this, PendingActivity::class.java)
//            intent.putExtra("date", inDate)
//            intent.putExtra("in_time", inTime)
//            intent.putExtra("exit_time", exitTime)
//            intent.putExtra("status", status)
//            intent.putExtra("image", user.photo_path)
//            startActivity(intent)
        // }

        val rowColor = if (index % 2 == 0)
            0xFFF5F5F5.toInt()
        else
            0xFFFFFFFF.toInt()

//        fun cell(text: String): TextView {
//            return TextView(this).apply {
//                this.text = text
//                setPadding(14, 14, 14, 14)
//                gravity = Gravity.CENTER
//                layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 2f)
//                setBackgroundColor(rowColor)
//            }
//        }

        fun cell(text: String): TextView {
            return TextView(this).apply {
                this.text = text
                gravity = Gravity.CENTER
                textSize = 13f
                setPadding(8, 8, 8, 8)

                layoutParams = TableRow.LayoutParams(
                    0,
                    100,
                    1.5f
                )

                setBackgroundColor(rowColor)
            }
        }

        row.addView(cell(safeDate))
        row.addView(cell(safeInTime))
        row.addView(cell(safeExitTime))
        row.addView(cell(status))

        // IMAGE COLUMN FIX
        val imageView = ImageView(this).apply {
            layoutParams = TableRow.LayoutParams(0, 100, 1f)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(rowColor)
        }

//        val path = user.photo_path
//
//        if (!path.isNullOrEmpty()) {
//            val file = File(path)
//            if (file.exists()) {
//                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
//                imageView.setImageBitmap(bitmap)
//            } else {
//                imageView.setImageResource(R.drawable.ic_launcher_background)
//            }
//        } else {
//            imageView.setImageResource(R.drawable.ic_launcher_background)
//        }

        val path = user.photo_path
        Log.d("IMG_DEBUG", "USER PATH = ${user.photo_path}")

        if (!path.isNullOrEmpty()) {
            Log.d("IMG_DEBUG", "FILE EXISTS = ${File(path).exists()}")

            val file = File(path)

            Log.d("IMG_DEBUG", "FILE EXISTS = ${file.exists()}")

            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                } else {
                    Log.d("IMG_DEBUG", "BITMAP NULL")
                    imageView.setImageResource(R.drawable.ic_launcher_background)
                }

            } else {
                imageView.setImageResource(R.drawable.ic_launcher_background)
            }

        } else {
            imageView.setImageResource(R.drawable.ic_launcher_background)
        }

        row.addView(imageView)
        binding.main.addView(row)
    }

    // ================== STATUS FORMAT ==================
    fun formatStatus(status: String?): String {
        return when (status) {
            "P" -> "Present"
            "A" -> "Absent"
            "L" -> "Late"
            "H" -> "Half Day"
            "U" -> "Undefined"
            else -> "-"
        }
    }

    // ================== STATUS ==================
//    private fun calculateStatus(inTime: String): String {
//
//        if (inTime.isBlank()) return "Absent"
//
//        return try {
//            val (h, m) = inTime.split(":")
//            val hour = h.toInt()
//            val min = m.toInt()
//
//            when {
//                hour < 9 -> "Present"
//                hour == 9 && min == 0 -> "Present"
//                hour == 9 && min <= 15 -> "Late"
//                hour >= 11 -> "Half Day"
//                else -> "Present"
//            }
//
//        } catch (e: Exception) {
//            "Absent"
//        }
//    }

    // ================== OBSERVER ==================
//    private fun observeViewModel() {
//
//        viewModel.attendanceList.observe(this) { result ->
//
//            result.onSuccess { response ->
//                result.onFailure { error ->
//                    Toast.makeText(this, error.message ?: "API Failed", Toast.LENGTH_SHORT).show()
//                }
//
//                val newList = response.data.map { item ->
//                    User().apply {
//                        setPin(item.pin)
//                        setIndate(item.indate?.substring(0, 10) ?: "")
//                        setIntime(item.intime?.substring(0, 5) ?: "")
//                        setExt_date(item.ext_date?.substring(0, 10) ?: "")
//                        setExt_time(item.ext_time?.substring(0, 5) ?: "")
//                        setStatus(item.status ?: "")
//                    }
//                }

    private fun observeViewModel() {

        viewModel.attendanceList.observe(this) { result ->

            result.onSuccess { response ->

                val apiList = response.data.map { item ->
                    User().apply {
                        setPin(item.pin)
                        setIndate(item.indate?.substring(0, 10) ?: "")
                        setIntime(item.intime?.substring(0, 5) ?: "")
                        setExt_date(item.ext_date?.substring(0, 10) ?: "")
                        setExt_time(item.ext_time?.substring(0, 5) ?: "")
                        setStatus(item.status ?: "")
                    }
                }

                lifecycleScope.launch {

                    // user_info local image data
                    val localList = withContext(Dispatchers.IO) {
                        db.userInfoDAO().getAllUserInfo()
                    }

                    // API data এর সাথে image attach
                    val mergedApiList = apiList.map { apiUser ->

//                        val localMatch = localList.find {
//                            it.indate == apiUser.indate &&
//                                    it.intime == apiUser.intime
//                        }
                        val localMatch = localList.find {
                            it.indate?.substring(0,10) == apiUser.indate?.substring(0,10)
                        }

                        if (localMatch != null) {
                            apiUser.setPhoto_path(localMatch.photo_path)
                        }

                        apiUser
                    }

                    // local only data
//                    val onlyLocal = localList.filter { local ->
//                        mergedApiList.none {
//                            it.indate == local.indate &&
//                                    it.intime == local.intime
//                        }
//                    }
//                    val onlyLocal = localList.filter { local ->
//                        mergedApiList.none {
//                            it.indate == local.indate
//                        }
//
//                    }.map {
//                        User().apply {
//                            setPin(it.pin)
//                            setIndate(it.indate)
//                            setIntime(it.intime)
//                            setExt_date(it.ext_date)
//                            setExt_time(it.ext_time)
//                            setStatus(it.status)
//                            setPhoto_path(it.photo_path)
//                        }
//                    }
//
//                    allAttendanceList = (mergedApiList + onlyLocal).distinctBy {
//                        it.indate + it.intime + it.pin
//                    }

                    val onlyLocal = localList.filter { local ->
                        mergedApiList.none {
                            it.indate == local.indate &&
                                    it.intime == local.intime
                        }
                    }.map {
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

                    allAttendanceList = (mergedApiList + onlyLocal).distinctBy {
                        it.indate + it.intime + it.pin + it.photo_path
                    }

                    filterAttendanceByDate(selectedDate)
                }
            }

            result.onFailure {
                loadCombinedData()
            }
        }
    }

//                allAttendanceList =
//                    (allAttendanceList + newList).distinctBy {
//                        it.indate + it.intime + it.pin
//                    }
//                allAttendanceList = (allAttendanceList + newList).distinctBy {
//                    it.indate?.substring(0,10) + it.intime + it.pin
//                }
//
//                filterAttendanceByDate(selectedDate)
//            }
//        }
//    }

    // ================== DATE PICKER ==================
    private fun setupDatePickers() {
        val months = arrayOf(
            "Jan",
            "Feb",
            "Mar",
            "Apr",
            "May",
            "Jun",
            "Jul",
            "Aug",
            "Sep",
            "Oct",
            "Nov",
            "Dec"
        )

        binding.monthPicker.minValue = 0
        binding.monthPicker.maxValue = 11
        binding.monthPicker.displayedValues = months

        val year = Calendar.getInstance().get(Calendar.YEAR)
        binding.yearPicker.minValue = 2020
        binding.yearPicker.maxValue = year + 1
        binding.yearPicker.value = year
    }
}




