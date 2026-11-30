package net.tgclient.hud.gui.widgets;

import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.render.AnimationUtils;
import net.minecraft.class_10799;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ModuleCard {
   private static final int BUTTON_H = 43;
   private static final int GEAR_SIZE = 43;
   private static final int GAP = 14;
   private static final int SIDE_PAD = 17;
   private static final int BOTTOM_PAD = 17;
   private static final float MATERIAL_SYMBOL_Y_OFFSET = 2.5F;
   public static final int CARD_HEIGHT = 186;
   public static final int CARD_WIDTH = 232;
   private final Module module;
   private int x;
   private int y;
   private int width;
   private int height;
   private final Consumer<Module> onToggle;
   private final Consumer<Module> onSettings;
   private float hoverProgress;
   private boolean settingsHovered;
   private long lastUpdate = System.currentTimeMillis();

   public ModuleCard(Module module, int x, int y, int width, int height, Consumer<Module> onToggle, Consumer<Module> onSettings) {
      this.module = module;
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
      this.onToggle = onToggle;
      this.onSettings = onSettings;
   }

   public void render(class_332 graphics, int mouseX, int mouseY) {
      class_310 mc = class_310.method_1551();
      boolean hovered = this.contains((double)mouseX, (double)mouseY);
      long now = System.currentTimeMillis();
      float delta = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      this.hoverProgress = AnimationUtils.smoothDelta(this.hoverProgress, hovered ? 1.0F : 0.0F, 0.28F, delta * 60.0F);
      int cardColor = TgClientUI.blend(-652863978, -434233826, this.hoverProgress);
      graphics.method_25294(this.x, this.y, this.x + this.width, this.y + this.height, cardColor);
      TgClientUI.outline(graphics, this.x, this.y, this.width, this.height, TgClientUI.blend(-13421773, 1717331565, this.hoverProgress));
      if (this.module.isEnabled()) {
         graphics.method_25294(this.x + 1, this.y + 1, this.x + this.width - 1, this.y + 3, TgClientUI.withAlpha(-11633665, 210));
      }

      this.drawTitle(graphics, mc);
      this.drawIcon(graphics);
      this.drawActions(graphics, mc, mouseX, mouseY);
   }

   private void drawTitle(class_332 graphics, class_310 mc) {
      String name = this.module.getDisplayName();
      int titleX = this.x + 17;
      int titleY = this.y + 15;
      int maxTitleWidth = this.width - 34;
      float titleScale = TgClientFonts.titleScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)titleX, (float)titleY);
      graphics.method_51448().scale(titleScale, titleScale);
      graphics.method_51448().translate((float)(-titleX), (float)(-titleY));
      graphics.method_51439(mc.field_1772, TgClientFonts.title(this.fit(mc, name, Math.round((float)maxTitleWidth / titleScale))), titleX, titleY, this.module.isEnabled() ? -723724 : -4671304, false);
      graphics.method_51448().popMatrix();
   }

   private void drawIcon(class_332 graphics) {
      int iconSize = Math.min(60, Math.max(44, this.width / 5));
      int iconX = this.x + this.width / 2 - iconSize / 2;
      int iconY = this.y + 39;
      graphics.method_25291(class_10799.field_56883, TgClientUI.icon(this.module), iconX, iconY, 0.0F, 0.0F, iconSize, iconSize, iconSize, iconSize, TgClientUI.withAlpha(-1, this.module.isEnabled() ? 245 : 145));
   }

   private void drawActions(class_332 graphics, class_310 mc, int mouseX, int mouseY) {
      int actionY = this.y + this.height - 17 - 43;
      int gearX = this.x + 17;
      int toggleX = gearX + 43 + 14;
      int toggleW = this.width - 34 - 43 - 14;
      int gearCenterY = actionY + 0;
      this.settingsHovered = mouseX >= gearX && mouseX <= gearX + 43 && mouseY >= gearCenterY && mouseY <= gearCenterY + 43;
      TgClientUI.squareRect(graphics, gearX, gearCenterY, 43, 43, 4, this.settingsHovered ? -265935322 : -434760170);
      this.drawCenteredMaterialSymbol(graphics, mc, "\ue8b8", gearX + 21, gearCenterY + 21 + 2, 1.7F, this.settingsHovered ? -723724 : -7303024);
      boolean toggleHovered = mouseX >= toggleX && mouseX <= toggleX + toggleW && mouseY >= actionY && mouseY <= actionY + 43;
      int toggleColor;
      if (this.module.isEnabled()) {
         toggleColor = toggleHovered ? -15243738 : -15511009;
      } else {
         toggleColor = toggleHovered ? -265935322 : -434760170;
      }

      TgClientUI.squareRect(graphics, toggleX, actionY, toggleW, 43, 4, toggleColor);
      String label = this.module.isEnabled() ? "Enabled" : "Disabled";
      this.drawCenteredComponent(graphics, mc, TgClientFonts.body(label), toggleX + toggleW / 2, actionY + 21, TgClientFonts.bodyScale(), this.module.isEnabled() ? -8658034 : -4671304);
   }

   private void drawCenteredComponent(class_332 graphics, class_310 mc, class_2561 text, int centerX, int centerY, float scale, int color) {
      float textX = (float)centerX - (float)mc.field_1772.method_27525(text) * scale / 2.0F;
      float var10000 = (float)centerY;
      Objects.requireNonNull(mc.field_1772);
      float textY = var10000 - 9.0F * scale / 2.0F;
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate(textX, textY);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate(-textX, -textY);
      graphics.method_51439(mc.field_1772, text, Math.round(textX), Math.round(textY), color, false);
      graphics.method_51448().popMatrix();
   }

   private void drawCenteredMaterialSymbol(class_332 graphics, class_310 mc, String symbol, int centerX, int centerY, float scale, int color) {
      int correctedCenterY = centerY + Math.round(2.5F * scale);
      this.drawCenteredComponent(graphics, mc, TgClientFonts.filledMaterialSymbol(symbol), centerX, correctedCenterY, scale, color);
   }

   private boolean contains(double mouseX, double mouseY) {
      return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.height);
   }

   private String fit(class_310 mc, String text, int maxWidth) {
      if (mc.field_1772.method_27525(TgClientFonts.title(text)) <= maxWidth) {
         return text;
      } else {
         String result;
         for(result = text; result.length() > 1 && mc.field_1772.method_27525(TgClientFonts.title(result + "...")) > maxWidth; result = result.substring(0, result.length() - 1)) {
         }

         return result + "...";
      }
   }

   private String getKeyName(int keyCode) {
      String var10000;
      switch (keyCode) {
         case 32 -> var10000 = "SPACE";
         case 256 -> var10000 = "ESC";
         case 257 -> var10000 = "ENTER";
         case 258 -> var10000 = "TAB";
         case 259 -> var10000 = "BACK";
         default -> var10000 = keyCode >= 65 && keyCode <= 90 ? String.valueOf((char)keyCode) : (keyCode >= 48 && keyCode <= 57 ? String.valueOf((char)keyCode) : (keyCode >= 290 && keyCode <= 301 ? "F" + (keyCode - 289) : "KEY" + keyCode));
      }

      return var10000;
   }

   public boolean mouseClicked(class_11909 event, boolean bl) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      if (!this.contains(mouseX, mouseY)) {
         return false;
      } else if (event.method_74245() == 0 && this.settingsHovered && this.onSettings != null) {
         this.onSettings.accept(this.module);
         return true;
      } else if (event.method_74245() == 0 && this.module.isHotkeyOnly() && this.module.getKeyBinding() == 0 && this.onSettings != null) {
         this.onSettings.accept(this.module);
         return true;
      } else if (event.method_74245() == 0 && this.onToggle != null) {
         this.onToggle.accept(this.module);
         return true;
      } else {
         return true;
      }
   }

   public void setY(int y) {
      this.y = y;
   }

   public void setX(int x) {
      this.x = x;
   }

   public void setSize(int width, int height) {
      this.width = width;
      this.height = height;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public int getY() {
      return this.y;
   }

   public Module getModule() {
      return this.module;
   }

   public boolean matchesSearch(String query) {
      if (query != null && !query.isEmpty()) {
         String lowerQuery = query.toLowerCase(Locale.ROOT);
         String lowerDisplayName = this.module.getDisplayName().toLowerCase(Locale.ROOT);
         return lowerDisplayName.contains(lowerQuery);
      } else {
         return true;
      }
   }
}
