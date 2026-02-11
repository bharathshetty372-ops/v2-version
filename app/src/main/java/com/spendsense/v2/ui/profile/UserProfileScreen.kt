package com.spendsense.v2.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@Composable
fun UserProfileScreen(navController: NavHostController) {

    val bgBlue = Color(0xFF5F7077)
    val cardBlack = Color(0xFF1E1E1E)
    val whitePrimary = Color.White
    val whiteHint = Color(0xFFBDBDBD)

    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = FirebaseFirestore.getInstance()

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }

    // 🔥 Clean Firestore Load
    LaunchedEffect(uid) {
        val snapshot = db.collection("users").document(uid).get().await()
        fullName = snapshot.getString("fullName") ?: ""
        email = snapshot.getString("email") ?: ""
        phone = snapshot.getString("phone") ?: ""
        address = snapshot.getString("address") ?: ""
        occupation = snapshot.getString("occupation") ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBlue)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            "My Profile",
            style = MaterialTheme.typography.headlineLarge,
            color = whitePrimary
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = cardBlack),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // 🔹 Permanent Info (Styled Clean)
                InfoText("Full Name", fullName)
                InfoText("Email", email)
                InfoText("Phone", phone)

                Divider(color = Color.Gray)

                // 🔹 Editable Section
                EditableField("Address", address) { address = it }
                EditableField("Occupation", occupation) { occupation = it }

                Button(
                    onClick = {
                        db.collection("users")
                            .document(uid)
                            .update(
                                mapOf(
                                    "address" to address,
                                    "occupation" to occupation
                                )
                            )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1F1F27)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Changes", color = whitePrimary)
                }
            }
        }
    }
}

@Composable
fun InfoText(label: String, value: String) {
    Column {
        Text(label, color = Color(0xFFBDBDBD))
        Text(value, color = Color.White)
    }
}

@Composable
fun EditableField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color.White,
            unfocusedBorderColor = Color.Gray,
            cursorColor = Color.White,
            focusedLabelColor = Color.White,
            unfocusedLabelColor = Color.Gray
        )
    )
}
