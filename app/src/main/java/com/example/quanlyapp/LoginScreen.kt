package com.example.quanlyapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.FirebaseDatabase

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("ĐĂNG NHẬP", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") })
        if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        Button(onClick = {
            FirebaseDatabase.getInstance().getReference("users").get().addOnSuccessListener { snapshot ->
                var found = false
                for (child in snapshot.children) {
                    val u = child.getValue(UserModel::class.java)
                    if (u?.Username == username && u?.password == password) {
                        found = true
                        onLoginSuccess(u.role) // Trả về quyền (role)
                        break
                    }
                }
                if (!found) error = "Sai tài khoản hoặc mật khẩu!"
            }
        }) { Text("Đăng Nhập") }
    }
}