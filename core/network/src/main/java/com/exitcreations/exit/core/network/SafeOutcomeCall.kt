package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import kotlinx.serialization.json.Json

suspend fun <T> safeOutcomeCall(json: Json, apiCall: suspend () -> T): Outcome<T> {
    return try {
        Outcome.Success(safeApiCall(json, apiCall))
    } catch (e: AppError) {
        Outcome.Error(e)
    }
}
