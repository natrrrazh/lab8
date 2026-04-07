package com.example.quanlyapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

@Composable
fun AdminScreen(onLogout: () -> Unit) {
    val db = FirebaseDatabase.getInstance().getReference("users")
    var users by remember { mutableStateOf<List<UserModel>>(emptyList()) }
    var showD by remember { mutableStateOf(false) }

    // Các biến lưu tạm dữ liệu nhập vào
    var editId by remember { mutableStateOf("") }
    var uName by remember { mutableStateOf("") }
    var uPass by remember { mutableStateOf("") }
    var uRole by remember { mutableStateOf("") }
    var uImg by remember { mutableStateOf("") }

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
            Text("Quản lý Admin", style = MaterialTheme.typography.titleLarge)
            Button(onClick = onLogout) { Text("Thoát") }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = {
            editId = ""; uName = ""; uPass = ""; uRole = ""; uImg = ""; showD = true
        }) { Text("Thêm User") }

        LazyColumn {
            items(users) { u ->
                Card(Modifier.fillMaxWidth().padding(4.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Tên: ${u.Username}")
                        Text("Pass: ${u.password}")
                        Text("Quyền: ${u.role}")
                        Row {
                            TextButton(onClick = {
                                editId = u.id; uName = u.Username; uPass = u.password; uRole = u.role; uImg = u.imageUrl
                                showD = true
                            }) { Text("Sửa") }
                            TextButton(onClick = { db.child(u.id).removeValue() }) { Text("Xóa") }
                        }
                    }
                }
            }
        }
    }

    if (showD) {
        AlertDialog(onDismissRequest = { showD = false },
            title = { Text(if (editId.isEmpty()) "Thêm User" else "Sửa User") },
            text = {
                Column {
                    OutlinedTextField(uName, { uName = it }, label = { Text("Username") })
                    OutlinedTextField(uPass, { uPass = it }, label = { Text("Password") })
                    OutlinedTextField(uRole, { uRole = it }, label = { Text("Role (admin/user)") })
                    OutlinedTextField(uImg, { uImg = it }, label = { Text("Link Ảnh") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val idToSave = if (editId.isEmpty()) db.push().key ?: "" else editId
                    db.child(idToSave).setValue(UserModel(idToSave, uName, uPass, uRole, uImg))
                    showD = false
                }) { Text("Lưu") }
            }
        )
    }
}