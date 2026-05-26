package com.example.util

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.LayoutDirection

enum class Language {
    EN, AR
}

object LanguageManager {
    private const val PREFS_NAME = "mohcode_prefs"
    private const val KEY_LANG = "selected_lang"

    var currentLanguage = mutableStateOf(Language.EN)
        private set

    val layoutDirection: LayoutDirection
        get() = if (currentLanguage.value == Language.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    val isAr: Boolean
        get() = currentLanguage.value == Language.AR

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANG, Language.EN.name) ?: Language.EN.name
        currentLanguage.value = try {
            Language.valueOf(saved)
        } catch (e: Exception) {
            Language.EN
        }
    }

    fun toggleLanguage(context: Context) {
        val target = if (currentLanguage.value == Language.EN) Language.AR else Language.EN
        setLanguage(context, target)
    }

    fun setLanguage(context: Context, lang: Language) {
        currentLanguage.value = lang
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANG, lang.name).apply()
    }

    // Clean translations utility
    fun select(en: String?, ar: String?): String {
        val englishString = en ?: ""
        val arabicString = ar ?: ""
        return if (isAr) {
            if (arabicString.isNotEmpty()) arabicString else englishString
        } else {
            if (englishString.isNotEmpty()) englishString else arabicString
        }
    }
}
