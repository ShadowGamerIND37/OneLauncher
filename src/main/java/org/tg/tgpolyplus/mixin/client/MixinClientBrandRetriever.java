package org.tg.tgpolyplus.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientBrandRetriever.class)
public abstract class MixinClientBrandRetriever {
    @ModifyReturnValue(method = "getClientModName", at = @At("RETURN"))
    private static String tgpolyplus$tgLauncherBrand(String original) {
        //? if = 1.8.9 {
        /*return "fabric".equals(original) ? "tg launcher" : original;
        *///?} else
        return "fabric".equals(original) ? "tg launcher (fabric)" : original;
    }
}
