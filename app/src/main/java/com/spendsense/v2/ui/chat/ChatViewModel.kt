package com.spendsense.v2.ui.chat

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spendsense.v2.network.ChatSendRequest
import com.spendsense.v2.network.RetrofitBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()
    val isTyping = mutableStateOf(false)

    fun sendMessage(userText: String, context: Context) {

        if (userText.isBlank()) return

        messages.add(ChatMessage(userText, true))

        viewModelScope.launch(Dispatchers.IO) {

            try {
                isTyping.value = true

                val lower = userText.lowercase()

                val needsFinancialData =
                    lower.contains("balance") ||
                            lower.contains("expense") ||
                            lower.contains("income") ||
                            lower.contains("budget") ||
                            lower.contains("spend") ||
                            lower.contains("summary") ||
                            lower.contains("report")

                val financialContext =
                    if (needsFinancialData)
                        FinancialContextBuilder.build(context)
                    else
                        ""

                val history = messages.joinToString("\n") {
                    val role = if (it.isUser) "User" else "Assistant"
                    "$role: ${it.text}"
                }

                val prompt = if (needsFinancialData) {
                    """
You are an intelligent financial assistant inside the SpendSense app.

You have access to real financial data below.

$financialContext

User Conversation:
$history

Answer clearly using real financial numbers when relevant.
Be concise and professional.
""".trimIndent()
                } else {
                    """
You are a friendly assistant inside the SpendSense app.
Respond naturally and conversationally.

User Conversation:
$history
""".trimIndent()
                }

                val response = RetrofitBackend.api.sendMessage(
                    ChatSendRequest(prompt)
                )

                launch(Dispatchers.Main) {
                    messages.add(ChatMessage(response.reply, false))
                }

            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    messages.add(
                        ChatMessage("⚠️ Error: ${e.message}", false)
                    )
                }
            } finally {
                isTyping.value = false
            }
        }
    }


    fun sendFileMessage(uri: Uri, context: Context, isImage: Boolean) {

        val name = getFileName(uri, context) ?: "attachment"

        messages.add(
            ChatMessage(
                text = if (isImage) "📷 Sent image: $name"
                else "📎 Sent file: $name",
                isUser = true,
                fileUri = uri,
                fileName = name,
                isImage = isImage
            )
        )

        sendMessage("User uploaded a file named $name", context)
    }

    private fun getFileName(uri: Uri, context: Context): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && it.moveToFirst()) {
                return it.getString(index)
            }
        }
        return null
    }
}
