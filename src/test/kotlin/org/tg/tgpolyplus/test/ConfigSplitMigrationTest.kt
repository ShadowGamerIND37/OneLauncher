package org.tg.tgpolyplus.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.tg.tgoneconfig.api.config.v1.ConfigManager
import org.tg.tgpolyplus.TGPolyPlusConstants
import org.tg.tgpolyplus.client.MainMenuChoice
import org.tg.tgpolyplus.client.MainMenuFpsLimitMode
import org.tg.tgpolyplus.client.TGPolyPlusCosmeticsConfig
import org.tg.tgpolyplus.client.TGPolyPlusLobbyConfig
import org.tg.tgpolyplus.client.TGPolyPlusMainMenuConfig
import org.tg.tgpolyplus.client.lobby.LobbyTime
import java.nio.file.Files

class ConfigSplitMigrationTest {

    private companion object {
        val LEGACY_CONFIG = """
            {
                "useVanillaMainMenu": true,
                "hideMainMenuSocial": true,
                "hideMainMenuQuickplay": true,
                "mainMenuFpsLimitMode": {
                    "class": "org.tg.tgpolyplus.client.MainMenuFpsLimitMode",
                    "value": "CUSTOM"
                },
                "lobbyTime": "not a time at all",
                "mainMenuFpsLimit": 120,
                "panoramaInAllMenus": false,
                "customPanorama": false,
                "hideHeadCosmeticsWithHelmet": true,
                "hideFeetCosmeticsWithBoots": false,
                "showChatEmoji": false
            }
        """.trimIndent()

        @JvmStatic
        @BeforeAll
        fun migrate() {
            val folder = ConfigManager.active().folder
            Files.createDirectories(folder)
            Files.write(folder.resolve("${TGPolyPlusConstants.ID}.json"), LEGACY_CONFIG.toByteArray())
            Files.deleteIfExists(folder.resolve("${TGPolyPlusConstants.ID}-mainmenu.json"))
            Files.deleteIfExists(folder.resolve("${TGPolyPlusConstants.ID}-cosmetics.json"))
            Files.deleteIfExists(folder.resolve("${TGPolyPlusConstants.ID}-lobby.json"))

            TGPolyPlusMainMenuConfig.preload()
            TGPolyPlusCosmeticsConfig.preload()
        }
    }

    @Test
    fun `main menu options are carried over`() {
        assertEquals(MainMenuChoice.LOBBY, TGPolyPlusMainMenuConfig.mainMenu)
        assertTrue(TGPolyPlusMainMenuConfig.hideMainMenuSocial)
        assertTrue(TGPolyPlusMainMenuConfig.hideMainMenuQuickplay)
        assertEquals(MainMenuFpsLimitMode.CUSTOM, TGPolyPlusMainMenuConfig.mainMenuFpsLimitMode)
        assertEquals(120, TGPolyPlusMainMenuConfig.mainMenuFpsLimit)
        assertFalse(TGPolyPlusMainMenuConfig.panoramaInAllMenus)
        assertFalse(TGPolyPlusMainMenuConfig.customPanorama)
    }

    @Test
    fun `cosmetics options are carried over`() {
        assertTrue(TGPolyPlusCosmeticsConfig.hideHeadCosmeticsWithHelmet)
        assertFalse(TGPolyPlusCosmeticsConfig.hideFeetCosmeticsWithBoots)
    }

    @Test
    fun `options missing from the legacy config keep their default`() {
        assertFalse(TGPolyPlusMainMenuConfig.hideMainMenuRealms)
        assertFalse(TGPolyPlusMainMenuConfig.hideMainMenuModButtons)
    }

    /** One value the split config cannot read must not cost the options copied after it. */
    @Test
    fun `an unreadable value does not abort the rest of the migration`() {
        assertEquals(LobbyTime.CAPTURED, TGPolyPlusLobbyConfig.lobbyTime)
        assertFalse(TGPolyPlusMainMenuConfig.panoramaInAllMenus)
    }

    @Test
    fun `the migration only runs once`() {
        assertTrue(TGPolyPlusMainMenuConfig.migratedFromLegacyConfig)
        assertTrue(TGPolyPlusCosmeticsConfig.migratedFromLegacyConfig)

        val folder = ConfigManager.active().folder
        assertTrue(Files.exists(folder.resolve("${TGPolyPlusConstants.ID}-mainmenu.json")))
        assertTrue(Files.exists(folder.resolve("${TGPolyPlusConstants.ID}-cosmetics.json")))
    }
}
