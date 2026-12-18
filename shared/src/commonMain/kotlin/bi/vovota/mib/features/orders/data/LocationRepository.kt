package bi.vovota.mib.features.orders.data

import bi.vovota.mib.core.network.AppJson
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import mib.shared.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/*
 * Burundi's administrative divisions since 2025: 5 provinces, 42 communes, 451 zones,
 * 3,044 collines/quartiers. Bundled in composeResources/files/burundi_locations.json.
 *
 * Data: Blixy4/burundi-map (https://github.com/Blixy4/burundi-map),
 * licensed CC BY 3.0 IGO (https://creativecommons.org/licenses/by/3.0/igo/).
 * Changed: reduced to a name tree (coordinates and statistics removed).
 */

@Serializable
data class LocationTree(val source: String = "", val provinces: List<ProvinceNode> = emptyList())

@Serializable
data class ProvinceNode(val name: String, val communes: List<CommuneNode> = emptyList())

@Serializable
data class CommuneNode(val name: String, val zones: List<ZoneNode> = emptyList())

@Serializable
data class ZoneNode(val name: String, val collines: List<String> = emptyList())

class LocationRepository {

    private val mutex = Mutex()
    private var tree: LocationTree? = null

    @OptIn(ExperimentalResourceApi::class)
    suspend fun load(): LocationTree = mutex.withLock {
        tree ?: AppJson.decodeFromString(
            LocationTree.serializer(),
            Res.readBytes("files/burundi_locations.json").decodeToString()
        ).also { tree = it }
    }

    suspend fun provinces(): List<String> = load().provinces.map { it.name }

    suspend fun communes(province: String): List<String> =
        province(province)?.communes?.map { it.name }.orEmpty()

    suspend fun zones(province: String, commune: String): List<String> =
        commune(province, commune)?.zones?.map { it.name }.orEmpty()

    suspend fun collines(province: String, commune: String, zone: String): List<String> =
        commune(province, commune)?.zones?.firstOrNull { it.name.equals(zone, ignoreCase = true) }?.collines.orEmpty()

    private suspend fun province(name: String) =
        load().provinces.firstOrNull { it.name.equals(name, ignoreCase = true) }

    private suspend fun commune(province: String, commune: String) =
        province(province)?.communes?.firstOrNull { it.name.equals(commune, ignoreCase = true) }
}
