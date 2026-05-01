package com.example.qfs


import DataModel.User
import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.qfs.databinding.ActivityMainBinding
import com.example.qfs.model.UserData
import com.example.qfs.viewModel.AuthViewModel


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: AuthViewModel by viewModels()

    private var counter = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textViewId.text = "Number of attempts remaining : 3"

        observeViewModel()

        binding.loginButtonId.setOnClickListener {

            val pin = binding.usernameId.text.toString().trim()
            val password = binding.passwordId.text.toString().trim()

            if (pin.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter PIN & Password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(pin, password)
        }
    }

    private fun observeViewModel() {

        viewModel.loginResult.observe(this) { result ->

            result.onSuccess { response ->

                // Log full response
                Log.d(TAG, "Full Response: $response")
                Log.d(TAG, "Status: ${response.status}")
                Log.d(TAG, "Message: ${response.message}")
                Log.d(TAG, "User Data: ${response.data}")

                if (response.status == "success") {

                    Toast.makeText(this, response.message, Toast.LENGTH_SHORT).show()

                    val user = response.data

                    //  SAVE USER IN ROOM
                    saveUserToRoom(user)

                    //  GET PIN FROM EDITTEXT (CORRECT WAY)
                    val pin = binding.usernameId.text.toString().trim()

                    Log.d("PIN_DEBUG", "Login PIN: $pin") //  debug

                    val intent = Intent(this, SecondActivity::class.java)
                    intent.putExtra("pin", pin)   //
                    intent.putExtra("name", user?.name)
                    intent.putExtra("id", user?.id)
                    intent.putExtra("department", user?.department)

                    startActivity(intent)
                    finish()

                    //startActivity(Intent(this, SecondActivity::class.java))
                    //finish()

                } else {
                    handleLoginFailed()
                }

            }.onFailure {
                handleLoginFailed()
            }
        }
    }

//    private fun saveUserToRoom(userData: UserData?) {
//
//        if (userData == null) return
//
//        val db = DataModel.UserDatabase.getDBInstance(this)
//        val dao = db.userDAO()
//
//        Thread {
//             //clear table
//            dao.clearUsers()
//            //insert new user
//            val user = User()
//            user.setDbid(userData.id)
//            //user.setCard_number(userData.card_no)
//            user.setPin(userData.pin)
//            user.setCreated_at(userData.created_at)
//            user.setUpdated_at(userData.updated_at)
//
//            dao.insertUser(user)
//            Log.d("ROOM_DB", "User Saved Successfully")
//
//        }.start()
//    }


    private fun saveUserToRoom(userData: UserData?) {

        if (userData == null) return

        val db = DataModel.UserDatabase.getDBInstance(this)
        val dao = db.userDAO()

        Thread {

            // clear old data
            dao.clearUsers()

            val user = User().apply {
                setDbid(userData.id)
                setPin(userData.pin)

                // ✅ FIX: use new fields (no created_at / updated_at)
                setIndate("")      // login time doesn't have attendance yet
                setIntime("")
                setExt_date("")
                setExt_time("")
                setStatus("")
            }

            dao.insertUser(user)

            Log.d("ROOM_DB", "User Saved Successfully")

        }.start()
    }
    private fun handleLoginFailed() {
        counter--

        binding.textViewId.text = "Number of attempts remaining : $counter"

        binding.textViewId.setTextColor(
            ContextCompat.getColor(this, android.R.color.holo_red_dark)
        )

        if (counter == 0) {
            binding.loginButtonId.isEnabled = false
        }
    }
}

/*class MainActivity : AppCompatActivity() {
    *//** view binding code *//*
    private lateinit var binding: ActivityMainBinding
    private var counter = 3

    // 👇 Different users with different PIN
    private val users = mapOf(
        "E-01" to "1234",
        "E-02" to "5678",
        "E-03" to "0000",
        "Admin" to "9999"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        *//** view binding code *//*
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.textViewId.text = "Number of attempts remaining : 3"

        binding.loginButtonId.setOnClickListener {
            val username = binding.usernameId.text.toString().trim() // in xml added input type type email
            val password = binding.passwordId.text.toString().trim()

            //if (username == "E-01" && password == "1234") {

               // startActivity(Intent(this, SecondActivity::class.java))
                //finish()

            // Check if username exists and PIN matches
            if (users[username] == password) {

                // Login success
                startActivity(Intent(this, SecondActivity::class.java))
                finish()


            } else {
                counter--

                binding.textViewId.text = "Number of attempts remaining : $counter"

                binding.textViewId.setTextColor(
                    ContextCompat.getColor(
                        this,
                        android.R.color.holo_red_dark
                    )
                )

                if (counter == 0) {
                    binding.loginButtonId.isEnabled = false
                }
            }
        }
    }
}*/





/*private lateinit var usernameEditText: EditText
private lateinit var passwordEditText: EditText
private lateinit var loginButton: Button
private lateinit var textView: TextView
private var counter = 3*/


/* override fun onCreate(savedInstanceState: Bundle?) {
     super.onCreate(savedInstanceState)
     //Fixme: Not needed
     //enableEdgeToEdge()

     setContentView(R.layout.activity_main)

     usernameEditText = findViewById<EditText>(R.id.usernameId)
     passwordEditText = findViewById<EditText>(R.id.passwordId)
     loginButton = findViewById<Button>(R.id.loginButtonId)
     textView =findViewById<TextView>(R.id.textViewId)
     textView.setText("Number of attems remaining : 3")

     loginButton.setOnClickListener {
         val username = usernameEditText.text.toString().trim()
         val password = passwordEditText.text.toString().trim()

         if (username == "admin" && password == "1234") {
             startActivity(Intent(this, SecondActivity::class.java))
         } else {
             counter--
             // Set text with remaining attempts
             textView.text = "Number of attempts remaining: $counter"

             // Change color to RED if counter < 3
             if (counter < 3) {
                 textView.setTextColor(resources.getColor(android.R.color.holo_red_dark))
             }

             // Disable button if counter reaches 0
             if (counter == 0) {
                 loginButton.isEnabled = false
             }
         }
     }*/


//Fixme: Not needed
/*ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
    insets
}*/
//  }
//}