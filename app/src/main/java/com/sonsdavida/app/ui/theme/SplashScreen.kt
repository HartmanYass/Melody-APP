package com.sonsdavida.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinish: () -> Unit) {

    var startAnim by remember { mutableStateOf(false) }

    // animação suave do logo
    val scale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.3f,
        animationSpec = tween(durationMillis = 1000), label = ""
    )

    // depois de 2 segundos → abre a tela principal
    LaunchedEffect(Unit) {
        startAnim = true
        delay(2000)
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF7B1FA2)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.logo), // coloque sua imagem
            contentDescription = "Logo",
            modifier = Modifier.size((200 * scale).dp)
        )
    }
}
