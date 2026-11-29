package org.tg.tgpolyplus.client.privacy

import org.apache.logging.log4j.LogManager
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.TGPolyPlusSentry
import org.tg.tgpolyplus.client.featured.FeaturedServers
import org.tg.tgpolyplus.client.features.BadMods
import org.tg.tgpolyplus.client.network.p2p.P2PSessionManager
import org.tg.tgpolyplus.client.network.websocket.PolyConnection
import org.tg.tgpolyplus.privacy.PrivacyConsent
import java.util.concurrent.atomic.AtomicBoolean

object PrivacyEnforcement {
    private val LOGGER = LogManager.getLogger("TGPolyPlus/Privacy")

    private val syncing = AtomicBoolean(false)

    private val bootstrapped = AtomicBoolean(false)

    fun apply() {
        val allowed = PrivacyConsent.allowsOnlineServices()
        LOGGER.info(
            "Applying privacy consent: state={}, launcherManaged={}, onlineServices={}",
            PrivacyConsent.state(),
            PrivacyConsent.managedByLauncher,
            if (allowed) "enabled" else "disabled",
        )
        if (allowed) TGPolyPlusSentry.initialize() else TGPolyPlusSentry.shutdown()
        PolyConnection.applyConsent()
        P2PSessionManager.applyConsent()
        FeaturedServers.applyConsent()

        if (allowed) {
            if (bootstrapped.compareAndSet(false, true)) {
                LOGGER.info("Consent granted; bootstrapping TG PolyPlus online services.")
                TGPolyPlusClient.refreshCosmetics()
            }
            BadMods.checkAsync()
        } else {
            bootstrapped.set(false)
        }
    }

    fun syncConfig() {
        syncing.set(true)
        try {
            TGPolyPlusConfig.acceptedLegalTerms = PrivacyConsent.allowsOnlineServices()
        } finally {
            syncing.set(false)
        }
    }

    fun onConfigChanged(accepted: Boolean) {
        if (syncing.get()) return
        if (accepted == PrivacyConsent.allowsOnlineServices()) return
        if (accepted) PrivacyConsent.accept() else PrivacyConsent.decline()
        apply()
    }

    fun acceptDocuments(terms: Int, privacy: Int) {
        PrivacyConsent.accept(terms, privacy)
        syncConfig()
        apply()
    }
}
