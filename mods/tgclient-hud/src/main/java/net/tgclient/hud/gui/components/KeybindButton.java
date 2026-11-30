package net.tgclient.hud.gui.components;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.render.AnimationUtils;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3675.class_307;

@Environment(EnvType.CLIENT)
public class KeybindButton extends UIComponent {
   private final String label;
   private int keyCode;
   private int modifiers;
   private final BiConsumer<Integer, Integer> onChangeWithMods;
   private boolean listening;
   private float hoverProgress;
   private float pulseProgress;
   private long lastUpdate;

   public KeybindButton(int x, int y, int width, int height, String label, int keyCode, Consumer<Integer> onChange) {
      this(x, y, width, height, label, keyCode, 0, (k, m) -> onChange.accept(k));
   }

   public KeybindButton(int x, int y, int width, int height, String label, int keyCode, int modifiers, BiConsumer<Integer, Integer> onChange) {
      super(x, y, width, height);
      this.listening = false;
      this.lastUpdate = System.currentTimeMillis();
      this.label = label;
      this.keyCode = keyCode;
      this.modifiers = modifiers;
      this.onChangeWithMods = onChange;
   }

   public void render(class_332 graphics, int mouseX, int mouseY, float delta) {
      this.hovered = this.isHovered((double)mouseX, (double)mouseY);
      long now = System.currentTimeMillis();
      float dt = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      this.hoverProgress = AnimationUtils.smoothDelta(this.hoverProgress, this.hovered ? 1.0F : 0.0F, 0.4F, dt * 60.0F);
      if (this.listening) {
         this.pulseProgress = (float)(Math.sin((double)now / (double)200.0F) * (double)0.5F + (double)0.5F);
      } else {
         this.pulseProgress = AnimationUtils.smoothDelta(this.pulseProgress, 0.0F, 0.5F, dt * 60.0F);
      }

      class_310 mc = class_310.method_1551();
      if (this.hoverProgress > 0.01F && !this.listening) {
         int bgAlpha = (int)(15.0F * this.hoverProgress);
         TgClientUI.squareRect(graphics, this.x, this.y, this.width, this.height, 4, TgClientUI.withAlpha(-265935322, bgAlpha));
      }

      String displayLabel = this.fitText(mc, Theme.formatSettingName(this.label), this.width / 2 - 24);
      int labelColor = TgClientUI.blend(-7303024, -723724, this.hoverProgress);
      this.drawUiText(graphics, mc, displayLabel, this.x + 12, this.centeredTextY(mc, this.y, this.height), labelColor);
      int btnWidth = Math.min(this.width / 2, 180);
      int btnX = this.x + this.width - btnWidth - 12;
      int btnY = this.y + 2;
      int btnHeight = this.height - 4;
      TgClientUI.button(graphics, btnX, btnY, btnWidth, btnHeight, this.listening, this.hovered);
      if (this.listening) {
         int glowAlpha = (int)(40.0F * this.pulseProgress);
         graphics.method_25294(btnX - 2, btnY - 2, btnX + btnWidth + 2, btnY, TgClientUI.withAlpha(-11633665, glowAlpha));
         graphics.method_25294(btnX - 2, btnY + btnHeight, btnX + btnWidth + 2, btnY + btnHeight + 2, TgClientUI.withAlpha(-11633665, glowAlpha));
      }

      int textColor;
      String keyText;
      if (this.listening) {
         keyText = "Press Key...";
         textColor = -723724;
      } else if (this.keyCode == 0) {
         keyText = "Not Set";
         textColor = -9934744;
      } else {
         keyText = this.getKeyName();
         textColor = -11633665;
      }

      keyText = this.fitText(mc, keyText, btnWidth - 12);
      int textX = btnX + (btnWidth - this.uiTextWidth(mc, keyText)) / 2;
      this.drawUiText(graphics, mc, keyText, textX, this.centeredTextY(mc, btnY, btnHeight), textColor);
   }

   public boolean mouseClicked(class_11909 event, boolean bl) {
      if (super.mouseClicked(event, bl)) {
         if (event.method_74245() == 0) {
            this.listening = true;
         } else if (event.method_74245() == 1) {
            this.keyCode = 0;
            this.modifiers = 0;
            this.listening = false;
            this.notifyChange();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(class_11908 event) {
      if (!this.listening) {
         return false;
      } else {
         int keyCode = event.comp_4795();
         int mods = event.comp_4797();
         if (keyCode == 256) {
            this.listening = false;
         } else {
            if (keyCode == 340 || keyCode == 344 || keyCode == 341 || keyCode == 345 || keyCode == 342 || keyCode == 346) {
               return true;
            }

            this.keyCode = keyCode;
            this.modifiers = 0;
            if ((mods & 1) != 0) {
               this.modifiers |= 1;
            }

            if ((mods & 2) != 0) {
               this.modifiers |= 2;
            }

            if ((mods & 4) != 0) {
               this.modifiers |= 4;
            }

            this.listening = false;
            this.notifyChange();
         }

         return true;
      }
   }

   private void notifyChange() {
      if (this.onChangeWithMods != null) {
         this.onChangeWithMods.accept(this.keyCode, this.modifiers);
      }

   }

   private String getKeyName() {
      if (this.keyCode == 0) {
         return "None";
      } else {
         StringBuilder name = new StringBuilder();
         if ((this.modifiers & 2) != 0) {
            name.append("Ctrl+");
         }

         if ((this.modifiers & 4) != 0) {
            name.append("Alt+");
         }

         if ((this.modifiers & 1) != 0) {
            name.append("Shift+");
         }

         try {
            String keyName = class_307.field_1668.method_1447(this.keyCode).method_27445().getString();
            if (keyName.length() > 6 && name.length() > 0) {
               keyName = keyName.substring(0, 4) + "..";
            } else if (keyName.length() > 10) {
               keyName = keyName.substring(0, 8) + "..";
            }

            name.append(keyName);
         } catch (Exception var3) {
            name.append("Key").append(this.keyCode);
         }

         return name.toString();
      }
   }

   public boolean isListening() {
      return this.listening;
   }

   public void closeOverlay() {
      this.listening = false;
   }
}
