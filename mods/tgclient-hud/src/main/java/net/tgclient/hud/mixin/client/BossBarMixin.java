package net.tgclient.hud.mixin.client;

import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.layout.DefaultHudLayout;
import net.tgclient.hud.modules.impl.render.NoBossBar;
import net.minecraft.class_332;
import net.minecraft.class_337;
import net.minecraft.class_345;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_337.class})
public class BossBarMixin {
   @Shadow
   @Final
   private Map<UUID, class_345> field_2060;

   @Inject(
      method = {"method_1796"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRender(class_332 graphics, CallbackInfo ci) {
      ModuleManager mm = ModuleManager.getInstance();
      DefaultHudLayout.setBossRows(this.field_2060.size());
      if (mm != null) {
         NoBossBar noBossBar = (NoBossBar)mm.getModule(NoBossBar.class);
         if (noBossBar != null && noBossBar.isEnabled()) {
            ci.cancel();
            DefaultHudLayout.setBossRows(0);
         }
      }

   }
}
