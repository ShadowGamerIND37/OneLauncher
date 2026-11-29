package org.tg.tgpolyplus.client

import org.tg.tgpolyplus.client.lobby.StartupSounds
import org.tg.tgpolyplus.libs.ktor.client.HttpClient
import org.tg.tgpolyplus.libs.ktor.client.engine.cio.CIO
import org.tg.tgpolyplus.libs.ktor.client.plugins.ClientRequestException
import org.tg.tgpolyplus.libs.ktor.client.plugins.HttpRequestRetry
import org.tg.tgpolyplus.libs.ktor.client.plugins.HttpResponseValidator
import org.tg.tgpolyplus.libs.ktor.client.plugins.HttpTimeout
import org.tg.tgpolyplus.libs.ktor.client.plugins.ServerResponseException
import org.tg.tgpolyplus.libs.ktor.client.plugins.contentnegotiation.ContentNegotiation
import org.tg.tgpolyplus.libs.ktor.client.plugins.defaultRequest
import org.tg.tgpolyplus.libs.ktor.client.plugins.websocket.WebSockets
import org.tg.tgpolyplus.libs.ktor.client.statement.bodyAsText
import org.tg.tgpolyplus.libs.ktor.client.statement.request
import org.tg.tgpolyplus.libs.ktor.http.HttpMethod
import org.tg.tgpolyplus.libs.ktor.http.HttpStatusCode
import org.tg.tgpolyplus.libs.ktor.http.Url
import org.tg.tgpolyplus.libs.ktor.http.userAgent
import org.tg.tgpolyplus.libs.ktor.serialization.kotlinx.json.json
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.tg.tgpolyplus.TGPolyPlusConstants
import org.tg.tgpolyplus.client.cosmetics.CosmeticAssetCache
import org.tg.tgpolyplus.client.cosmetics.CosmeticCatalog
import org.tg.tgpolyplus.client.cosmetics.CosmeticLoadProgress
import org.tg.tgpolyplus.client.cosmetics.CosmeticService
import org.tg.tgpolyplus.client.cosmetics.CosmeticSync
import org.tg.tgpolyplus.client.featured.FeaturedServers
import org.tg.tgpolyplus.client.features.AdaptiveBlurDefaults
import org.tg.tgpolyplus.client.features.AdvancedModCards
import org.tg.tgpolyplus.client.features.BadMods
import org.tg.tgpolyplus.client.features.DefaultModOrder
import org.tg.tgpolyplus.client.features.PylonRawInput
import org.tg.tgpolyplus.client.features.DefaultSettings
import org.tg.tgpolyplus.client.features.GenericModNames
import org.tg.tgpolyplus.client.features.JvmAdvisor
import org.tg.tgpolyplus.client.features.StartupTimeNotice
import org.tg.tgpolyplus.client.features.ModpackDiff
import org.tg.tgpolyplus.client.features.OnboardingFeatures
import org.tg.tgpolyplus.client.gui.PauseMenuPanel
import org.tg.tgpolyplus.client.gui.VanillaMenuButton
import org.tg.tgpolyplus.client.gui.preview.PlayerPreviewRenderer
import org.tg.tgpolyplus.client.host.HostWorldManager
import org.tg.tgpolyplus.client.launcher.SessionAccounts
import org.tg.tgpolyplus.client.launcher.SessionRefresh
import org.tg.tgpolyplus.client.legal.LegalDocuments
import org.tg.tgpolyplus.client.network.http.MinecraftLoginGate
import org.tg.tgpolyplus.client.network.http.PolyAuthorization
import org.tg.tgpolyplus.client.network.p2p.P2PSessionManager
import org.tg.tgpolyplus.client.network.websocket.PolyConnection
import org.tg.tgpolyplus.client.network.websocket.ServerboundPacket
//? if > 1.8.9
import org.tg.tgpolyplus.client.pets.PetEntities
import org.tg.tgpolyplus.client.privacy.PrivacyEnforcement
import org.tg.tgpolyplus.client.privacy.PrivacyGate
import org.tg.tgpolyplus.client.privacy.RichTextPrivacy
import org.tg.tgpolyplus.client.social.DiscordLink
import org.tg.tgpolyplus.client.social.FriendsRepository
import org.tg.tgpolyplus.client.social.GroupsRepository
import org.tg.tgpolyplus.client.serverapi.TGLauncherServerApi
import org.tg.tgpolyplus.client.social.SessionsRepository
import org.tg.tgpolyplus.client.party.Parties
import org.tg.tgpolyplus.client.party.PartyRepository
import org.tg.tgpolyplus.client.stats.PlaySessions
import org.tg.tgpolyplus.client.status.StatusPage
import org.tg.tgpolyplus.client.utils.ClientPlatform
import org.tg.tgpolyplus.client.utils.runSuspendCatching
import org.tg.tgpolyplus.privacy.PrivacyConsent
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.tg.tgpolyplus.client.gui.TGPolyPlusTGOneConfigIntegration
import org.tg.tgpolyplus.client.gui.registerTGPolyPlusPixelIcons
import org.tg.tgpolyplus.client.gui.screens.settings.TGLauncherSettingsPages
import org.tg.tgpolyplus.client.gui.screens.settings.ArgentumSettingsPages
import org.tg.tgpolyplus.client.gui.screens.settings.SodiumSettingsPages
import org.tg.tgpolyplus.client.gui.widgets.ShellWidgetRegistry

