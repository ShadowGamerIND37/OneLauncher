package org.tg.tgpolyplus.client.cosmetics

import org.tg.tgpolyplus.libs.ktor.client.call.body
import org.tg.tgpolyplus.libs.ktor.client.request.get
import org.tg.tgpolyplus.libs.ktor.client.request.parameter
import org.apache.logging.log4j.LogManager
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.BundleInfo
import org.tg.tgpolyplus.client.network.http.responses.BundleSearchResponse
import org.tg.tgpolyplus.client.network.http.responses.BundleViewResponse
import org.tg.tgpolyplus.client.utils.runSuspendCatching

class FeaturedBundle(val info: BundleInfo, val cosmetics: List<Int>, val emotes: List<Int>)

object BundleCatalog {
    private val LOGGER = LogManager.getLogger()

    const val MAX_PAGE_SIZE = 100

    suspend fun search(
        page: Int = 1,
        perPage: Int = 50,
        text: String? = null,
    ): Result<BundleSearchResponse> = runSuspendCatching {
        TGPolyPlusClient.HTTP.get("${TGPolyPlusConfig.apiUrl}/bundles/search") {
            parameter("page", page.coerceAtLeast(1))
            parameter("nb", perPage.coerceIn(1, MAX_PAGE_SIZE))
            if (!text.isNullOrBlank()) parameter("text", text)
        }.body<BundleSearchResponse>()
    }.onFailure { LOGGER.error("Failed to search bundles", it) }

    suspend fun view(id: Int): Result<BundleViewResponse> = runSuspendCatching {
        TGPolyPlusClient.HTTP.get("${TGPolyPlusConfig.apiUrl}/bundles/view/$id").body<BundleViewResponse>()
    }.onFailure { LOGGER.error("Failed to view bundle {}", id, it) }

    suspend fun featured(): FeaturedBundle? {
        val info = search(perPage = MAX_PAGE_SIZE).getOrNull()?.bundles?.firstOrNull { it.purchasable } ?: return null
        val contents = view(info.id).getOrNull() ?: return null
        return FeaturedBundle(info, contents.cosmetics, contents.emotes)
    }
}
