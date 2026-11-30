package net.tgclient.hud.modules.impl.utility;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.GameplayInput;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.KeybindSetting;
import net.tgclient.hud.modules.settings.TextSetting;

@Environment(EnvType.CLIENT)
public class AutoText extends Module {
   private final TextSetting text1 = (TextSetting)this.register(new TextSetting("message_1", "First quick message", "GG!"));
   private final TextSetting text2 = (TextSetting)this.register(new TextSetting("message_2", "Second quick message", "/home"));
   private final TextSetting text3 = (TextSetting)this.register(new TextSetting("message_3", "Third quick message", "Nice shot!"));
   private final KeybindSetting key1 = (KeybindSetting)this.register(new KeybindSetting("key_1", "Key for message 1", 321));
   private final KeybindSetting key2 = (KeybindSetting)this.register(new KeybindSetting("key_2", "Key for message 2", 322));
   private final KeybindSetting key3 = (KeybindSetting)this.register(new KeybindSetting("key_3", "Key for message 3", 323));
   private boolean[] keyWasPressed = new boolean[3];

   public AutoText() {
      super("AutoText", "Send predefined messages quickly with keybinds (Numpad 1-3 by default)", Category.UTILITY);
   }

   protected void onEnable() {
      this.keyWasPressed = new boolean[3];
   }

   public void onInputSuppressed() {
      Arrays.fill(this.keyWasPressed, false);
   }

   public void onTick() {
      if (this.isInGame() && mc.field_1755 == null) {
         if ((Integer)this.key1.getValue() != 0) {
            boolean pressed = GameplayInput.isKeyDown((Integer)this.key1.getValue());
            if (pressed && !this.keyWasPressed[0]) {
               this.sendText((String)this.text1.getValue());
            }

            this.keyWasPressed[0] = pressed;
         }

         if ((Integer)this.key2.getValue() != 0) {
            boolean pressed = GameplayInput.isKeyDown((Integer)this.key2.getValue());
            if (pressed && !this.keyWasPressed[1]) {
               this.sendText((String)this.text2.getValue());
            }

            this.keyWasPressed[1] = pressed;
         }

         if ((Integer)this.key3.getValue() != 0) {
            boolean pressed = GameplayInput.isKeyDown((Integer)this.key3.getValue());
            if (pressed && !this.keyWasPressed[2]) {
               this.sendText((String)this.text3.getValue());
            }

            this.keyWasPressed[2] = pressed;
         }

      }
   }

   private void sendText(String text) {
      if (text != null && !text.isEmpty()) {
         if (mc.method_1562() != null) {
            if (text.startsWith("/")) {
               mc.method_1562().method_45730(text.substring(1));
            } else {
               mc.method_1562().method_45729(text);
            }
         }

      }
   }
}
