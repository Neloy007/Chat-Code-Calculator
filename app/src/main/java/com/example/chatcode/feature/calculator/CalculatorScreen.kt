package com.example.chatcode.feature.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.chatcode.core.navigation.NavRoutes
import com.example.chatcode.core.ui.components.GlassCard
import com.example.chatcode.core.ui.components.NeuButton
import com.example.chatcode.feature.calculator.viewmodel.CalculatorAction
import com.example.chatcode.feature.calculator.viewmodel.CalculatorViewModel

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    navController: NavHostController
) {
    // Access the uiState directly - NO 'by remember' needed
    val state = viewModel.uiState

    // Navigate to chat when unlocked
    LaunchedEffect(state.isUnlocked) {
        if (state.isUnlocked) {
            navController.navigate(NavRoutes.CHAT) {
                popUpTo(NavRoutes.CALCULATOR) { inclusive = false }
            }
            viewModel.resetUnlock()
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
        // Display area
        Box(
            modifier = Modifier
                .weight(0.35f)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = state.expression.ifEmpty { "0" },
                        fontSize = 20.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.result,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }

        // Buttons area using NeuButton
        Column(
            modifier = Modifier
                .weight(0.65f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeuButton(text = "C", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Clear)
                }
                NeuButton(text = "(", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("("))
                }
                NeuButton(text = ")", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number(")"))
                }
                NeuButton(text = "⌫", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Delete)
                }
            }

            // Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeuButton(text = "7", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("7"))
                }
                NeuButton(text = "8", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("8"))
                }
                NeuButton(text = "9", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("9"))
                }
                NeuButton(text = "÷", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Operator("/"))
                }
            }

            // Row 3
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeuButton(text = "4", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("4"))
                }
                NeuButton(text = "5", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("5"))
                }
                NeuButton(text = "6", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("6"))
                }
                NeuButton(text = "×", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Operator("*"))
                }
            }

            // Row 4
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeuButton(text = "1", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("1"))
                }
                NeuButton(text = "2", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("2"))
                }
                NeuButton(text = "3", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("3"))
                }
                NeuButton(text = "-", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Operator("-"))
                }
            }

            // Row 5
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeuButton(text = "0", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Number("0"))
                }
                NeuButton(text = ".", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Decimal)
                }
                NeuButton(text = "=", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Calculate)
                }
                NeuButton(text = "+", modifier = Modifier.weight(1f)) {
                    viewModel.onAction(CalculatorAction.Operator("+"))
                }
            }
        }
    }
}