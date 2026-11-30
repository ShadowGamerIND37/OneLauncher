package net.tgclient.hud.modules.impl.render;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.layout.SidebarLayout;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_2561;
import net.minecraft.class_266;
import net.minecraft.class_268;
import net.minecraft.class_269;
import net.minecraft.class_332;
import net.minecraft.class_5481;
import net.minecraft.class_8646;
import net.minecraft.class_9011;
import net.minecraft.class_9022;
import net.minecraft.class_9025;

@Environment(EnvType.CLIENT)
public class ScoreboardMod extends Module {
   private int width = 120;
   private int height = 30;
   private class_2561 title;
   private class_2561[] names = new class_2561[0];
   private class_2561[] numbers = new class_2561[0];
   private final BooleanSetting hideScoreboard = (BooleanSetting)this.register(new BooleanSetting("hide_scoreboard", "Hide scoreboard completely", false));
   private final BooleanSetting preserveServerColors = (BooleanSetting)this.register(new BooleanSetting("preserve_server_colors", "Keep server title, team and score colors", true));
   private final ColorSetting titleColor = (ColorSetting)this.register(new ColorSetting("title_color", "Scoreboard title color", 255, 255, 255));
   private final ColorSetting numberColor = (ColorSetting)this.register(new ColorSetting("number_color", "Score number color", 255, 255, 255));
   private final BooleanSetting hideNumbers = (BooleanSetting)this.register(new BooleanSetting("hide_numbers", "Hide score numbers", false));
   private final BooleanSetting customBackground = (BooleanSetting)this.register(new BooleanSetting("custom_background", "Use custom background color", false));
   private final ColorSetting backgroundColor = (ColorSetting)this.register(new ColorSetting("background_color", "Background color", 0, 0, 0));
   private final NumberSetting backgroundOpacity = (NumberSetting)this.register(new NumberSetting("background_opacity", "Background opacity", (double)64.0F, (double)0.0F, (double)255.0F, (double)1.0F));

   private class_266 currentObjective() {
      if (mc.field_1687 != null && mc.field_1724 != null && !this.isHudPreviewPanel()) {
         class_269 board = mc.field_1687.method_8428();
         class_268 team = mc.field_1724.method_5781();
         class_8646 slot = team == null ? null : class_8646.method_52622(team.method_1202());
         class_266 objective = slot == null ? null : board.method_1189(slot);
         return objective == null ? board.method_1189(class_8646.field_45157) : objective;
      } else {
         return null;
      }
   }

   private boolean samplePreview() {
      if (!this.isHudPreview()) {
         return false;
      } else {
         class_266 objective = this.currentObjective();
         if (objective == null) {
            return true;
         } else {
            this.readScoreboard(objective);
            return false;
         }
      }
   }

   public boolean isHudVisible() {
      return true;
   }

   public int getHudWidth() {
      return this.samplePreview() ? Math.max(mc.field_1772.method_1727("TgClient"), mc.field_1772.method_1727("Player") + (this.shouldHideNumbers() ? 0 : mc.field_1772.method_1727("42: "))) + 4 : this.width;
   }

   public int getHudHeight() {
      return this.samplePreview() ? 37 : this.height;
   }

   public float getHudScale() {
      if (this.isHudPreviewPanel()) {
         return super.getHudScale();
      } else {
         return this.usesDefaultHudScale() && this.hasViewport() ? DisplaySpace.nativeTextCompensationScale() : this.getStoredHudScale();
      }
   }

   protected int[] defaultPoint() {
      return SidebarLayout.position(mc.method_22683().method_4486(), mc.method_22683().method_4502(), this.getHudWidth(), this.getHudHeight(), DisplaySpace.nativeTextCompensationScale(), this.getHudScale());
   }

   public void renderScoreboard(class_332 graphics, class_266 objective) {
      if (!this.isHudPreview() && !this.shouldHideScoreboard()) {
         this.readScoreboard(objective);
         DisplaySpace.push(graphics);
         this.renderRows(graphics, this.title, this.names, this.numbers);
         DisplaySpace.pop(graphics);
      }
   }

