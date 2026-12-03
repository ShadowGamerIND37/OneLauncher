package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import java.time.Instant;
import java.util.UUID;
import net.minecraft.class_2556;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_7417;
import net.minecraft.class_7471;
import net.minecraft.class_7594;
import net.minecraft.class_7595;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.ChatTweaks;
import pl.smpessentials.feature.NoChatReports;
import pl.smpessentials.module.Modules;

@Mixin({class_7594.class})
public abstract class ChatListenerMixin {
   @Shadow
   protected abstract boolean method_44738(UUID var1);

   @Inject(
      method = {"method_44732"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$trust(class_7471 message, class_2561 decorated, Instant time, CallbackInfoReturnable<class_7595> cir) {
      if (NoChatReports.on()) {
         if (this.method_44738(message.method_46292())) {
            cir.setReturnValue(class_7595.field_39780);
         } else {
            class_7595 level = class_7595.method_44742(message, decorated, time);
            if (level == class_7595.field_39782 && Modules.NCR_HIDE_INSECURE.value) {
               cir.setReturnValue(class_7595.field_39780);
            } else if (level == class_7595.field_39781 && Modules.NCR_HIDE_MODIFIED.value) {
               cir.setReturnValue(class_7595.field_39780);
            }

         }
      }
   }

   @Inject(
      method = {"method_44736"},
      at = {@At("HEAD")}
   )
   private void smpe$signingRequest(class_2561 message, boolean overlay, CallbackInfo ci) {
      class_7417 var5 = message.method_10851();
      if (var5 instanceof class_2588 translatable) {
         if (translatable.method_11022().equals("chat.disabled.missingProfileKey")) {
            NoChatReports.signingRequested();
         }
      }

   }

   @WrapMethod(
      method = {"method_44943"}
   )
   private boolean smpe$playerHead(class_2556.class_7602 bound, class_7471 chatMessage, class_2561 decorated, GameProfile sender, boolean onlyShowSecure, Instant time, Operation<Boolean> original) {
      return (Boolean)original.call(new Object[]{bound, chatMessage, ChatTweaks.withHead(sender, decorated), sender, onlyShowSecure, time});
   }
}
