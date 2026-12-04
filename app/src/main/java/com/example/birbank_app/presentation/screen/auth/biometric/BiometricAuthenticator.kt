package com.example.birbank_app.presentation.screen.auth.biometric

import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricAuthenticator(private val context: Context) {
    fun authenticate(showSuccessToast: Boolean = true, onSuccess: () -> Unit) {
        val activity = context.findFragmentActivity()
        if (activity == null) {
            toast("Xəta baş verdi")
            return
        }
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    if (showSuccessToast) toast("Barmaq izi təsdiqləndi!")
                    onSuccess()
                }
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    val cancelledByUser = errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                            errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                            errorCode == BiometricPrompt.ERROR_CANCELED
                    if (!cancelledByUser) toast("Xəta: $errString")
                }
                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    toast("Barmaq izi tanınmadı, yenidən sınayın")
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Birbank")
            .setSubtitle("Barmaq izi ilə daxil olun")
            .setNegativeButtonText("Ləğv et")
            .build()
        prompt.authenticate(promptInfo)
    }
    private fun toast(message: String) =
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
private fun Context.findFragmentActivity(): FragmentActivity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is FragmentActivity) return current
        current = current.baseContext
    }
    return null
}