//? if wwaypoints
import org.tg.tgpolyplus.compat.WWaypointsCompat

//? if >= 1.21.11 {
import org.tg.tgpolyplus.client.gui.panorama.CustomPanorama
//?}

//? if < 1.21.4 && > 1.8.9
/*import org.tg.tgpolyplus.client.lobby.LobbyPipelines*/

object TGPolyPlusClient {
    private val LOGGER = LogManager.getLogger(TGPolyPlusConstants.NAME)
    private val cosmeticsRefreshInProgress = AtomicBoolean(false)
    private val cosmeticsRefreshQueued = AtomicBoolean(false)

    private val EXCEPTION_HANDLER = CoroutineExceptionHandler { _, throwable ->
        LOGGER.error("Uncaught exception in TG PolyPlus coroutine", throwable)
    }

    @JvmField val SCOPE = CoroutineScope(SupervisorJob() + Dispatchers.Default + EXCEPTION_HANDLER)

    @JvmField val JSON = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @JvmField val HTTP = HttpClient(CIO) {
        defaultRequest {
            userAgent("${TGPolyPlusConstants.NAME}/${TGPolyPlusConstants.VERSION}")
        }

        install(ContentNegotiation) {
            json(JSON)
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }

        install(HttpRequestRetry) {
            maxRetries = 2
            retryIf { _, _ -> false }
            retryOnExceptionIf { request, cause ->
                cause is IOException && (request.method == HttpMethod.Get || request.method == HttpMethod.Head)
            }
            constantDelay(millis = 250, randomizationMs = 250)
        }

        install(WebSockets) {
            pingIntervalMillis = 15_000
        }

        install(PrivacyGate)

        HttpResponseValidator {
            validateResponse { response ->
                val status = response.status
                // Only 4xx and 5xx are failures 1xx like the 101 WebSocket upgrade and 3xx are not
                if (status.value < HttpStatusCode.BadRequest.value) return@validateResponse
                if (status == HttpStatusCode.Unauthorized) return@validateResponse
                if (response.request.url.host != apiHost()) return@validateResponse

                val text = runSuspendCatching { response.bodyAsText() }.getOrDefault("")
                throw if (status.value >= 500) {
                    ServerResponseException(response, text)
                } else {
                    ClientRequestException(response, text)
                }
            }
        }
    }

    private fun apiHost(): String? =
        runCatching { Url(TGPolyPlusConfig.apiUrl.url).host }.getOrNull()

