package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.hud.ChatTimestamps;
import net.tgclient.hud.modules.impl.utility.AutoGG;
import net.minecraft.class_2561;
import net.minecraft.class_338;
import net.minecraft.class_5250;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Environment(EnvType.CLIENT)
@Mixin({class_338.class})
public class ChatHudMixin {
   @ModifyVariable(
      method = {"method_44811"},
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private class_2561 modifyMessage(class_2561 message) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         AutoGG autoGG = (AutoGG)mm.getModule(AutoGG.class);
         if (autoGG != null && autoGG.isEnabled()) {
            autoGG.onChatReceived(message.getString());
         }
      }

      ChatTimestamps timestamps = ChatTimestamps.getInstance();
      if (timestamps != null && timestamps.isEnabled()) {
         class_5250 timestampComponent = class_2561.method_43470(timestamps.getFormattedTimestamp());
         return timestampComponent.method_10852(message);
      } else {
         return message;
      }
   }
}
