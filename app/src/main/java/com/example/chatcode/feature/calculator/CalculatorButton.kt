package com.example.chatcode.feature.calculator

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        label = "button_scale"
    )

    val isOperator = text in listOf("+", "-", "*", "/", "=", "÷", "×")
    val isSpecial = text in listOf("C", "⌫", "(", ")")

    val backgroundColor = when {
        isOperator -> Color(0xFF4DA3FF)
        isSpecial -> Color(0xFFFF6B6B)
        else -> Color(0xFFEAF3FF)
    }

    val textColor = when {
        isOperator -> Color.White
        isSpecial -> Color.White
        else -> Color.Black
    }

    // NeuButton-inspired design with shadow and scale animation
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale)
            .shadow(
                elevation = if (pressed) 4.dp else 12.dp,  // NeuButton style shadow
                shape = RoundedCornerShape(16.dp),
                clip = false
            )
            .background(backgroundColor, RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                pressed = true
                onClick()
                pressed = false
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = textColor,
            fontSize = if (text.length > 1) 18.sp else 24.sp
        )
    }
}