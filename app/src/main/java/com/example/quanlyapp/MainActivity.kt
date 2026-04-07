package com.example.quanlyapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // Biến này phải là rỗng "" thì nút Thoát mới có tác dụng
                var userRole by remember { mutableStateOf("") }

                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    when (userRole) {
                        "admin" -> AdminScreen(onLogout = { userRole = "" })
                        "user" -> UserScreen(onLogout = { userRole = "" })
                        else -> LoginScreen(onLoginSuccess = { role -> userRole = role })
                    }
                }
            }
        }
    }
}