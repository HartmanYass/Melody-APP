package com.sonsdavida.app

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonsdavida.app.ui.theme.SonsTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SonsTheme {

                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen {
                        showSplash = false
                    }
                } else {
                    PurpleWhiteNoise()
                }
            }
        }
    }
}

@Composable
fun PurpleWhiteNoise() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF9C4FCC)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "SONO DO BEBÊ",
            fontSize = 28.sp,
            color = Color(0xFFF3E5F5),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Sons para ajudar o bebê a dormir:",
            fontSize = 22.sp,
            color = Color.White,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        SoundCard("Som de Ventilador", R.drawable.vent, R.raw.fan)
        Spacer(modifier = Modifier.height(16.dp))

        SoundCard("Som de Oceano", R.drawable.onda, R.raw.ocean)
        Spacer(modifier = Modifier.height(16.dp))

        SoundCard("Som de Chuva", R.drawable.chuvaa, R.raw.rain)
    }
}

var somAtivoId by mutableStateOf<Int?>(null)
var mediaPlayerAtivo: MediaPlayer? = null

@Composable
fun SoundCard(label: String, iconResId: Int, soundResId: Int) {

    val context = LocalContext.current
    val mediaPlayer = remember { MediaPlayer.create(context, soundResId) }

    val estaTocando = somAtivoId == soundResId

    var tempoRestante by remember { mutableStateOf(0L) }
    var timerAtivo by remember { mutableStateOf(false) }
    var popupAberto by remember { mutableStateOf(false) }

    LaunchedEffect(timerAtivo, estaTocando) {
        if (timerAtivo && estaTocando) {
            while (tempoRestante > 0) {
                delay(1000)
                tempoRestante -= 1000
            }

            mediaPlayer.pause()
            somAtivoId = null
            mediaPlayerAtivo = null
            timerAtivo = false
        }
    }

    val backgroundColor by animateColorAsState(
        if (estaTocando) Color(0xFF9C27B0) else Color(0xFFE1BEE7),
        label = ""
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        Card(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .height(100.dp)
                .fillMaxWidth()
                .clickable {

                    if (estaTocando) {
                        mediaPlayer.pause()
                        somAtivoId = null
                        mediaPlayerAtivo = null
                        timerAtivo = false
                        tempoRestante = 0
                    } else {

                        mediaPlayerAtivo?.pause()

                        somAtivoId = soundResId
                        mediaPlayerAtivo = mediaPlayer
                        mediaPlayer.start()

                        popupAberto = true
                    }
                },
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            elevation = CardDefaults.cardElevation(8.dp),
            shape = RoundedCornerShape(24.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(20.dp)
            ) {

                Image(
                    painter = painterResource(iconResId),
                    contentDescription = label,
                    modifier = Modifier.size(56.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(label, fontSize = 20.sp, color = Color(0xFF4A0072))
            }
        }

        DropdownMenu(
            expanded = popupAberto,
            onDismissRequest = { popupAberto = false }
        ) {
            listOf(
                5 to "5 minutos",
                10 to "10 minutos",
                20 to "20 minutos",
                30 to "30 minutos",
                60 to "60 minutos"
            ).forEach { (min, texto) ->
                DropdownMenuItem(
                    text = { Text(texto) },
                    onClick = {
                        tempoRestante = min * 60_000L
                        timerAtivo = true
                        popupAberto = false
                    }
                )
            }
        }

        if (timerAtivo && tempoRestante > 0) {
            val minutos = tempoRestante / 60000
            val segundos = (tempoRestante % 60000) / 1000

            Text(
                text = String.format("%02d:%02d", minutos, segundos),
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.release()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewWhiteNoiseApp() {
    PurpleWhiteNoise()
}
