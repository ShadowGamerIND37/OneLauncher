package net.tgclient.hud.modules.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.GameplayInput;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;

@Environment(EnvType.CLIENT)
public class ToggleSneak extends Module {
   private boolean sneakToggled = false;
   private boolean wasKeyPressed = false;

   public ToggleSneak() {
      super("ToggleSneak", "Press sneak once to toggle sneaking on/off - great for building!", Category.PLAYER);
   }

   protected void onEnable() {
      this.sneakToggled = false;
      this.wasKeyPressed = false;
   }

   public void onTick() {
      if (!GameplayInput.eligible()) {
         this.onInputSuppressed();
      } else if (this.isInGame() && mc.field_1724 != null) {
         int sneakKey = mc.field_1690.field_1832.method_1429().method_1444();
         boolean isKeyPressed = GameplayInput.isKeyDown(sneakKey);
         if (isKeyPressed && !this.wasKeyPressed) {
            this.sneakToggled = !this.sneakToggled;
         }

         this.wasKeyPressed = isKeyPressed;
         if (this.sneakToggled) {
            mc.field_1690.field_1832.method_23481(true);
         }

      }
   }

   public void onInputSuppressed() {
      this.wasKeyPressed = false;
      this.onDisable();
   }

   protected void onDisable() {
      this.sneakToggled = false;
      if (mc.field_1690 != null) {
         mc.field_1690.field_1832.method_23481(false);
      }

   }

   public boolean isSneakToggled() {
      return this.sneakToggled;
   }
}
