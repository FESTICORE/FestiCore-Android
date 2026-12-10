package io.festicore.service.ads

import io.festicore.core.network.client.createFestiCoreHttpClient
import io.festicore.core.network.endpoint.festiCoreRequest
import io.festicore.ui.designkit.component.ad.FestiCoreAdPlacement
import io.ktor.client.request.header
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable

internal const val GOOGLE_SAMPLE_APP_ID = "ca-app-pub-3940256099942544~3347511713"
internal const val GOOGLE_SAMPLE_NATIVE_UNIT = "ca-app-pub-3940256099942544/2247696110"
private val AppIdPattern = Regex("ca-app-pub-[0-9]{16}~[0-9]{10}")
private val NativeUnitPattern = Regex("ca-app-pub-[0-9]{16}/[0-9]{10}")

internal fun nativeAdUnit(
    appId: String,
    unit: String,
    optIn: Boolean,
    stage: Boolean,
    debug: Boolean,
): String? {
    if (!optIn) return null
    if (stage) return GOOGLE_SAMPLE_NATIVE_UNIT.takeIf { debug && appId == GOOGLE_SAMPLE_APP_ID }
    if (debug) return null
    if (!AppIdPattern.matches(appId) || !NativeUnitPattern.matches(unit)) return null
    if (appId.startsWith("ca-app-pub-3940256099942544~") || unit.startsWith("ca-app-pub-3940256099942544/")) return null
    if (appId.substringBefore('~') != unit.substringBefore('/')) return null
    return unit
}

@Serializable
internal data class NativeAdPolicy(
    val provider: String,
    val enabled: Boolean,
    val placements: List<String>,
) {
    fun enabledPlacements(): Set<FestiCoreAdPlacement> {
        if (provider != "admob" || !enabled) return emptySet()
        val known = FestiCoreAdPlacement.entries.associateBy(FestiCoreAdPlacement::wireName)
        if (placements.any { it !in known }) return emptySet()
        return placements.mapTo(mutableSetOf()) { known.getValue(it) }
    }
}

internal suspend fun fetchNativeAdPlacements(baseUrl: String): Set<FestiCoreAdPlacement> = try {
    withTimeoutOrNull(5_000) {
        val client = createFestiCoreHttpClient(baseUrl, configure = { followRedirects = false })
        try {
            client.festiCoreRequest<NativeAdPolicy>(onResponse = { response ->
                require(
                    response.headers.getAll(HttpHeaders.CacheControl).orEmpty().any { value ->
                        value.split(',').any { it.trim().equals("no-store", ignoreCase = true) }
                    },
                )
            }) {
                method = HttpMethod.Get
                url("api/v1/config/ads")
                header(HttpHeaders.CacheControl, "no-store")
            }.enabledPlacements()
        } finally {
            client.close()
            client.engine.close()
        }
    }.orEmpty()
} catch (error: CancellationException) {
    throw error
} catch (_: Exception) {
    emptySet()
}
