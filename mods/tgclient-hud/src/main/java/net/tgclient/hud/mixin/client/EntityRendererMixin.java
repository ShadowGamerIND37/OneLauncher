package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.accessor.EntityRenderStateAccessor;
import net.tgclient.hud.modules.impl.render.NametagIconModule;
import net.tgclient.hud.network.TgClientUserCache;
import net.minecraft.class_10017;
import net.minecraft.class_11719;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_897.class})
public class EntityRendererMixin<T extends class_1297, S extends class_10017> {
   private static final String FC_ICON_CHAR = "\ue000";
   private static final class_2583 FC_ICON_STYLE;

   @Inject(
      method = {"method_62354"},
      at = {@At("TAIL")}
   )
   private void onExtractRenderState(T entity, S state, float partialTicks, CallbackInfo ci) {
      if (state instanceof EntityRenderStateAccessor accessor) {
         accessor.tgclient$setEntity(entity);
      }

      if (entity instanceof class_1657 player) {
         state.field_53337 = NametagIconModule.withPing(state.field_53337, player);
         if (NametagIconModule.shouldShowAboveHead()) {
            if (TgClientUserCache.getInstance().isTgClientUser(player.method_5667(), player.method_7334().name())) {
               if (state.field_53337 != null) {
                  class_2561 icon = class_2561.method_43470("\ue000").method_27696(FC_ICON_STYLE);
                  state.field_53337 = class_2561.method_43470("").method_10852(icon).method_27693(" ").method_10852(state.field_53337);
               }
            }
         }
      }
   }

   static {
      FC_ICON_STYLE = class_2583.field_24360.method_27704(new class_11719.class_11721(class_2960.method_60655("tgclient-hud", "icon")));
   }
}
