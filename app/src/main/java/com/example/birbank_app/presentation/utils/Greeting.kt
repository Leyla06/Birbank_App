package com.example.birbank_app.presentation.utils

import androidx.annotation.StringRes
import com.example.birbank_app.R
import java.util.Calendar

enum class Greeting(@StringRes val textRes: Int) {
    MORNING(R.string.greeting_morning),
    AFTERNOON(R.string.greeting_afternoon),
    EVENING(R.string.greeting_evening),
    NIGHT(R.string.greeting_night)
}
fun currentGreeting(
    hour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
): Greeting = when (hour) {
    in 5..11 -> Greeting.MORNING
    in 12..17 -> Greeting.AFTERNOON
    in 18..22 -> Greeting.EVENING
    else -> Greeting.NIGHT
}