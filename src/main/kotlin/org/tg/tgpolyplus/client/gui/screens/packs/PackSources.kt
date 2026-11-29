package org.tg.tgpolyplus.client.gui.screens.packs

import java.nio.file.Path
//? if > 1.8.9 {
import net.minecraft.server.packs.FilePackResources
import net.minecraft.server.packs.PathPackResources
import net.minecraft.server.packs.repository.Pack
import org.tg.tgpolyplus.mixin.client.access.PackFileSupplierAccessor
import org.tg.tgpolyplus.mixin.client.access.PackPathSupplierAccessor
import org.tg.tgpolyplus.mixin.client.access.PackResourcesAccessor

internal object PackSources {
    fun pathOf(pack: Pack): Path? = runCatching {
        when (val supplier = (pack as Any as PackResourcesAccessor).`tgpolyplus$resources`()) {
            is PathPackResources.PathResourcesSupplier -> (supplier as Any as PackPathSupplierAccessor).`tgpolyplus$content`()
            is FilePackResources.FileResourcesSupplier -> (supplier as Any as PackFileSupplierAccessor).`tgpolyplus$content`()?.toPath()
            else -> null
        }
    }.getOrNull()
}
//?}
