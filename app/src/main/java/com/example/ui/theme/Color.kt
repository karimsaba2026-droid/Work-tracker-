package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light ("Warm Daylight Focus") tokens
val DaylightBackground = Color(0xFFF6F4EE)
val DaylightSurface = Color(0xFFFFFFFF)
val DaylightSurfaceVariant = Color(0xFFECE8DF)
val DaylightOutline = Color(0xFFDAD4C8)
val DaylightInk = Color(0xFF171A21)
val DaylightMutedInk = Color(0xFF5A6170)
val DaylightCobalt = Color(0xFF1E4ED8)
val DaylightCobaltContainer = Color(0xFFE3EAFF)
val DaylightOnCobaltContainer = Color(0xFF0E2A7A)

// Dark ("Midnight Focus") tokens
val MidnightBackground = Color(0xFF101217)
val MidnightSurface = Color(0xFF181B22)
val MidnightSurfaceVariant = Color(0xFF232732)
val MidnightOutline = Color(0xFF343A4A)
val MidnightInk = Color(0xFFF3F1EB)
val MidnightMutedInk = Color(0xFFA0A8B8)
val MidnightCobalt = Color(0xFF7BA2FF)
val MidnightCobaltContainer = Color(0xFF1D2E5C)
val MidnightOnCobaltContainer = Color(0xFFDCE5FF)

@Immutable
data class TaskSemanticColors(
  val pendingAccent: Color,
  val pendingContainer: Color,
  val onPendingContainer: Color,
  val doneAccent: Color,
  val doneContainer: Color,
  val onDoneContainer: Color,
  val alarmAccent: Color,
  val alarmContainer: Color,
  val onAlarmContainer: Color,
  val cardBorder: Color,
  val subtleGridTint: Color,
)

val LightTaskSemanticColors =
  TaskSemanticColors(
    pendingAccent = Color(0xFFD96B27),
    pendingContainer = Color(0xFFFFEFE3),
    onPendingContainer = Color(0xFF7D3408),
    doneAccent = Color(0xFF15803D),
    doneContainer = Color(0xFFE4F7EB),
    onDoneContainer = Color(0xFF0D4D25),
    alarmAccent = Color(0xFFDC2626),
    alarmContainer = Color(0xFFFEE2E2),
    onAlarmContainer = Color(0xFF7F1D1D),
    cardBorder = Color(0xFFE3DDD0),
    subtleGridTint = Color(0x141E4ED8),
  )

val DarkTaskSemanticColors =
  TaskSemanticColors(
    pendingAccent = Color(0xFFFFA559),
    pendingContainer = Color(0xFF3D2514),
    onPendingContainer = Color(0xFFFFD8BA),
    doneAccent = Color(0xFF4ADE80),
    doneContainer = Color(0xFF143521),
    onDoneContainer = Color(0xFFBDF7D1),
    alarmAccent = Color(0xFFF87171),
    alarmContainer = Color(0xFF451A1A),
    onAlarmContainer = Color(0xFFFECACA),
    cardBorder = Color(0xFF2D3240),
    subtleGridTint = Color(0x1F7BA2FF),
  )

val LocalTaskColors = staticCompositionLocalOf { LightTaskSemanticColors }
