package com.example.qfs

import android.app.DatePickerDialog
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class ProfileActivity : AppCompatActivity() {

    private lateinit var profileImage: ImageView
    private lateinit var rightTextView: TextView
  //  private lateinit var monthButton: Button
    private lateinit var nameTV: TextView
    private lateinit var idTV: TextView
    private lateinit var departmentTV: TextView

    private var imageUri: Uri? = null



    // Modern gallery picker
    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                imageUri = uri
                profileImage.setImageURI(uri)
                //saveImageToInternalStorage(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        nameTV = findViewById(R.id.nameTV)
        idTV = findViewById(R.id.idTV)
        departmentTV = findViewById(R.id.departmentTV)

       // Receive data from intent
        val name = intent.getStringExtra("name")
        val id = intent.getIntExtra("id", 0)
        val department = intent.getStringExtra("department")

       // Set data to TextViews
        nameTV.text = name ?: "No Name"
        idTV.text = "Id: $id"
        departmentTV.text = "Department: $department"

        profileImage = findViewById(R.id.profileImage)
        //rightTextView = findViewById(R.id.rightTextView)
      //  monthButton = findViewById(R.id.btnDatePicker)

        // Set button background with border programmatically
        //val drawable = GradientDrawable()
       // drawable.shape = GradientDrawable.RECTANGLE
        //drawable.setColor(0xFF11426A.toInt())          // Dark blue background
        //drawable.setStroke(4, 0xFF64B5F6.toInt())      // Light blue border
       // drawable.cornerRadius = 20f                     // Rounded corners
       // monthButton.background = drawable

        // Button click opens month picker
      //  monthButton.setOnClickListener {
          //  showMonthYearPicker()
      //  }

        // Profile image click for gallery
        //profileImage.setOnClickListener {
         //   pickImage.launch("image/*")
     //  }
    //}

   // private fun saveImageToInternalStorage(uri: Uri) {
       // val inputStream = contentResolver.openInputStream(uri)
       // val file = File(filesDir, "profile_image.jpg")
      //  val outputStream = FileOutputStream(file)
       // inputStream?.copyTo(outputStream)
       // inputStream?.close()
     //   outputStream.close()
   // }

    // ---------------- MONTH PICKER ----------------
    //private fun showMonthYearPicker() {
      //  val calendar = Calendar.getInstance()
       // val year = calendar.get(Calendar.YEAR)
       // val month = calendar.get(Calendar.MONTH)

        // Create DatePickerDialog
       // val datePicker = DatePickerDialog(
           // this,
          //  { _, selectedYear, selectedMonth, _ ->
           //     // Month is 0-based, convert to name
            //    val monthNames = arrayOf(
             //       "January", "February", "March", "April", "May", "June",
              //      "July", "August", "September", "October", "November", "December"
               // )
              //  val monthName = monthNames[selectedMonth]

                // Show "Month Year" on button
             //   monthButton.text = "$monthName $selectedYear"
           // },
         //   year,
           // month,
          //  calendar.get(Calendar.DAY_OF_MONTH) // day is ignored
      //  )

        // Optional: hide the day spinner (for newer Android versions)
      ///  try {
           // val daySpinnerId = resources.getIdentifier("day", "id", "android")
         //   val daySpinner = datePicker.datePicker.findViewById<View>(daySpinnerId)
         //   daySpinner?.visibility = View.GONE
     //   } catch (_: Exception) {
       // }

     //   datePicker.show()
    }
}