    private inline fun step(name: String, block: () -> Unit) {
        runCatching(block).onFailure { error ->
            LOGGER.error("TG PolyPlus init step '{}' failed; continuing without it", name, error)
        }
    }

    fun initialize() {
        step("sentry") { TGPolyPlusSentry.initialize() }
        step("crash outcome tracker") { CrashOutcomeTracker.installHeartbeat() }
        step("crash log upload") { SCOPE.launch(Dispatchers.IO) { TGPolyPlusCrashLogUploader.uploadPending() } }
        step("pause screen config preload") { TGPolyPlusPauseConfig.preload() }
        step("lobby config preload") { TGPolyPlusLobbyConfig.preload() }
        step("party config preload") { TGPolyPlusPartyConfig.preload() }
        step("config preload") { TGPolyPlusConfig.preload() }
        step("main menu config preload") { TGPolyPlusMainMenuConfig.preload() }
        step("screens config preload") { TGPolyPlusScreensConfig.preload() }
        step("startup sounds") { StartupSounds.prepare() }
        step("cosmetics config preload") { TGPolyPlusCosmeticsConfig.preload() }
        step("pylon raw input") { PylonRawInput.initialize() }
        step("privacy enforcement") { PrivacyEnforcement.syncConfig() }
        step("legal documents") {
            if (PrivacyConsent.state() == PrivacyConsent.State.ACCEPTED && !PrivacyConsent.managedByLauncher) {
                SCOPE.launch(Dispatchers.IO) { LegalDocuments.load() }
            }
        }
        step("rich text privacy") { RichTextPrivacy.warmUp() }
        step("default settings") { DefaultSettings.initialize() }
        step("pixel icons") { registerTGPolyPlusPixelIcons() }
        step("tgoneconfig ui") { TGPolyPlusTGOneConfigIntegration.register() }
        step("sodium settings") { SodiumSettingsPages.register() }
        step("argentum settings") { ArgentumSettingsPages.register() }
        step("tg launcher settings") { TGLauncherSettingsPages.register() }
        step("widgets") { ShellWidgetRegistry.registerBuiltIns() }
        step("default mod order") { DefaultModOrder.initialize() }
        step("advanced mod cards") { AdvancedModCards.initialize() }
        step("generic mod names") { GenericModNames.initialize() }
        step("onboarding") { OnboardingFeatures.initialize() }
        //? if < 1.21.4 && > 1.8.9
        /*step("lobby shaders") { LobbyPipelines.register() }*/
        step("adaptive blur") { AdaptiveBlurDefaults.initialize() }
        step("jvm advisor") { JvmAdvisor.initialize() }
        step("startup time notice") { StartupTimeNotice.register() }
        step("modpack diff") { ModpackDiff.logAsync() }
        step("bad mods") { BadMods.checkAsync() }
        step("login gate") { MinecraftLoginGate.register() }
        step("session refresh") { SessionRefresh.register() }
        step("featured servers") { FeaturedServers.warmUp() }
        step("status page") { StatusPage.start() }
        step("tg launcher server api") { TGLauncherServerApi.initialize() }
        //? if wwaypoints
        step("wwaypoints compat") { WWaypointsCompat.initialize() }

        //? if >= 1.21.1 || = 1.8.9
        step("early init CosmeticSync") { CosmeticSync.earlyInitialize() }
        step("early init FriendsRepository") { FriendsRepository.earlyInitialize() }
        step("early init GroupsRepository") { GroupsRepository.earlyInitialize() }
        // global chat is disabled for now
        // step("early init GlobalChatRepository") { GlobalChatRepository.earlyInitialize() }
        step("early init SessionsRepository") { SessionsRepository.earlyInitialize() }
        step("early init P2PSessionManager") { P2PSessionManager.earlyInitialize() }
        step("parties") { Parties.initialize() }

        //? if >= 1.21.1
        step("pet entities") { PetEntities.register() }
        //? if = 1.21.1 || >= 1.21.8
        step("player preview") { PlayerPreviewRenderer.initialize() }
        step("vanilla menu button") { VanillaMenuButton.register() }
        step("pause menu panel") { PauseMenuPanel.register() }

        step("websocket") {
            PolyConnection.initialize {
                LOGGER.info("Connected to TG PolyPlus WebSocket server.")

                SCOPE.launch {
                    PolyConnection.sendPacket(ServerboundPacket.GetActiveCosmetics(ClientPlatform.localPlayerUuid().toString()))
                    //? if >= 1.21.1 || = 1.8.9
                    CosmeticSync.resubscribeVisiblePlayers()
                    if (Minecraft.getInstance().player != null) {
                        refreshCosmetics()
                    }

                    FriendsRepository.refreshAll()
                    GroupsRepository.refreshGroups()
                    // GlobalChatRepository.refreshHistory() // Global chat is disabled for now.
                    SessionsRepository.refreshIncoming()
                    PartyRepository.refresh()
                    DiscordLink.refresh()
                }
            }
        }

        step("session accounts") { SessionAccounts.capture() }
        step("play sessions") { PlaySessions.initialize() }

        step("cosmetics prefetch") { refreshCosmetics() }
        step("commands") { TGPolyPlusCommands.register() }
        step("host world") { HostWorldManager.registerLanPublishHook() }
        //? if >= 1.21.11
        step("panorama") { CustomPanorama.initialize() }
    }

