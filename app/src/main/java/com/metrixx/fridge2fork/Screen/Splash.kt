package com.metrixx.fridge2fork.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onNavigateToLogin: () -> Unit) {
    // Animatable for scale and alpha
    val scale = remember { Animatable(0.8f) }
    val alpha = remember { Animatable(0f) }

    // Trigger for color animation
    var targetGlowColor by remember { mutableStateOf(Color(0xFF00BCD4)) }

    // Animate the glow color
    val glowColor by animateColorAsState(
        targetValue = targetGlowColor,
        animationSpec = tween(900),
        label = "Glow Color Animation"
    )

    // Animation sequence
    LaunchedEffect(Unit) {
        // Fade-in + scale-up
        alpha.animateTo(1f, animationSpec = tween(700))
        scale.animateTo(1.14f, animationSpec = tween(700))

        // Purple pulse
        targetGlowColor = Color(0xFFE040FB)
        delay(900)

        // Back to cyan
        targetGlowColor = Color(0xFF00BCD4)
        delay(300)

        // Pause
        delay(600)

        // Fade-out + scale-down
        alpha.animateTo(0f, animationSpec = tween(350))
        scale.animateTo(0.7f, animationSpec = tween(350))

        // Navigate
        onNavigateToLogin()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Black, glowColor.copy(alpha = 0.3f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Multiple layers for intense glow effect
        Box(
            contentAlignment = Alignment.Center
        ) {
            // Outer glow layer 1
            Text(
                text = "F2F",
                fontSize = 90.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = glowColor.copy(alpha = 0.3f),
                modifier = Modifier
                    .scale(scale.value * 1.1f)
                    .alpha(alpha.value * 0.6f)
            )

            // Outer glow layer 2
            Text(
                text = "F2F",
                fontSize = 90.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = glowColor.copy(alpha = 0.5f),
                modifier = Modifier
                    .scale(scale.value * 1.05f)
                    .alpha(alpha.value * 0.8f)
            )

            // Main glowing text with shadow
            Text(
                text = "F2F",
                fontSize = 90.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = Color.White,
                modifier = Modifier
                    .scale(scale.value)
                    .alpha(alpha.value)
                    .drawBehind {
                        drawIntoCanvas { canvas ->
                            val paint = Paint().apply {
                                color = glowColor
                                isAntiAlias = true
                            }

                            // Draw multiple shadow layers for glow effect
                            val frameworkPaint = paint.asFrameworkPaint()
                            frameworkPaint.setShadowLayer(
                                80f,
                                0f,
                                0f,
                                glowColor.copy(alpha = 0.8f).toArgb()
                            )
                        }
                    }
            )

            // Inner bright core
            Text(
                text = "F2F",
                fontSize = 90.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = Color.White,
                modifier = Modifier
                    .scale(scale.value)
                    .alpha(alpha.value)
            )
        }
    }
}