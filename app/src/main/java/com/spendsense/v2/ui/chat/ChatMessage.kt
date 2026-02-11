package com.spendsense.v2.ui.chat

import android.net.Uri

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val fileUri: Uri? = null,
    val fileName: String? = null,
    val isImage: Boolean = false
)
