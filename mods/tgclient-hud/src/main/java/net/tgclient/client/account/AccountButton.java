package net.tgclient.client.account;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4185;

@Environment(EnvType.CLIENT)
final class AccountButton extends class_4185 {
   private final AccountScreenBase screen;

   AccountButton(AccountScreenBase screen, int x, int y, int width, int height, class_2561 label, class_4185.class_4241 action) {
      super(x, y, width, height, label, action, field_40754);
      this.screen = screen;
   }

   protected void method_75752(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      this.screen.paintButton(graphics, this, mouseX, mouseY);
   }
}
