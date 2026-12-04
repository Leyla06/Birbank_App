package com.example.birbank_app.core

import androidx.annotation.StringRes

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(@StringRes val message: Int) : UiState<Nothing>
}

val UiState<*>.isLoading: Boolean get() = this is UiState.Loading
val <T> UiState<T>.dataOrNull: T? get() = (this as? UiState.Success)?.data