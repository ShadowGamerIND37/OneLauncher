package org.tg.tgpolyplus.client

import net.fabricmc.loader.api.FabricLoader
import org.tg.tgpolyplus.privacy.LauncherEnvironment

object TGLauncherWindowTitle {
    private const val BRAND = "TG Launcher"
    private const val BRAND_PROPERTY = "minecraft.launcher.brand"
    private const val VERSION_PROPERTY = "minecraft.launcher.version"

    private val title: String? by lazy {
        runCatching { if (LauncherEnvironment.isTGLauncher) build() else null }.getOrNull()
    }

    @JvmStatic
    fun apply(vanilla: String): String = title ?: vanilla

    private fun build(): String {
        val client = launcherVersion()?.let { "$BRAND $it" } ?: BRAND
        val minecraft = FabricLoader.getInstance().getModContainer("minecraft")
            .map { it.metadata.version.friendlyString }
            .orElse("")
        return if (minecraft.isBlank()) client else "$client - Minecraft $minecraft"
    }

    private fun launcherVersion(): String? {
        if (!System.getProperty(BRAND_PROPERTY)?.trim().equals(BRAND, ignoreCase = true)) return null
        return System.getProperty(VERSION_PROPERTY)?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("$") }
    }
}
