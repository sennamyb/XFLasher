package com.xflasher.app

import android.content.Context
import android.content.SharedPreferences

object Lang {
    private const val PREFS = "xflasher_prefs"
    private const val KEY = "app_language"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun getLanguage(): String {
        return prefs?.getString(KEY, "en") ?: "en"
    }

    fun setLanguage(lang: String) {
        prefs?.edit()?.putString(KEY, lang)?.apply()
    }

    fun isIndo(): Boolean = getLanguage() == "id"

    fun t(en: String, id: String): String = if (isIndo()) id else en
}