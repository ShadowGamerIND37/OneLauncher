package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_2561;
import net.minecraft.class_303;
import net.minecraft.class_310;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.ChatTweaks;
import pl.smpessentials.feature.StackChat;
import pl.smpessentials.module.Modules;

@Mixin({class_338.class})
public abstract class ChatComponentMixin {
   @ModifyVariable(
      method = {"method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private class_2561 smpe$stack(class_2561 message) {
      return StackChat.compact(message);
   }

   @Inject(
      method = {"method_1808"},
      at = {@At("HEAD")}
   )
   private void smpe$clearStacks(boolean clearHistory, CallbackInfo ci) {
      StackChat.clear();
   }

   @Inject(
      method = {"method_1805(Lnet/minecraft/class_338$class_12233;IIZ)V"},
      at = {@At("HEAD")}
   )
   private void smpe$moveChat(class_338.class_12233 access, int screenHeight, int tickCount, boolean focused, CallbackInfo ci) {
      if (Modules.CHAT.moved()) {
         int screenWidth = class_310.method_1551().method_22683().method_4486();
         access.method_75811((pose) -> Modules.CHAT.transform(pose, screenWidth, screenHeight));
      }
   }

   @WrapOperation(
      method = {"method_44813"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_338;method_1815(Lnet/minecraft/class_303;)V"
)}
   )
   private void smpe$filter(class_338 chat, class_303 message, Operation<Void> original) {
      if (ChatTweaks.visible(message)) {
         original.call(new Object[]{chat, message});
      }

   }

   @Inject(
      method = {"method_1815"},
      at = {@At("HEAD")}
   )
   private void smpe$current(class_303 message, CallbackInfo ci) {
      ChatTweaks.adding = message;
   }

   @ModifyArg(
      method = {"method_1815"},
      at = {@At(
   value = "INVOKE",
   target = "Ljava/util/List;addFirst(Ljava/lang/Object;)V"
)},
      index = 0
   )
   private Object smpe$line(Object line) {
      if (ChatTweaks.adding != null) {
         ChatTweaks.PARENTS.put((class_303.class_7590)line, ChatTweaks.adding);
      }

      return line;
   }
}
