package com.niagarax.app

import android.app.Application
import android.content.Context
import com.niagarax.app.util.LocaleHelper
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NiagaraXApp : Application() {

    override fun attachBaseContext(base: Context) {
        val language = LocaleHelper.getPersistedLanguage(base)
        val context = LocaleHelper.setLocale(base, language)
        super.attachBaseContext(context)
    }

    fun updateLocale(context: Context, languageCode: String): Context {
        LocaleHelper.persistLanguage(context, languageCode)
        return LocaleHelper.setLocale(context, languageCode)
    }
}
