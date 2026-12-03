package pl.smpessentials.mixin;

import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_408;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.ChatTweaks;
import pl.smpessentials.feature.NoChatReports;
import pl.smpessentials.module.Modules;

@Mixin({class_408.class})
public abstract class ChatScreenMixin extends class_437 {
   @Unique
   private class_342 smpe$search;

   protected ChatScreenMixin(class_2561 title) {
      super(title);
   }

   @Inject(
      method = {"method_44056"},
      at = {@At("HEAD")}
   )
   private void smpe$rememberMessage(String message, boolean addToHistory, CallbackInfo ci) {
      NoChatReports.lastMessage = message;
   }

   @Inject(
      method = {"method_25426"},
      at = {@At("TAIL")}
   )
   private void smpe$addSearch(CallbackInfo ci) {
      this.smpe$search = null;
      if (Modules.CHAT.enabled && Modules.CHAT.search.value) {
         int searchX = 4;
         int searchY = this.field_22790 - 28;
         int searchWidth = Math.min(Modules.CHAT.width(false) - 8, this.field_22789 - 8);
         if (Modules.CHAT.moved()) {
            searchX = Modules.CHAT.left(this.field_22789, false) + 2;
            searchY = Math.min(this.field_22790 - 28, Modules.CHAT.top(this.field_22790, false) + Modules.CHAT.scaledHeight(false) + 2);
            searchWidth = Math.min(Modules.CHAT.scaledWidth(false) - 4, this.field_22789 - searchX - 4);
         }

         this.smpe$search = new class_342(this.field_22793, searchX, searchY, Math.max(60, searchWidth), 12, class_2561.method_43470("Search chat"));
         this.smpe$search.method_47404(class_2561.method_43470("Search chat..."));
         this.smpe$search.method_1880(64);
         this.smpe$search.method_1852(ChatTweaks.query);
         this.smpe$search.method_1863(ChatTweaks::setSearch);
         this.method_37063(this.smpe$search);
      }
   }

   @Inject(
      method = {"method_25432"},
      at = {@At("TAIL")}
   )
   private void smpe$clearSearch(CallbackInfo ci) {
      if (!ChatTweaks.query.isEmpty()) {
         ChatTweaks.setSearch("");
      }

   }

   @Inject(
      method = {"method_25394"},
      at = {@At("TAIL")}
   )
   private void smpe$copyButton(class_332 graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      ChatTweaks.renderCopy(graphics, mouseX, mouseY);
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$copyClick(class_11909 event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
      if (ChatTweaks.clickCopy(event.comp_4798(), event.comp_4799())) {
         cir.setReturnValue(true);
      }

   }
}
