package bi.vovota.mib.features.manufacturers.data

import bi.vovota.mib.core.config.toImageUrl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Manufacturer(
    val id: Int,
    val name: String = "",
    val slug: String = "",
    val description: String? = null,
    val logo: String? = null,
    val location: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val sector: String? = null,
    val certifications: String? = null,
    @SerialName("is_verified") val isVerified: Boolean = false,
    @SerialName("is_active") val isActive: Boolean = true
)

val Manufacturer.logoUrl: String? get() = logo.toImageUrl()
