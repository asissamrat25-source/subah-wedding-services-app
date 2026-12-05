package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import java.text.NumberFormat
import java.util.Locale

enum class AppLanguage {
    HINDI,
    ENGLISH
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.HINDI }

@Composable
fun ProvideAppLanguage(language: AppLanguage, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppLanguage provides language, content = content)
}

@Composable
fun bi(hi: String, en: String): String {
    return if (LocalAppLanguage.current == AppLanguage.HINDI) hi else en
}

fun biStatic(language: AppLanguage, hi: String, en: String): String {
    return if (language == AppLanguage.HINDI) hi else en
}

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}
