package com.ktt.tracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val Navy = Color(0xFF0B1F3A)
val Teal = Color(0xFF14B8A6)
val DeepTeal = Color(0xFF0F766E)
val Amber = Color(0xFFFFB020)
val Mist = Color(0xFFF2F6FA)
val Ink = Color(0xFF16233B)
val Slate = Color(0xFF64748B)
val HeaderBrush = Brush.linearGradient(listOf(Navy, Color(0xFF0F4C5C), DeepTeal))

private val scheme = lightColorScheme(
    primary = DeepTeal, onPrimary = Color.White,
    secondary = Amber, onSecondary = Navy,
    background = Mist, onBackground = Ink,
    surface = Color.White, onSurface = Ink,
    primaryContainer = Color(0xFFCCF5EF), onPrimaryContainer = Navy,
    surfaceVariant = Color(0xFFE6EDF4),
)

@Composable
fun KttTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)

fun fmtDateTime(t: Long): String = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(t))
fun fmtTime(t: Long): String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(t))
fun initials(name: String) = name.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }

@Composable
fun Avatar(name: String, size: Dp = 44.dp) {
    Box(
        Modifier.size(size).clip(CircleShape).background(Brush.linearGradient(listOf(Amber, Color(0xFFFF7A59)))),
        contentAlignment = Alignment.Center,
    ) { Text(initials(name), color = Navy, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.38f).sp) }
}
