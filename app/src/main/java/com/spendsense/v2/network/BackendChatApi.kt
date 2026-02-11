package com.spendsense.v2.network

import retrofit2.http.Body
import retrofit2.http.POST

data class ChatSendRequest(
    val message: String
)

data class ChatSendResponse(
    val reply: String
)

interface BackendChatApi {

    @POST("chat")
    suspend fun sendMessage(
        @Body request: ChatSendRequest
    ): ChatSendResponse
}
