package com.example.smartgrocerylist

import android.content.Context
import java.util.Locale

object LocaleManager
{

    private const val PREFS_NAME = "settings"
    private const val KEY_LANG = "lang"

    fun setNewLocale(context: Context, lang: String)
    {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANG, lang).apply()
    }

    fun getLanguage(context: Context): String
    {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANG, "en") ?: "en"
    }

    fun updateContext(context: Context): Context
    {
        val lang = getLanguage(context)
        val locale = Locale(lang)
        Locale.setDefault(locale)

        val config = context.resources.configuration
        config.setLocale(locale)

        return context.createConfigurationContext(config)
    }
}
