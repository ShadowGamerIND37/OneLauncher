@file:OptIn(ExperimentalTGOneConfigUiApi::class)

package org.tg.tgpolyplus.client.gui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import net.minecraft.client.gui.screens.TitleScreen
import org.tg.tgoneconfig.api.ui.v1.ChangelogSources
import org.tg.tgoneconfig.api.ui.v1.ExperimentalTGOneConfigUiApi
import org.tg.tgoneconfig.api.ui.v1.ModCardIcons
import org.tg.tgoneconfig.api.ui.v1.ModSortModes
import org.tg.tgoneconfig.api.ui.v1.TGOneConfigUI
import org.tg.tgoneconfig.api.ui.v1.components.ProvidePopupSounds
import org.tg.tgoneconfig.api.ui.v1.page.TGOneConfigPage
import org.tg.tgoneconfig.api.ui.v1.page.TGOneConfigPages
import org.tg.tgoneconfig.api.ui.v1.page.PageGroup
import org.tg.tgoneconfig.api.ui.v1.page.PageText
import org.tg.tgoneconfig.api.ui.v1.theme.TGOneConfigTheme
import org.tg.tgoneconfig.internal.ui.screens.ModConfig
import org.tg.tgpolyplus.TGPolyPlusConstants
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.features.DefaultModOrder
import org.tg.tgpolyplus.client.gui.lobbyshell.LobbyPage
import org.tg.tgpolyplus.client.gui.screens.settings.SettingsMemory
import org.tg.tgpolyplus.client.utils.ClientPlatform

object TGPolyPlusTGOneConfigIntegration {
    private const val MODS_PAGE = "tgoneconfig:mods"
    private const val BRAND_LOGO = "assets/tgpolyplus/brand/tg.svg"
    private const val MOD_ICONS = "assets/tgpolyplus/modicons/"
    private const val TG_GROUP_ORDER = 150

    private val modIcons = setOf(
        "betterhurtcam", "betternightvision", "betterscreens", "blur", "confirmdisconnect", "countdown", "crosshairtweaks",
        "custom-block-highlight", "droppeditemtweaks", "fastquit", "fovchanger", "freelook", "gammautils", "itemphysiclite",
        "lambdynlights", "mountopacity", "numericalenchantments", "overlaytweaks", "polydium", "rendertweaks", "sciophobia",
        "scrolltweaks", "shaketweaks", "shieldstatus", "simplenickhider", "smoothskies", "tipper", "tooltipscroll",
        "waveycapes", "zoomify",
    )

    private val wardrobePage = object : TGOneConfigPage(
        "tgpolyplus:wardrobe",
        PageText.translatable("tgpolyplus.page.wardrobe", "Wardrobe"),
        "assets/tgpolyplus/ico/stars.svg",
        PageGroup.PERSONALIZATION,
    ) {
        override val order: Int get() = 150

        @Composable
        override fun Content() = ProvidePopupSounds(false) { TGPolyPlusCosmeticsScreen() }
    }

    private val tgLauncherGroup = PageGroup.create(
        "tgpolyplus:tg launcher",
        PageText.translatable("tgpolyplus.pagegroup.tg launcher", "TG Launcher"),
        TG_GROUP_ORDER,
    )

    private val sectionShown by lazy { mutableStateOf(TGPolyPlusConfig.tgOneConfigSection) }

    fun showSection(shown: Boolean) {
        sectionShown.value = shown
    }

    private class TGLauncherPageSpec(val slug: String, val file: String, val title: String, val icon: String)

    private class TGLauncherConfigPage(spec: TGLauncherPageSpec, override val order: Int, group: PageGroup) : TGOneConfigPage(
        "tgpolyplus:tg launcher/${spec.slug}",
        PageText.translatable("tgpolyplus.page.tg launcher.${spec.slug}", spec.title),
        spec.icon,
        group,
    ) {
        private val configId = "${TGPolyPlusConstants.ID}${spec.file}.json"

        override val showInSidebar: Boolean get() = sectionShown.value

        @Composable
        override fun Content() = ModConfig(configId)
    }

    private val tgLauncherPages: List<TGOneConfigPage> = listOf(
        TGLauncherPageSpec("general", "", "General", "settings"),
        TGLauncherPageSpec("cosmetics", "-cosmetics", "Cosmetics", "assets/tgpolyplus/ico/stars.svg"),
        TGLauncherPageSpec("lobby", "-lobby", "Lobby", SOCIAL_ASSETS + "minecraft-block.svg"),
        TGLauncherPageSpec("mainmenu", "-mainmenu", "Main menu", "layers"),
        TGLauncherPageSpec("party", "-party", "Party", SOCIAL_ASSETS + "users-01.svg"),
        TGLauncherPageSpec("pause", "-pause", "Pause screen", SOCIAL_ASSETS + "pause-circle.svg"),
        TGLauncherPageSpec("screens", "-screens", "Screens", "cog"),
    ).mapIndexed { index, spec -> TGLauncherConfigPage(spec, index, tgLauncherGroup) }

    private val generalPage = tgLauncherPages.first()
    private val screensPage = tgLauncherPages.last()

    fun register() {
        if (TGOneConfigPages.byId(wardrobePage.id) == null) TGOneConfigPages.register(wardrobePage)
        tgLauncherPages.forEach { TGOneConfigPages.registerIfAbsent(it) }
        ModCardIcons.register { modId, defaultIcon -> modCardIcon(modId, defaultIcon) }
        ModSortModes.register(DefaultModOrder.recommendedMode)
        ChangelogSources.register(ModpackChangelog)
        TGOneConfigTheme.overrideLogo(BRAND_LOGO)
    }

    @JvmStatic
    fun openCosmetics() = TGOneConfigUI.open(wardrobePage)

    fun openCosmeticsFromKeybind() {
        val screen = ClientPlatform.currentScreen()
        if (screen is TGPolyPlusLobbyScreen) {
            screen.showPage(LobbyPage.Wardrobe)
        } else if (screen == null || screen is TitleScreen || MainMenuReplacement.isMenu(screen)) {
            openCosmetics()
        }
    }

    @JvmStatic
    fun openMods() = TGOneConfigUI.open(MODS_PAGE)

    @JvmStatic
    fun openSettings() = TGOneConfigUI.open()

    @JvmStatic
    fun openTGLauncherSettings() = openReturning { TGOneConfigUI.open(generalPage) }

    @JvmStatic
    fun openScreensSettings() = openReturning { TGOneConfigUI.open(screensPage) }

    fun openSettingsReturning() = openReturning { TGOneConfigUI.open() }

    private fun openReturning(open: () -> Unit) {
        val host = ClientPlatform.currentScreen()?.takeUnless { TGOneConfigUI.isTGOneConfigScreen(it) }
        SettingsMemory.openReturningTo(host, open)
    }

    private fun modCardIcon(modId: String, defaultIcon: String?): String? {
        val id = when (val base = modId.replaceFirst(Regex("(v\\d+)?\\.(json|toml)$"), "")) {
            "fullbright", "polyfullbright" -> "gammautils"
            "legacy_waveycapes" -> "waveycapes"
            "tntcountdown" -> "countdown"
            "itemphysicliteconfig.mixins", "oitemphysic" -> "itemphysiclite"
            "hypixelautotip" -> "tipper"
            else -> base
        }
        if (id.startsWith("tgpolyplus")) return MOD_ICONS + "tgpolyplus.svg"
        return if (id in modIcons) "$MOD_ICONS$id.svg" else defaultIcon
    }
}
