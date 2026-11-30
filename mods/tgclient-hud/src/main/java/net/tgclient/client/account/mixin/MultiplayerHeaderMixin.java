package net.tgclient.client.account.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.account.MultiplayerAccountButton;
import net.tgclient.hud.layout.MultiplayerHeader;
import net.minecraft.class_2561;
import net.minecraft.class_364;
import net.minecraft.class_437;
import net.minecraft.class_500;
import net.minecraft.class_7842;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_500.class})
public abstract class MultiplayerHeaderMixin extends class_437 {
   protected MultiplayerHeaderMixin(class_2561 title) {
      super(title);
   }

   @Inject(
      method = {"method_48640"},
      at = {@At("TAIL")}
   )
   private void tgclient$header(CallbackInfo ci) {
      for(class_364 child : this.method_25396()) {
         if (child instanceof MultiplayerAccountButton button) {
            button.method_48229(MultiplayerHeader.buttonX(this.field_22789), 6);
         } else if (child instanceof class_7842 label) {
            if (label.method_46427() < 33) {
               class_2561 text = class_2561.method_43470(this.field_22793.method_27523(this.method_25440().getString(), MultiplayerHeader.titleWidth(this.field_22789)));
               int textWidth = this.field_22793.method_27525(text);
               label.method_25355(text);
               label.method_25358(textWidth);
               label.method_48229(MultiplayerHeader.titleCenter(this.field_22789, textWidth) - textWidth / 2, 12);
            }
         }
      }

   }
}
