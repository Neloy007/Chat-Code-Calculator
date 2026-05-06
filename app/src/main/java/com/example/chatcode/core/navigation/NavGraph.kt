package com.example.chatcode.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.chatcode.feature.auth.ui.AuthScreen
import com.example.chatcode.feature.auth.viewmodel.AuthViewModel
import com.example.chatcode.feature.calculator.CalculatorScreen
import com.example.chatcode.feature.calculator.viewmodel.CalculatorViewModel
import com.example.chatcode.feature.chat.ui.chat.ChatScreen
import com.example.chatcode.feature.chat.ui.chatlist.ChatListScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = NavRoutes.CALCULATOR
    ) {
        composable(NavRoutes.CALCULATOR) {
            val calculatorViewModel: CalculatorViewModel = viewModel()
            CalculatorScreen(
                viewModel = calculatorViewModel,
                navController = navController
            )
        }

        composable(NavRoutes.AUTH) {
            val authViewModel: AuthViewModel = viewModel()
            AuthScreen(
                viewModel = authViewModel,
                onAuthSuccess = {
                    navController.navigate(NavRoutes.CHAT_LIST) {
                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.CHAT_LIST) {
            ChatListScreen(
                onChatClick = { chatId ->
                    navController.navigate("${NavRoutes.CHAT}/$chatId")
                }
            )
        }

        composable("${NavRoutes.CHAT}/{chatId}") { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            ChatScreen(chatId = chatId)
        }
    }
}