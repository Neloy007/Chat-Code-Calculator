package com.example.chatcode.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.chatcode.feature.calculator.CalculatorScreen
import com.example.chatcode.feature.calculator.viewmodel.CalculatorViewModel
import com.example.chatcode.feature.chat.ui.chat.ChatScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = NavRoutes.CALCULATOR
    ) {
        composable(NavRoutes.CALCULATOR) {
            val viewModel: CalculatorViewModel = viewModel()

            CalculatorScreen(
                viewModel = viewModel,
                navController = navController
            )
        }

        composable(NavRoutes.CHAT) {
            ChatScreen()
        }
    }
}