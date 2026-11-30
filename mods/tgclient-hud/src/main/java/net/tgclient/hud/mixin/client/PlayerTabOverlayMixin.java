package net.tgclient.hud.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.NametagIconModule;
import net.tgclient.hud.modules.impl.render.PingOverlay;
import net.tgclient.hud.network.TgClientUserCache;
import net.minecraft.class_11719;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_355;
import net.minecraft.class_5250;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_355.class})
public class PlayerTabOverlayMixin {
   private static final String FC_ICON_CHAR = "\ue000";
   private static final class_2583 FC_ICON_STYLE;

   @Inject(
      method = {"method_1923"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderPingIcon(class_332 graphics, int width, int x, int y, class_640 playerInfo, CallbackInfo ci) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         PingOverlay pingOverlay = (PingOverlay)mm.getModule(PingOverlay.class);
         if (pingOverlay != null && pingOverlay.isEnabled()) {
            ci.cancel();
            int latency = playerInfo.method_2959();
            String text = pingOverlay.formatPing(latency);
            int color = pingOverlay.getPingColor(latency);
            class_310 mc = class_310.method_1551();
            int textWidth = mc.field_1772.method_1727(text);
            graphics.method_51433(mc.field_1772, text, x + width - textWidth - 1, y, color, pingOverlay.hasTextShadow());
         }
      }
   }

   @ModifyReturnValue(
      method = {"method_1918"},
      at = {@At("RETURN")}
   )
   private class_2561 onGetNameForDisplay(class_2561 original, class_640 playerInfo) {
      if (!NametagIconModule.shouldShowInTabList()) {
         return original;
      } else {
         String name = playerInfo.method_2966().name();
         if (!TgClientUserCache.getInstance().isTgClientUser(playerInfo.method_2966().id(), name)) {
            return original;
         } else {
            class_5250 icon = class_2561.method_43470("\ue000").method_27696(FC_ICON_STYLE);
            class_5250 prefix = class_2561.method_43470("").method_10852(icon).method_10852(class_2561.method_43470(" "));
            return prefix.method_10852(original);
         }
      }
   }

   static {
      FC_ICON_STYLE = class_2583.field_24360.method_27704(new class_11719.class_11721(class_2960.method_60655("tgclient-hud", "icon")));
   }
}
