package com.example.chatcode.feature.chat.ui.chatlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await

data class ChatPreview(
    val chatId: String = "",
    val name: String = "",
    val lastMessage: String = "",
    val participants: List<String> = emptyList(),
    val timestamp: Long = 0L
)

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = ""
)

@Composable
fun ChatListScreen(
    onChatClick: (String) -> Unit
) {
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid
    val userEmail = currentUser?.email

    var chatList by remember { mutableStateOf<List<ChatPreview>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchDialog by remember { mutableStateOf(false) }
    var availableUsers by remember { mutableStateOf<List<User>>(emptyList()) }

    // Load chats from Firestore
    LaunchedEffect(userId) {
        if (userId == null) {
            isLoading = false
            return@LaunchedEffect
        }

        try {
            // Listen to chats where current user is a participant
            FirebaseFirestore.getInstance()
                .collection("chats")
                .whereArrayContains("participants", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener

                    if (snapshot != null) {
                        val chats = snapshot.documents.mapNotNull { doc ->
                            val chat = doc.toObject<ChatPreview>()
                            chat?.copy(chatId = doc.id)
                        }.sortedByDescending { it.timestamp }

                        chatList = chats
                        isLoading = false
                    }
                }
        } catch (e: Exception) {
            e.printStackTrace()
            isLoading = false
        }
    }

    // Load all users for starting new chats
    LaunchedEffect(Unit) {
        try {
            val usersSnapshot = FirebaseFirestore.getInstance()
                .collection("users")
                .get()
                .await()

            availableUsers = usersSnapshot.documents.mapNotNull { doc ->
                doc.toObject<User>()
            }.filter { it.uid != userId }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4DA3FF),
                        Color(0xFF6BB8FF),
                        Color.White
                    )
                )
            )
            .padding(16.dp)
    ) {
        // Header
        Surface(
            color = Color.White.copy(alpha = 0.7f),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Chats",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4DA3FF),
                            fontSize = MaterialTheme.typography.headlineMedium.fontSize
                        )
                        Text(
                            text = userEmail ?: "No email",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }

                    Row {
                        IconButton(onClick = { showSearchDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "New Chat",
                                tint = Color(0xFF4DA3FF)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Chat List
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF4DA3FF))
                        }
                    }
                    chatList.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "No Chats",
                                    modifier = Modifier.size(64.dp),
                                    tint = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No chats yet",
                                    color = Color.Gray
                                )
                                Text(
                                    text = "Tap the search icon to start a new chat",
                                    color = Color.Gray.copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(chatList) { chat ->
                                ChatItem(
                                    name = chat.name,
                                    lastMessage = chat.lastMessage,
                                    onClick = { onChatClick(chat.chatId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // New Chat Dialog
    if (showSearchDialog) {
        NewChatDialog(
            availableUsers = availableUsers,
            currentUserId = userId ?: "",
            onDismiss = { showSearchDialog = false },
            onChatCreated = { chatId ->
                showSearchDialog = false
                onChatClick(chatId)
            }
        )
    }
}

@Composable
fun NewChatDialog(
    availableUsers: List<User>,
    currentUserId: String,
    onDismiss: () -> Unit,
    onChatCreated: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val filteredUsers = availableUsers.filter { user ->
        user.email.contains(searchText, ignoreCase = true) ||
                user.displayName.contains(searchText, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start New Chat") },
        text = {
            Column {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Search by email or name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (filteredUsers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No users found", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredUsers) { user ->
                            UserItem(
                                user = user,
                                onClick = {
                                    isLoading = true
                                    createChat(currentUserId, user.uid) { chatId ->
                                        isLoading = false
                                        onChatCreated(chatId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun UserItem(
    user: User,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.8f))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = Color(0xFF4DA3FF)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = user.displayName.ifEmpty { user.email.split("@")[0] },
                fontWeight = FontWeight.Bold
            )
            Text(
                text = user.email,
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

fun createChat(
    currentUserId: String,
    otherUserId: String,
    onResult: (String) -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    val chatId = db.collection("chats").document().id

    val chat = hashMapOf(
        "chatId" to chatId,
        "participants" to listOf(currentUserId, otherUserId),
        "timestamp" to System.currentTimeMillis(),
        "lastMessage" to "No messages yet"
    )

    db.collection("chats")
        .document(chatId)
        .set(chat)
        .addOnSuccessListener {
            onResult(chatId)
        }
        .addOnFailureListener { e ->
            e.printStackTrace()
            onResult("")
        }
}