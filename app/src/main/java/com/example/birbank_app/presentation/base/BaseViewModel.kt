package com.example.birbank_app.presentation.base

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.birbank_app.R
import com.example.birbank_app.core.UiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

abstract class BaseViewModel<State>(initialState: State) : ViewModel() {
    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<State> = _uiState.asStateFlow()
    protected val currentState: State get() = _uiState.value
    protected fun updateState(reducer: (State) -> State) {
        _uiState.update(reducer)
    }
    protected fun launchSafe(
        onError: (Throwable) -> Unit,
        block: suspend CoroutineScope.() -> Unit
    ): Job = viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(tag, "Xəta: ${e.message}", e)
            onError(e)
        }
    }
    protected fun <T> Flow<T>.collectSafely(
        onError: (Throwable) -> Unit,
        action: suspend (T) -> Unit
    ): Job = launchSafe(onError) { collect { action(it) } }

    /** Axını state-in bir sahəsinə yazır: Loading -> Success(data) ... xəta olarsa Error. */
    protected fun <T> Flow<T>.collectUiState(
        @StringRes errorMessage: Int = R.string.generic_error,
        reduce: State.(UiState<T>) -> State
    ): Job {
        updateState { it.reduce(UiState.Loading) }
        return collectSafely(
            onError = { updateState { s -> s.reduce(UiState.Error(errorMessage)) } }
        ) { data ->
            updateState { s -> s.reduce(UiState.Success(data)) }
        }
    }
    protected fun <T> execute(
        @StringRes errorMessage: Int = R.string.generic_error,
        reduce: State.(UiState<T>) -> State,
        block: suspend () -> T
    ): Job {
        updateState { it.reduce(UiState.Loading) }
        return launchSafe(
            onError = { updateState { s -> s.reduce(UiState.Error(errorMessage)) } }
        ) {
            val data = block()
            updateState { s -> s.reduce(UiState.Success(data)) }
        }
    }
    private val tag: String get() = this::class.java.simpleName
}