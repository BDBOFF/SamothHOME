package com.samoth.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.samoth.home.Sky
import com.samoth.home.Weather
import com.samoth.home.WeatherNow
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

// Durées d'un aller-retour (s), sans multiple commun : le trajet ne repasse pas toujours au même endroit
private const val PERIOD_X = 173f
private const val PERIOD_Y = 113f

/** Heure, date et météo qui se promènent lentement (évite aussi le marquage de la dalle OLED). */
@Composable
fun DreamScreen() {
    val now = rememberNow()
    var weather by remember { mutableStateOf<WeatherNow?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            val w = Weather.fetch()
            if (w != null) weather = w
            delay(if (w != null) 20 * 60_000L else 60_000L)
        }
    }

    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { seconds = ((it - start) / 1e9).toFloat() }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        Column(
            Modifier.graphicsLayer {
                translationX = (w - size.width) / 2 * 0.85f * sin(2 * PI.toFloat() * seconds / PERIOD_X)
                translationY = (h - size.height) / 2 * 0.8f * sin(2 * PI.toFloat() * seconds / PERIOD_Y)
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                formatTime(now),
                color = Color(0xFFE4E4EA),
                fontFamily = Inter, fontWeight = FontWeight.Light,
                fontSize = 108.sp, lineHeight = 108.sp, letterSpacing = (-0.04).em,
            )
            Text(
                formatDate(now),
                color = Samoth.Muted, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 22.sp,
            )
            weather?.let { m ->
                Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    WeatherIcon(m.sky, m.isDay, Modifier.size(26.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${m.temp}°",
                        color = Color(0xFFE4E4EA), fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 22.sp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${if (!m.isDay && m.sky == Sky.Clear) "Ciel dégagé" else m.label}  ·  ${m.min}° / ${m.max}°",
                        color = Samoth.Dim, fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 18.sp,
                    )
                }
            }
        }
    }
}
