package net.tgclient.client.account;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.layout.MultiplayerHeader;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public final class MultiplayerAccountButton extends class_4185 {
   public MultiplayerAccountButton(class_437 parent) {
      super(MultiplayerHeader.buttonX(parent.field_22789), 6, 64, 20, class_2561.method_43470("Accounts"), (button) -> AccountSwitcher.open(parent), field_40754);
   }

   protected void method_75752(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      TgClientUI.button(graphics, this.method_46426(), this.method_46427(), this.method_25368(), this.method_25364(), false, this.method_25367());
      class_327 font = class_310.method_1551().field_1772;
      class_2561 var10002 = this.method_25369();
      int var10003 = this.method_46426() + (this.method_25368() - font.method_27525(this.method_25369())) / 2;
      int var10004 = this.method_46427();
      int var10005 = this.method_25364();
      Objects.requireNonNull(font);
      graphics.method_51439(font, var10002, var10003, var10004 + (var10005 - 9) / 2, -1, false);
   }
}
