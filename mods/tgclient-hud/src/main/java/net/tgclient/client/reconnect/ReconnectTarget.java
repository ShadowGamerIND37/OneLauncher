package net.tgclient.client.reconnect;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_639;
import net.minecraft.class_642;

@Environment(EnvType.CLIENT)
public record ReconnectTarget(class_639 address, class_642 data) {
   private static ReconnectTarget current;

   public static ReconnectTarget current() {
      return current;
   }

   public static void remember(class_639 address, class_642 data) {
      current = data != null && !data.method_52811() && address != null && !address.method_2952().isBlank() ? new ReconnectTarget(address, data) : null;
   }

   public static void clear() {
      current = null;
   }
}
