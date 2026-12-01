package com.udistrital.market.viewmodel

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import com.udistrital.market.data.ServiceLocator

enum class AppLanguage(val tag: String) {
    SYSTEM(""),   // Sigue el idioma del celular (requisito del proyecto)
    SPANISH("es"),
    ENGLISH("en")
}

class SettingsViewModel : ViewModel() {
    var language by mutableStateOf(readLanguage())
        private set

    fun onLanguageChange(lang: AppLanguage) {
        language = lang
        val locales = if (lang == AppLanguage.SYSTEM) LocaleListCompat.getEmptyLocaleList()
        else LocaleListCompat.forLanguageTags(lang.tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun logout() = ServiceLocator.auth.logout()

    private fun readLanguage(): AppLanguage {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return AppLanguage.SYSTEM
        return when (locales[0]?.language) {
            "es" -> AppLanguage.SPANISH
            "en" -> AppLanguage.ENGLISH
            else -> AppLanguage.SYSTEM
        }
    }
}