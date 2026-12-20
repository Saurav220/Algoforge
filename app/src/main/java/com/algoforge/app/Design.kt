package com.algoforge.app

import android.os.Build
import androidx.annotation.FontRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalTextApi::class)
private fun variableFamily(@FontRes res: Int): FontFamily =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        FontFamily(
            Font(res, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
            Font(res, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
            Font(res, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
            Font(res, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
            Font(res, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800)))
        )
    } else {
        FontFamily(
            Font(res, FontWeight.Normal),
            Font(res, FontWeight.Medium),
            Font(res, FontWeight.SemiBold),
            Font(res, FontWeight.Bold)
        )
    }

val display = variableFamily(R.font.plusjakartasans)
val mono = variableFamily(R.font.jetbrainsmono)

val ink = Color(0xFF0B0F17)

val dark = darkColorScheme(
    primary = Color(0xFFFF994F),
    onPrimary = Color(0xFF1A0D02),
    primaryContainer = Color(0xFF342012),
    onPrimaryContainer = Color(0xFFFFC199),
    secondary = Color(0xFF50DFED),
    onSecondary = Color(0xFF042228),
    secondaryContainer = Color(0xFF133138),
    onSecondaryContainer = Color(0xFF7AF0FA),
    tertiary = Color(0xFF55DDA8),
    onTertiary = Color(0xFF042417),
    tertiaryContainer = Color(0xFF122E24),
    onTertiaryContainer = Color(0xFF8EF0C8),
    background = ink,
    onBackground = Color(0xFFF1F5FA),
    surface = Color(0xFF141B26),
    onSurface = Color(0xFFF1F5FA),
    surfaceVariant = Color(0xFF1F2A3A),
    onSurfaceVariant = Color(0xFF9FB0C4),
    surfaceContainerLowest = Color(0xFF080D14),
    surfaceContainerLow = Color(0xFF101620),
    surfaceContainer = Color(0xFF141B26),
    surfaceContainerHigh = Color(0xFF1A2332),
    surfaceContainerHighest = Color(0xFF232F40),
    outline = Color(0xFF364559),
    outlineVariant = Color(0xFF232F40),
    error = Color(0xFFFF6E7A),
    onError = Color(0xFF2A050A),
    errorContainer = Color(0xFF36161C),
    onErrorContainer = Color(0xFFFFB4BA)
)

val oled = dark.copy(
    background = Color.Black,
    surface = Color(0xFF0C1118),
    surfaceVariant = Color(0xFF161F2C),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF070A0F),
    surfaceContainer = Color(0xFF0C1118),
    surfaceContainerHigh = Color(0xFF131B26),
    surfaceContainerHighest = Color(0xFF1D2736),
    outline = Color(0xFF2C3A4D),
    outlineVariant = Color(0xFF1D2736)
)

val light = lightColorScheme(
    primary = Color(0xFFC24E06),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5D3),
    onPrimaryContainer = Color(0xFF6B2A00),
    secondary = Color(0xFF006B7A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7F2F6),
    onSecondaryContainer = Color(0xFF004B56),
    tertiary = Color(0xFF0A6F4E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD4F3E7),
    onTertiaryContainer = Color(0xFF054731),
    background = Color(0xFFF5F4EF),
    onBackground = Color(0xFF121821),
    surface = Color.White,
    onSurface = Color(0xFF121821),
    surfaceVariant = Color(0xFFEAECEF),
    onSurfaceVariant = Color(0xFF4A586B),
    surfaceContainerLowest = Color(0xFFEEF2F7),
    surfaceContainerLow = Color(0xFFFAF9F6),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF1F4F8),
    surfaceContainerHighest = Color(0xFFE5EAF0),
    outline = Color(0xFF8C99AA),
    outlineVariant = Color(0xFFD2DAE4),
    error = Color(0xFFC62839),
    onError = Color.White,
    errorContainer = Color(0xFFFFE0E3),
    onErrorContainer = Color(0xFF7A111D)
)

val forgeTypography = Typography(
    displayLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp, letterSpacing = (-0.15).sp),
    titleLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = display, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = mono, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.6.sp),
    labelSmall = TextStyle(fontFamily = mono, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 0.5.sp)
)

val colors @Composable get() = MaterialTheme.colorScheme
val rounded = RoundedCornerShape(16.dp)

