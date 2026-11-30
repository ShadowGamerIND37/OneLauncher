package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.ScoreboardMod;
import net.minecraft.class_266;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_329.class})
public class ScoreboardHudMixin {
   @Inject(
      method = {"method_1757"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderScoreboardSidebar(class_332 graphics, class_266 objective, CallbackInfo ci) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         ScoreboardMod scoreboard = (ScoreboardMod)mm.getModule(ScoreboardMod.class);
         if (scoreboard != null && scoreboard.isEnabled()) {
            scoreboard.renderScoreboard(graphics, objective);
            ci.cancel();
         }
      }

   }
}
