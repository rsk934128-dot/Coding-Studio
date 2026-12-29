package com.example.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.AppLanguage

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.BN }

fun pickText(language: AppLanguage, bn: String, en: String): String =
    if (language == AppLanguage.BN) bn else en

@Composable
fun tr(bn: String, en: String): String =
    if (LocalAppLanguage.current == AppLanguage.BN) bn else en
