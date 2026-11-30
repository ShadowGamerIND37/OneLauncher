package net.tgclient.client.reconnect.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.reconnect.ReconnectTarget;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_412;
import net.minecraft.class_4185;
import net.minecraft.class_419;
import net.minecraft.class_437;
import net.minecraft.class_8021;
import net.minecraft.class_8667;
import net.minecraft.class_9112;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Environment(EnvType.CLIENT)
@Mixin({class_419.class})
public class ReconnectDisconnectedMixin {
   @Shadow
   @Final
   private class_437 field_2456;

   @ModifyArg(
      method = {"method_25426"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_8667;method_52736(Lnet/minecraft/class_8021;)Lnet/minecraft/class_8021;",
   ordinal = 2
),
      index = 0
   )
   private class_8021 tgclient$addReconnect(class_8021 original) {
      ReconnectTarget target = ReconnectTarget.current();
      class_310 client = class_310.method_1551();
      if (target != null && client.method_29043() && original instanceof class_4185 back) {
         class_8667 row = class_8667.method_52741().method_52735(4);
         row.method_52736(class_4185.method_46430(class_2561.method_43471("tgclient.reconnect"), (button) -> {
            button.field_22763 = false;
            class_412.method_36877(this.field_2456, client, target.address(), target.data(), false, (class_9112)null);
         }).method_46437(back.method_25368(), back.method_25364()).method_46431());
         row.method_52736(back);
         return row;
      } else {
         return original;
      }
   }
}
