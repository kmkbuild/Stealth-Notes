package com.stealthnotes.ui.screens.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stealthnotes.R
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1500)
        onSplashComplete()
    }

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()

    val gradientBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF332F1A),
                Color(0xFF1A180D)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFFDF5),
                Color(0xFFFFF2B2)
            )
        )
    }

    val textColorPrimary = if (isDark) Color(0xFFF5F5F5) else Color(0xFF222222)
    val textColorSecondary = if (isDark) Color(0xFFCCCCCC) else Color(0xFF555555)
    val lineColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.4f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradientBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val path = Path().apply {
                moveTo(0f, size.height * 0.75f)
                quadraticBezierTo(
                    size.width * 0.4f, size.height * 0.65f,
                    size.width, size.height * 0.85f
                )
                
                moveTo(0f, size.height * 0.85f)
                quadraticBezierTo(
                    size.width * 0.6f, size.height * 0.75f,
                    size.width, size.height * 0.95f
                )
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 4f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_app_logo),
                contentDescription = "App Logo",
                modifier = Modifier.size(130.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Stealth Notes",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = textColorPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Your notes. Your privacy.",
                style = MaterialTheme.typography.bodyLarge,
                color = textColorSecondary
            )
        }
    }
}
