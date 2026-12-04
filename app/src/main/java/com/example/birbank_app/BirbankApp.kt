package com.example.birbank_app

import android.app.Application
import com.example.birbank_app.domain.usecase.SettingsUseCase
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class BirbankApp : Application() {

    @Inject lateinit var settings: SettingsUseCase

    override fun onCreate() {
        super.onCreate()
        settings.applyStoredLanguage()
    }
}