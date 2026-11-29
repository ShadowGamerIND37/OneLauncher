package org.tg.tgpolyplus.client

import org.tg.tgoneconfig.api.config.v1.Config
import org.tg.tgoneconfig.api.config.v1.annotations.Include
import org.tg.tgoneconfig.api.config.v1.annotations.Switch
import org.tg.tgpolyplus.TGPolyPlusConstants

object TGPolyPlusScreensConfig : Config(
    "${TGPolyPlusConstants.ID}-screens.json",
    "Screens (TG Launcher)",
    Category.OTHER,
) {
    @JvmStatic
    @Switch(
        title = "Settings",
        description = "Uses TG Launcher's settings, controls and resource packs pages.",
        subcategory = "Screens",
    )
    var customSettings = false

    @JvmStatic
    @Switch(
        title = "Create and edit world",
        description = "Uses TG Launcher's screens for making and editing worlds.",
        subcategory = "Screens",
    )
    var customWorlds = true

    @JvmStatic
    @Switch(
        title = "Connecting",
        description = "Uses TG Launcher's screens while joining and leaving servers and worlds.",
        subcategory = "Screens",
    )
    var customConnecting = true

    @JvmStatic
    //? if > 1.8.9 {
    @Switch(
        title = "Realms",
        description = "Uses TG Launcher's Realms screens.",
        subcategory = "Screens",
    )
    //?} else {
    /*@Include
    *///?}
    var customRealms = true

    @JvmStatic
    //? if = 1.8.9 {
    /*@Switch(
        title = "Modern Options layout",
        description = "Lays out the vanilla Options screen like newer versions do. Turn it off to keep it centered like 1.8.9.",
        subcategory = "Screens",
    )
    *///?} else {
    @Include
    //?}
    var modernOptionsLayout = true

    @JvmStatic @Include
    var onboardingAsked = false

    @JvmStatic @Include
    var vanillaHintShows = 0

    init {
        preload()
    }
}
