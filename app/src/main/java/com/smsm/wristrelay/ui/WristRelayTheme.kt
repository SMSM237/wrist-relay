package com.smsm.wristrelay.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.smsm.wristrelay.R
import androidx.compose.ui.unit.sp

val DeepNavy = Color(0xFF17171C)
val NavySurface = Color(0xFFFFFFFF)
val NavyRaised = Color(0xFFE9EDF5)
val Mint = Color(0xFF0062D0)
val MintDark = Color(0xFF00499F)
val Mist = Color(0xFFF2F2F7)
val Muted = Color(0xFF595961)
val Danger = Color(0xFFB3243A)

val WantedSans = FontFamily(
    Font(R.font.wanted_sans_regular, FontWeight.Normal),
    Font(R.font.wanted_sans_medium, FontWeight.Medium),
    Font(R.font.wanted_sans_semibold, FontWeight.SemiBold),
    Font(R.font.wanted_sans_bold, FontWeight.Bold),
)

@Composable
fun WristRelayTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF91C3FF),
            onPrimary = Color(0xFF062D5B),
            primaryContainer = Color(0xFF184579),
            onPrimaryContainer = Color(0xFFDBEAFF),
            background = Color(0xFF111216),
            onBackground = Color(0xFFF6F7FA),
            surface = Color(0xFF202127),
            onSurface = Color(0xFFF6F7FA),
            surfaceVariant = Color(0xFF2F3038),
            onSurfaceVariant = Color(0xFFCDCED8),
            error = Color(0xFFFFB4AB),
        )
    } else {
        lightColorScheme(
            primary = Mint,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFDCEBFF),
            onPrimaryContainer = Color(0xFF003F91),
            background = Mist,
            onBackground = DeepNavy,
            surface = NavySurface,
            onSurface = DeepNavy,
            surfaceVariant = NavyRaised,
            onSurfaceVariant = Muted,
            error = Danger,
        )
    }
    MaterialTheme(
        colorScheme = colors,
        typography = MaterialTheme.typography.copy(
            displaySmall = MaterialTheme.typography.displaySmall.copy(fontFamily = WantedSans, fontWeight = FontWeight.Bold),
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontFamily = WantedSans, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-1.05).sp),
            headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontFamily = WantedSans, fontWeight = FontWeight.Bold),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontFamily = WantedSans, fontWeight = FontWeight.SemiBold),
            titleMedium = MaterialTheme.typography.titleMedium.copy(fontFamily = WantedSans, fontWeight = FontWeight.SemiBold),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontFamily = WantedSans),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontFamily = WantedSans),
            labelLarge = MaterialTheme.typography.labelLarge.copy(fontFamily = WantedSans, fontWeight = FontWeight.SemiBold),
            labelMedium = MaterialTheme.typography.labelMedium.copy(fontFamily = WantedSans, fontWeight = FontWeight.Medium),
        ),
        content = content,
    )
}
