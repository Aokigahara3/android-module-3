package com.example.todolist.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.example.todolist.R

private val family = FontFamily(
    Font(R.font.montserrat_400),
    Font(R.font.montserrat_600, FontWeight.SemiBold)
)
private fun style(size: Int, bold: Boolean = false) = TextStyle(
    fontFamily = family, fontSize = size.sp, lineHeight = (size + 6).sp,
    fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
)
val AppType = Typography(
    headlineMedium = style(27, true), titleMedium = style(16, true),
    bodyMedium = style(14), bodyLarge = style(16), labelLarge = style(14, true)
)
