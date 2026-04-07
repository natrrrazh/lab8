package com.example.quanlyapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun UserScreen(onLogout: () -> Unit) {
    val db = FirebaseDatabase.getInstance().getReference("users")
    // Đã ép kiểu rõ ràng <List<UserModel>> để máy không thể nhầm sang Long nữa
    var users by remember { mutableStateOf<List<UserModel>>(emptyList()) }

    LaunchedEffect(Unit) {
        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(s: DataSnapshot) {
                val list = mutableListOf<UserModel>()
                for (child in s.children) {
                    child.getValue(UserModel::class.java)?.let { list.add(it) }
                }
                users = list
            }
            override fun onCancelled(e: DatabaseError) {}
        })
    }

    Column(Modifier.padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Trang Người Dùng", style = MaterialTheme.typography.titleLarge)
            Button(onClick = onLogout) { Text("Thoát") }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn {
            items(users) { u ->
                Card(Modifier.fillMaxWidth().padding(4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Tên: ${u.Username} - Quyền: ${u.role}")
                    }
                }
            }
        }
    }
}