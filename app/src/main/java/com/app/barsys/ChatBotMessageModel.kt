package com.app.barsys

import android.net.Uri

data class ChatBotMessageModel(
    val content: String,
    val isUser: Boolean,
    val type: MessageType = MessageType.TEXT,
    val imageUrl: Uri? = null // now optional
)

enum class MessageType {
    TEXT, MULTIVIEW_CHAT,
}