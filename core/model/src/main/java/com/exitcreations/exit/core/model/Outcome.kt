package com.exitcreations.exit.core.model

sealed interface Outcome<out T> {
    data class Success<out T>(val data: T) : Outcome<T>
    data class Error(val error: AppError) : Outcome<Nothing>

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data
    fun errorOrNull(): AppError? = (this as? Error)?.error
}

inline fun <T, R> Outcome<T>.map(transform: (T) -> R): Outcome<R> {
    return when (this) {
        is Outcome.Success -> Outcome.Success(transform(data))
        is Outcome.Error -> Outcome.Error(error)
    }
}
