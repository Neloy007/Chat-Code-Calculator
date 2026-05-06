package com.example.chatcode.feature.chat.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chatcode.core.ui.components.InputField
import com.example.chatcode.core.ui.components.MessageBubble

@Composable
fun ChatScreen(chatId: String) {
    var message by remember { mutableStateOf("") }

    val messages = remember { mutableStateListOf(
        "Hello! 👋",
        "Welcome to chat: $chatId",
        "Type 'secret' for a surprise 🎁"
    )}

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF4DA3FF), Color(0xFFEAF3FF))
                )
            )
            .padding(12.dp)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.3f))
                .padding(16.dp)
        ) {
            Text(
                text = "💬 Chat Room: $chatId",
                fontSize = 20.sp,
                color = Color.White
            )
        }

        // Messages list
        LazyColumn(
            modifier = Modifier.weight(1f),
            reverseLayout = false
        ) {
            items(messages) { msg ->
                MessageBubble(
                    message = msg,
                    isMe = false
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        InputField(
            value = message,
            onValueChange = { newMessage ->
                message = newMessage
                if (newMessage.lowercase() == "secret") {
                    messages.add("🎉 Surprise! You found the easter egg! 🎉")
                    message = ""
                }
            },
            placeholder = "Type a message..."
        )
    }
}