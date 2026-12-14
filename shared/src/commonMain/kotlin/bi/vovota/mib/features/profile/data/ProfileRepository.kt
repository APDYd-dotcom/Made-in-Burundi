package bi.vovota.mib.features.profile.data

import bi.vovota.mib.core.network.NetworkResult
import bi.vovota.mib.core.network.apiCall
import bi.vovota.mib.core.network.getJson
import bi.vovota.mib.core.network.sendJson
import bi.vovota.mib.core.network.toItem
import bi.vovota.mib.core.storage.StorageManager
import io.ktor.client.HttpClient
import io.ktor.http.HttpMethod

class ProfileRepository(
    private val client: HttpClient,
    private val storage: StorageManager
) {

    suspend fun getProfile(): NetworkResult<Profile> = apiCall("/api/profile/") {
        client.getJson("/api/profile/").toItem<Profile>().also(::rememberUser)
    }

    suspend fun updateProfile(request: ProfileUpdateRequest): NetworkResult<Profile> = apiCall("/api/profile/") {
        client.sendJson(HttpMethod.Patch, "/api/profile/", request).toItem<Profile>().also(::rememberUser)
    }

    /** Keeps the name shown in the app in step with the server. */
    private fun rememberUser(profile: Profile) {
        val email = profile.user.email.ifBlank { storage.getUserEmail().orEmpty() }
        storage.saveUser(profile.fullName.ifBlank { storage.getUserName().orEmpty() }, email)
    }
}
