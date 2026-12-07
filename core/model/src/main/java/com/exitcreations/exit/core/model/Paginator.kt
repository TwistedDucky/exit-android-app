package com.exitcreations.exit.core.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class Paginator<T>(
    private val initialPage: Int = 1,
    private val keySelector: ((T) -> Any)? = null,
    private val onRequest: suspend (nextPage: Int) -> Outcome<PageEnvelope<T>>
) {
    data class State<T>(
        val items: List<T> = emptyList(),
        val currentPage: Int = 1,
        val totalPages: Int = 1,
        val totalItems: Int = 0,
        val isLoadingInitial: Boolean = false,
        val isLoadingMore: Boolean = false,
        val error: AppError? = null,
        val endOfPaginationReached: Boolean = false
    )

    private val _state = MutableStateFlow(State<T>(currentPage = initialPage))
    val state: StateFlow<State<T>> = _state.asStateFlow()

    private fun deduplicate(items: List<T>): List<T> {
        return if (keySelector != null) items.distinctBy(keySelector) else items.distinct()
    }

    suspend fun loadInitial() {
        if (_state.value.isLoadingInitial) return
        _state.value = _state.value.copy(
            isLoadingInitial = true,
            error = null
        )
        when (val result = onRequest(initialPage)) {
            is Outcome.Success -> {
                val envelope = result.data
                _state.value = State(
                    items = deduplicate(envelope.items),
                    currentPage = envelope.page,
                    totalPages = envelope.totalPages,
                    totalItems = envelope.total,
                    isLoadingInitial = false,
                    isLoadingMore = false,
                    error = null,
                    endOfPaginationReached = envelope.page >= envelope.totalPages
                )
            }
            is Outcome.Error -> {
                _state.value = _state.value.copy(
                    isLoadingInitial = false,
                    error = result.error
                )
            }
        }
    }

    suspend fun loadNextPage() {
        val current = _state.value
        if (current.isLoadingInitial || current.isLoadingMore || current.endOfPaginationReached) return
        val nextPage = current.currentPage + 1
        _state.value = current.copy(isLoadingMore = true, error = null)
        when (val result = onRequest(nextPage)) {
            is Outcome.Success -> {
                val envelope = result.data
                val updatedItems = deduplicate(current.items + envelope.items)
                _state.value = current.copy(
                    items = updatedItems,
                    currentPage = envelope.page,
                    totalPages = envelope.totalPages,
                    totalItems = envelope.total,
                    isLoadingMore = false,
                    endOfPaginationReached = envelope.page >= envelope.totalPages
                )
            }
            is Outcome.Error -> {
                _state.value = current.copy(
                    isLoadingMore = false,
                    error = result.error
                )
            }
        }
    }

    fun reset() {
        _state.value = State(currentPage = initialPage)
    }
}
