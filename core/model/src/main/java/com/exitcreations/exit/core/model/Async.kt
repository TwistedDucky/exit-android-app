package com.exitcreations.exit.core.model

sealed interface Async<out T> {
    data object Uninitialized : Async<Nothing>
    data object Loading : Async<Nothing>
    data class Success<out T>(val data: T) : Async<T>
    data class Error(val errorMessage: UiText, val cause: AppError? = null) : Async<Nothing>

    val isSuccess: Boolean get() = this is Success
    val isLoading: Boolean get() = this is Loading
    fun invoke(): T? = (this as? Success)?.data
}
