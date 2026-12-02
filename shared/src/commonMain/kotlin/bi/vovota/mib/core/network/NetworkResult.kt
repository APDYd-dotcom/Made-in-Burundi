package bi.vovota.mib.core.network

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.ServerResponseException

sealed class NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>()
    data class Error(val message: String, val statusCode: Int? = null) : NetworkResult<Nothing>()
    data object Loading : NetworkResult<Nothing>()
}

suspend inline fun <T> safeApiCall(crossinline apiCall: suspend () -> T): NetworkResult<T> {
    return try {
        NetworkResult.Success(apiCall())
    } catch (e: ClientRequestException) {
        val statusCode = e.response.status.value
        val message = if (statusCode == 401) {
            "Unauthorized access. Please login again."
        } else {
            e.message.ifEmpty { "Client error ($statusCode)" }
        }
        NetworkResult.Error(message = message, statusCode = statusCode)
    } catch (e: ServerResponseException) {
        val statusCode = e.response.status.value
        NetworkResult.Error(message = "Server error ($statusCode). Please try again later.", statusCode = statusCode)
    } catch (e: ResponseException) {
        val statusCode = e.response.status.value
        val message = (e.message ?: "").ifEmpty { "HTTP Error ($statusCode)" }
        NetworkResult.Error(message = message, statusCode = statusCode)
    } catch (e: Exception) {
        val isNetworkIssue = e::class.simpleName?.contains("IO", ignoreCase = true) == true ||
                e::class.simpleName?.contains("Connect", ignoreCase = true) == true ||
                e::class.simpleName?.contains("Socket", ignoreCase = true) == true ||
                e::class.simpleName?.contains("UnknownHost", ignoreCase = true) == true
        val msg = if (isNetworkIssue) {
            "Network failure. Please check your internet connection."
        } else {
            e.message ?: "An unexpected error occurred. Please try again."
        }
        NetworkResult.Error(message = msg, statusCode = null)
    }
}