    // Full reset of auth caches and API data
    fun refresh() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        LOGGER.info("Refreshing TG PolyPlus Client...")

        SCOPE.launch {
            runSuspendCatching { PolyAuthorization.reset() }

            runCatching {
                CosmeticCatalog.reset()
                CosmeticAssetCache.reset()
            }

            runCatching { PolyConnection.reconnect() }
            runCatching { P2PSessionManager.reconnect() }
            runCatching { FeaturedServers.refresh(force = true) }

            refreshCosmeticsInternal()
        }
    }

    // Refetches cosmetics without wiping auth or caches
    fun refreshCosmetics() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        if (!cosmeticsRefreshInProgress.compareAndSet(false, true)) {
            cosmeticsRefreshQueued.set(true)
            return
        }

        SCOPE.launch {
            try {
                do refreshCosmeticsInternal() while (cosmeticsRefreshQueued.getAndSet(false))
            } finally {
                cosmeticsRefreshInProgress.set(false)
            }
            if (cosmeticsRefreshQueued.get()) refreshCosmetics()
        }
    }

    // Covers a command running before the join refresh finishes
    fun refreshCosmeticsIfNeeded() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        if (CosmeticCatalog.ownedIds().isNotEmpty() || CosmeticCatalog.allDefinitions().isNotEmpty()) {
            CosmeticLoadProgress.markLoaded()
            return
        }
        refreshCosmetics()
    }

    private suspend fun refreshCosmeticsInternal() {
        LOGGER.info("Refreshing cosmetics catalog and player data...")
        CosmeticLoadProgress.beginRefresh()

        try {
            runSuspendCatching { CosmeticCatalog.refreshCatalog() }
                .onFailure { LOGGER.error("Cosmetic catalog refresh failed", it) }
            runSuspendCatching { CosmeticCatalog.refreshPlayer() }
                .onFailure { LOGGER.error("Player cosmetics refresh failed", it) }
            //? if >= 1.21.1 {
            runSuspendCatching { CosmeticService.syncLocalActive() }
                .onFailure { LOGGER.error("Local active cosmetics sync failed", it) }
            //?} else {
            /*CosmeticCatalog.applyRemoteEquipped(ClientPlatform.localPlayerUuid(), CosmeticCatalog.localEquipped().equipped)
            runCatching { CosmeticSync.applyLocalActiveFromCatalog() }
                .onFailure { LOGGER.error("Local active cosmetics apply failed", it) }
            *///?}
        } finally {
            CosmeticLoadProgress.onMetadataComplete()
        }
    }
}
