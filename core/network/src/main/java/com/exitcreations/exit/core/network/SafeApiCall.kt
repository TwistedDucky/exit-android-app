package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeApiCall(json: Json, apiCall: suspend () -> T): T {
    return try {
        apiCall()
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val errorBody = e.response()?.errorBody()?.string()
        if (errorBody != null) {
            try {
                val envelope = json.decodeFromString<ErrorEnvelope>(errorBody)
                val code = ApiErrorCode.fromString(envelope.error.code)
                throw AppError.Api(
                    code = code,
                    message = envelope.error.message,
                    httpCode = e.code(),
                    rawCode = envelope.error.code,
                    details = envelope.error.details
                )
            } catch (je: SerializationException) {
                throw AppError.Api(
                    code = ApiErrorCode.UNKNOWN,
                    message = "Failed to parse error response: $errorBody",
                    httpCode = e.code()
                )
            }
        } else {
            throw AppError.Api(
                code = ApiErrorCode.UNKNOWN,
                message = e.message(),
                httpCode = e.code()
            )
        }
    } catch (e: IOException) {
        throw AppError.Network(cause = e)
    } catch (e: SerializationException) {
        throw AppError.Unknown(cause = e, message = "Failed to serialize/deserialize API response")
    }
}
