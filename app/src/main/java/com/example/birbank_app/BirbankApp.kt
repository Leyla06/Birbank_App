package com.example.birbank_app

import android.app.Application
import android.content.pm.ApplicationInfo
import com.example.birbank_app.data.remote.BenefitsSeeder
import com.example.birbank_app.domain.repository.SettingsRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class BirbankApp : Application() {

    @Inject lateinit var settingsRepository: SettingsRepository

    override fun onCreate() {
        super.onCreate()
        settingsRepository.applyStoredLanguage()
    }
}