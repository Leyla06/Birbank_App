package com.example.birbank_app

import android.app.Application
import android.content.pm.ApplicationInfo
import com.example.birbank_app.data.remote.BenefitsSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class BirbankApp : Application() {
    @Inject
    lateinit var benefitsSeeder: BenefitsSeeder
    override fun onCreate() {
        super.onCreate()
        val isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (isDebug) {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                runCatching { benefitsSeeder.seedIfEmpty() }
            }
        }
    }
}