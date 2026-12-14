package bi.vovota.mib.features.profile.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileUser(
    val id: Int = 0,
    val email: String = "",
    @SerialName("first_name") val firstName: String = "",
    @SerialName("last_name") val lastName: String = "",
    @SerialName("phone_number") val phoneNumber: String = "",
    @SerialName("profile_picture") val profilePicture: String? = null
)

/** GET/PATCH /api/profile/ answer. */
@Serializable
data class Profile(
    val id: Int = 0,
    val user: ProfileUser = ProfileUser(),
    @SerialName("client_type") val clientType: String = CLIENT_INDIVIDUAL,
    @SerialName("business_name") val businessName: String = "",
    @SerialName("business_registration") val businessRegistration: String = "",
    @SerialName("tax_number") val taxNumber: String = ""
) {
    val fullName: String get() = listOf(user.firstName, user.lastName).filter { it.isNotBlank() }.joinToString(" ")
    val isBusiness: Boolean get() = clientType == CLIENT_BUSINESS
}

/** Body for PATCH /api/profile/ (flat, unlike the answer). */
@Serializable
data class ProfileUpdateRequest(
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String,
    @SerialName("phone_number") val phoneNumber: String,
    @SerialName("client_type") val clientType: String,
    @SerialName("business_name") val businessName: String = "",
    @SerialName("business_registration") val businessRegistration: String = "",
    @SerialName("tax_number") val taxNumber: String = ""
)

const val CLIENT_INDIVIDUAL = "INDIVIDUAL"
const val CLIENT_BUSINESS = "BUSINESS"
