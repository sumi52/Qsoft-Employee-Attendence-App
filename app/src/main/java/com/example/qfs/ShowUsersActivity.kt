package com.example.qfs

import DataModel.User
import DataModel.UserDAO
import DataModel.UserDatabase
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ShowUsersActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var userRecycler: UserRecycler
    private lateinit var userDAO: UserDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_show_users)

        recyclerView = findViewById(R.id.main)

        // Initialize database
        userDAO = UserDatabase.getDBInstance(this).userDAO()

        // Get all users from Room
        val allUsers: List<User> = userDAO.getAllUsers()

        // Setup RecyclerView
        userRecycler = UserRecycler(allUsers)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = userRecycler

        // Log correct fields from DB
        allUsers.forEach { user ->
            Log.d(
                "DB_CONTENT",
                "InDate: ${user.indate}, " +
                        "InTime: ${user.intime}, " +
                        "ExitDate: ${user.ext_date}, " +
                        "ExitTime: ${user.ext_time}, " +
                        "Status: ${user.status}"
            )
        }

        // Edge to edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}