@Composable fun Heading(s: String, size: Int = 26) {
    Text(
        s,
        color = colors.onSurface,
        fontFamily = display,
        fontSize = size.sp,
        lineHeight = (size + 6).sp,
        letterSpacing = if (size >= 22) (-0.4).sp else (-0.15).sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable fun Body(s: String, color: Color = colors.onSurfaceVariant) {
    Text(s, color = color, fontSize = 15.sp, lineHeight = 22.sp, fontFamily = display, fontWeight = FontWeight.Normal)
}

@Composable fun Label(s: String, color: Color = colors.secondary) {
    Text(s, fontFamily = mono, fontWeight = FontWeight.SemiBold, color = color, fontSize = 11.sp, letterSpacing = 0.8.sp)
}

@Composable fun StatusPill(text: String, color: Color = colors.secondary, mod: Modifier = Modifier) {
    Surface(
        modifier = mod,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            fontFamily = mono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.4.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable fun Action(s: String, action: () -> Unit) {
    Button(
        onClick = action,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.surfaceContainerHighest,
            disabledContentColor = colors.onSurfaceVariant.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Text(s, fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable fun SecondaryAction(s: String, accent: Color = colors.outline, action: () -> Unit) {
    Surface(
        onClick = action,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, accent)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(s, fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = colors.onSurface)
        }
    }
}

@Composable fun ChoiceButton(
    text: String,
    badge: String? = null,
    mod: Modifier = Modifier,
    centered: Boolean = badge == null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = mod.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start
        ) {
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.outline, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(badge, fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.onSurfaceVariant)
                }
                Spacer(Modifier.width(12.dp))
            }
            Text(
                text,
                fontFamily = mono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.onSurface
            )
        }
    }
}

@Composable fun ForgeProgressBar(
    progress: Float,
    mod: Modifier = Modifier,
    color: Color = colors.primary,
    height: Dp = 7.dp
) {
    val clamped by animateFloatAsState(progress.coerceIn(0f, 1f), tween(260), label = "progress")
    Box(
        mod.fillMaxWidth().height(height).clip(CircleShape).background(colors.surfaceVariant)
    ) {
        if (clamped > 0f) {
            Box(
                Modifier.fillMaxHeight().fillMaxWidth(clamped).clip(CircleShape).background(color)
            )
        }
    }
}

@Composable fun MetricRow(label: String, value: String, valueColor: Color = colors.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = display, fontSize = 14.sp, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(value, fontFamily = mono, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = valueColor)
    }
}

@Composable fun ForgeChip(selected: Boolean, onClick: () -> Unit, label: String, mod: Modifier = Modifier) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = mod,
        label = {
            Text(
                label,
                fontFamily = display,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp
            )
        },
        shape = RoundedCornerShape(10.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = colors.surface,
            labelColor = colors.onSurfaceVariant,
            selectedContainerColor = colors.secondaryContainer,
            selectedLabelColor = colors.onSecondaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colors.outlineVariant,
            selectedBorderColor = colors.secondary.copy(alpha = 0.65f),
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp
        )
    )
}

@Composable fun Panel(
    mod: Modifier = Modifier,
    accent: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = accent?.copy(alpha = 0.38f) ?: colors.outlineVariant
    Column(
        mod.fillMaxWidth()
            .clip(rounded)
            .background(colors.surface)
            .border(1.dp, borderColor, rounded)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable fun Bot(size: Int = 62) {
    Image(painterResource(R.drawable.byte_bot), null, Modifier.size(size.dp))
}

@Composable fun Code(s: String, header: String? = null, scrollLines: Boolean = false) {
    val isDark = colors.background.luminance() < 0.5f
    val bg = if (isDark) Color(0xFF080D14) else Color(0xFFEEF2F7)
    val border = if (isDark) Color(0xFF1D2B3E) else Color(0xFFD0DAE5)
    val fg = if (isDark) Color(0xFF9AEFF8) else Color(0xFF0B4B5A)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (header != null) {
            Text(
                header,
                fontFamily = mono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = colors.onSurfaceVariant.copy(alpha = 0.75f)
            )
        }
        Text(
            s, color = fg, fontFamily = mono, fontSize = 14.sp, lineHeight = 21.sp,
            modifier = if (scrollLines) Modifier.horizontalScroll(rememberScrollState()) else Modifier
        )
    }
}

@Composable fun Cells(
    values: List<Int>,
    selected: Int = -1,
    left: Int = -1,
    right: Int = -1,
    choose: ((Int) -> Unit)? = null
) {
    val isDark = colors.background.luminance() < 0.5f
    val wellBg = if (isDark) Color(0xFF0B1018) else Color(0xFFF0F3F7)
    val wellBorder = if (isDark) Color(0xFF1D293B) else Color(0xFFD8E0EA)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(wellBg)
            .border(1.dp, wellBorder, RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        values.forEachIndexed { i, v ->
            val accent = when (i) {
                left -> colors.primary
                right -> colors.tertiary
                else -> colors.secondary
            }
            val active = i == selected || i == left || i == right
            val bg by animateColorAsState(if (active) accent else colors.surfaceContainerHigh, label = "cellBg")
            val tileBorder = if (active) accent else colors.outlineVariant
            Column(
                Modifier.weight(1f).then(if (choose == null) Modifier else Modifier.clickable { choose(v) }),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (left >= 0) Label(when (i) { left -> "L"; right -> "R"; else -> " " }, accent)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .border(1.dp, tileBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "$v",
                        fontFamily = mono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (active) (if (bg.luminance() > 0.3f) ink else Color.White)
                        else if (left >= 0 && i !in left..right) colors.onSurfaceVariant.copy(alpha = 0.5f)
                        else colors.onSurface
                    )
                }
                Label("$i", if (active) accent else colors.onSurfaceVariant.copy(alpha = 0.8f))
            }
        }
    }
}
