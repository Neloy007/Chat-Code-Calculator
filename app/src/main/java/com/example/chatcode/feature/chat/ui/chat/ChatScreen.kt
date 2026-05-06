package com.example.chatcode.feature.chat.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chatcode.core.ui.components.InputField
import com.example.chatcode.core.ui.components.MessageBubble

@Composable
fun ChatScreen() {

    var message by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            "Hello 👋",
            "This is a hidden chat app",
            "Unlocked successfully 🔐"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {

        // 💬 Messages list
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

        // ⌨ Input field
        InputField(
            value = message,
            onValueChange = { message = it },
            placeholder = "Type a message..."
        )
    }
}