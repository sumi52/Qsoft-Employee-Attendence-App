package com.example.qfs


import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide


class SecondActivity : AppCompatActivity() {


    private lateinit var imageButton: ImageButton
    //    private lateinit var profileCard: CardView
//    private lateinit var attendanceCard: CardView
    private lateinit var profileCard: LinearLayout
    private lateinit var attendanceCard: LinearLayout
    private lateinit var reportCard: LinearLayout
    private lateinit var pendingCard: LinearLayout

    private var name: String? = null
    private var id: Int = 0
    private var department: String? = null
    private lateinit var nameTV: TextView
    private lateinit var idTV: TextView
    private lateinit var departmentTV: TextView
    private lateinit var profileImage: ImageView

    private var imageUri: Uri? = null
    private var pin: String? = null
    private var gatedate: String? = null


    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_second)

        gatedate = "2026-03-14" // or get from intent
        nameTV = findViewById(R.id.nameTV)
        idTV = findViewById(R.id.idTV)
        departmentTV = findViewById(R.id.departmentTV)

        // Receive Data From Login
        name = intent.getStringExtra("name")
        id = intent.getIntExtra("id", 0)
        department = intent.getStringExtra("department")

        // Receive PIN from Login
        pin = intent.getStringExtra("pin")

        // Set data to TextViews
        nameTV.text = name ?: "No Name"
        idTV.text = "Id: $id"
        departmentTV.text = "Department: $department"



        profileImage = findViewById(R.id.profileImage)

        Glide.with(this)
            .load(R.drawable.person)
            .circleCrop()
            .into(profileImage)

        //imageButton = findViewById<ImageButton>(R.id.rightImageButton)


        //imageButton.setOnClickListener {
        //  startActivity(Intent(this, FourActivity::class.java))
        //  }


        //  Left Button (My Profile)
        profileCard = findViewById<LinearLayout>(R.id.profileCard)

        profileCard.setOnClickListener {

            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("name", name)
            intent.putExtra("id", id)
            intent.putExtra("department", department)
            startActivity(intent)
        }

        // Attendance Button( Attendance)
        attendanceCard = findViewById<LinearLayout>(R.id.attendanceCard)
        // attendanceCard.setOnClickListener {
        // val intent = Intent(this, FourActivity::class.java)

        // Pass actual user info
        //intent.putExtra("id", id)
        // intent.putExtra("card_number", 4)  // Replace with actual card if you have
        //intent.putExtra("pin", "15")     // Replace with actual pin if you have

        // startActivity(intent)
        // }

//        attendanceCard.setOnClickListener {
//            val intent = Intent(this, FourActivity::class.java)
//
//            intent.putExtra("id", id)
//            intent.putExtra("card_number", 4)
//            intent.putExtra("pin", pin)   //  MUST //  dynamic PIN
//
//            startActivity(intent)
//        }

        attendanceCard.setOnClickListener {
            val intent = Intent(this, FourActivity::class.java)

            intent.putExtra("id", id)
           // intent.putExtra("gatedate", gatedate ?: "")
            //intent.putExtra("pin", pin ?: "")
            intent.putExtra("pin", pin)
            Log.d("pin_check", "onCreate: "+ pin )

            startActivity(intent)
        }


        reportCard = findViewById<LinearLayout>(R.id.reportCard)

        reportCard.setOnClickListener {

            val intent = Intent(this, ReportActivity::class.java)
            intent.putExtra("name", name)
            intent.putExtra("id", id)
            intent.putExtra("department", department)
            startActivity(intent)
        }

        pendingCard = findViewById<LinearLayout>(R.id.pendingCard)


        pendingCard.setOnClickListener {

            val intent = Intent(this, PendingActivity::class.java)
            intent.putExtra("name", name)
            intent.putExtra("id", id)
           // intent.putExtra("pin", pin ?: "")
            intent.putExtra("pin", pin)
            intent.putExtra("department", department)
            startActivity(intent)
        }



        //attendanceCard.setOnClickListener {

        /// val intent = Intent(this, FourActivity::class.java)

        //intent.putExtra("id", id)
        // intent.putExtra("card_number", "card_number")
        //intent.putExtra("pin", "pin")
        //intent.putExtra("deviceid", "deviceid")
        // intent.putExtra("created_at", "created_at")
        //  intent.putExtra("updated_at", "updated_at")
        // intent.putExtra("photo_path", "photo_path_here")

        //  startActivity(intent)
        //  }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
