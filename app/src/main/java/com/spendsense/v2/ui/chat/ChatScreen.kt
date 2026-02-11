package com.spendsense.v2.ui.chat



import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel = viewModel()) {

    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    val isTyping by viewModel.isTyping

    var showSheet by remember { mutableStateOf(false) }

    // ---------------- Voice Input ----------------
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val text = result.data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.firstOrNull()

            if (!text.isNullOrBlank()) input = text
        }
    }

    // ---------------- File Picker ----------------
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.sendFileMessage(it, context, false) } }

    // ---------------- Image Picker ----------------
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.sendFileMessage(it, context, true) } }

    // ---------------- Main Screen ----------------
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {

            // Chat list
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.messages) { msg ->
                    ChatBubble(msg)
                }
            }

            if (isTyping) TypingDotsRow()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // -------- "+" button (bottom sheet) --------
                IconButton(onClick = { showSheet = true }) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = Color(0xFF9CA3AF)
                    )
                }

                // -------- TextField --------
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    placeholder = { Text("Ask something… ✨", color = Color.Gray) },
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1E1E1E),
                        unfocusedContainerColor = Color(0xFF1E1E1E),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                // -------- Voice Button --------
                IconButton(
                    onClick = {
                        try {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                            speechLauncher.launch(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Voice not supported", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = Color(0xFF9CA3AF))
                }

                // -------- Send Button --------
                IconButton(
                    onClick = {
                        val msg = input.trim()
                        if (msg.isNotEmpty()) {
                            viewModel.sendMessage(msg, context)

                            input = ""
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color(0xFFEF5350),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Default.Send, contentDescription = null)
                }
            }
        }

        if (showSheet) {
            AttachmentBottomSheet(
                onPickImage = {
                    imagePickerLauncher.launch("image/*"); showSheet = false
                },
                onPickFile = {
                    filePickerLauncher.launch("*/*"); showSheet = false
                },
                onDismiss = { showSheet = false }
            )
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.isUser

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {

        Column(horizontalAlignment = if (isUser) Alignment.End else Alignment.Start) {

            if (message.fileUri != null && message.fileName != null) {
                if (message.isImage) {
                    AsyncImage(
                        model = message.fileUri,
                        contentDescription = message.fileName,
                        modifier = Modifier
                            .size(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(4.dp))
                } else {
                    Surface(
                        color = Color(0xFF111111),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "📎 ${message.fileName}",
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }

            // Message bubble
            Box(
                modifier = Modifier
                    .background(
                        if (isUser) Color(0xFF004DFF) else Color(0xFF2A2A2A),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(14.dp)
                    .widthIn(max = 280.dp)
            ) {
                Text(message.text, color = Color.White, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun TypingDotsRow() {

    val transition = rememberInfiniteTransition()
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            tween(450, easing = LinearEasing),
            RepeatMode.Reverse
        )
    )

    Row(
        modifier = Modifier
            .padding(12.dp),
        horizontalArrangement = Arrangement.Start
    ) {

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF2A2A2A)
        ) {

            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = offset.dp)
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentBottomSheet(
    onPickImage: () -> Unit,
    onPickFile: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF111111)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            Row(
                Modifier.clickable { onPickImage() }.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(12.dp))
                Text("Pick Image", color = Color.White, fontSize = 18.sp)
            }

            Row(
                Modifier.clickable { onPickFile() }.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.AttachFile, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(12.dp))
                Text("Pick File", color = Color.White, fontSize = 18.sp)
            }
        }
    }
}