   private void readScoreboard(class_266 objective) {
      this.title = objective.method_1114();
      class_269 board = objective.method_1117();
      List<class_9011> entries = board.method_1184(objective).stream().filter((e) -> !e.method_55385()).sorted(Comparator.comparingInt(class_9011::comp_2128).reversed().thenComparing(class_9011::comp_2127, String.CASE_INSENSITIVE_ORDER)).limit(15L).toList();
      class_9022 format = objective.method_55380(class_9025.field_47567);
      this.names = new class_2561[entries.size()];
      this.numbers = new class_2561[entries.size()];
      this.width = mc.field_1772.method_27525(objective.method_1114()) + 4;

      for(int i = 0; i < entries.size(); ++i) {
         class_9011 entry = (class_9011)entries.get(i);
         this.names[i] = class_268.method_1142(board.method_1164(entry.comp_2127()), entry.method_55387());
         this.numbers[i] = this.shouldHideNumbers() ? class_2561.method_43473() : entry.method_55386(format);
         int numberWidth = mc.field_1772.method_27525(this.numbers[i]);
         this.width = Math.max(this.width, mc.field_1772.method_27525(this.names[i]) + (numberWidth == 0 ? 0 : numberWidth + mc.field_1772.method_1727(": ")) + 4);
      }

      this.height = entries.size() * 9 + 10;
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() && !this.shouldHideScoreboard()) {
         if (!this.samplePreview()) {
            this.renderRows(graphics, this.title, this.names, this.numbers);
         } else {
            class_2561[] names = new class_2561[]{class_2561.method_43470("Player"), class_2561.method_43470("Wins"), class_2561.method_43470("Coins")};
            class_2561[] numbers = new class_2561[]{class_2561.method_43470("42"), class_2561.method_43470("12"), class_2561.method_43470("64")};
            if (this.shouldHideNumbers()) {
               Arrays.fill(numbers, class_2561.method_43473());
            }

            this.renderRows(graphics, class_2561.method_43470("TgClient"), names, numbers);
         }
      }
   }

   private void renderRows(class_332 graphics, class_2561 title, class_2561[] names, class_2561[] numbers) {
      int width = this.getHudWidth();
      int height = this.getHudHeight();
      float scale = this.getHudScale();
      graphics.method_51448().pushMatrix();
      float[] origin = !this.isHudPreview() && this.usesDefaultHudPosition() ? SidebarLayout.origin(mc.method_22683().method_4486(), mc.method_22683().method_4502(), width, height, DisplaySpace.nativeTextCompensationScale(), scale) : new float[]{(float)this.getHudX(), (float)this.getHudY()};
      graphics.method_51448().translate(origin[0], origin[1]);
      graphics.method_51448().scale(scale, scale);
      if ((Boolean)this.getHudAppearance().background.getValue()) {
         graphics.method_25294(0, 0, width, 9, this.hasCustomBackground() ? this.getBackgroundColor() : mc.field_1690.method_19345(0.4F));
         graphics.method_25294(0, 9, width, height, this.hasCustomBackground() ? this.getBackgroundColor() : mc.field_1690.method_19345(0.3F));
      }

      graphics.method_51430(mc.field_1772, this.styledText(title, this.titleColor.getRGB()), 2 + (width - 4) / 2 - mc.field_1772.method_27525(title) / 2, 1, -1, this.getHudAppearance().shadow());

      for(int i = 0; i < names.length; ++i) {
         graphics.method_51430(mc.field_1772, this.styledText(names[i], this.getHudAppearance().textColor()), 2, i * 9 + 10, -1, this.getHudAppearance().shadow());
         graphics.method_51430(mc.field_1772, this.styledText(numbers[i], this.numberColor.getRGB()), width - mc.field_1772.method_27525(numbers[i]), i * 9 + 10, -1, this.getHudAppearance().shadow());
      }

      graphics.method_51448().popMatrix();
   }

   public ScoreboardMod() {
      super("ScoreboardMod", "Customize the scoreboard appearance", Category.RENDER);
      this.hideNumbers.visibleWhen(() -> !this.hideScoreboard.isEnabled());
      this.customBackground.visibleWhen(() -> !this.hideScoreboard.isEnabled());
      NumberSetting var10000 = this.backgroundOpacity;
      BooleanSetting var10001 = this.customBackground;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      ColorSetting var1 = this.backgroundColor;
      var10001 = this.customBackground;
      Objects.requireNonNull(var10001);
      var1.visibleWhen(var10001::isEnabled);
      this.titleColor.visibleWhen(() -> !(Boolean)this.hideScoreboard.getValue() && !(Boolean)this.preserveServerColors.getValue());
      this.numberColor.visibleWhen(() -> !(Boolean)this.hideScoreboard.getValue() && !(Boolean)this.hideNumbers.getValue() && !(Boolean)this.preserveServerColors.getValue());
      this.setEnabled(true);
   }

   public boolean shouldHideScoreboard() {
      return this.hideScoreboard.isEnabled();
   }

   public boolean shouldHideNumbers() {
      return this.hideNumbers.isEnabled();
   }

   private class_5481 styledText(class_2561 text, int color) {
      return (Boolean)this.preserveServerColors.getValue() ? text.method_30937() : TgClientUI.hudTextColor(text.method_30937(), color);
   }

   public boolean hasCustomBackground() {
      return this.customBackground.isEnabled();
   }

   public int getBackgroundColor() {
      int alpha = this.backgroundOpacity.getIntValue();
      return alpha << 24 | this.backgroundColor.getRGB() & 16777215;
   }
}
