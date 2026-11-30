package net.tgclient.hud.gui.widgets;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.render.AnimationUtils;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class CategoryButton {
   private final Category category;
   private int x;
   private int y;
   private final int width;
   private final int height;
   private boolean selected;
   private final Consumer<Category> onClick;
   private float hoverProgress;
   private float selectProgress;
   private long lastUpdate = System.currentTimeMillis();

   public CategoryButton(Category category, int x, int y, int width, int height, Consumer<Category> onClick) {
      this.category = category;
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
      this.onClick = onClick;
   }

   public void render(class_332 graphics, int mouseX, int mouseY) {
      class_310 mc = class_310.method_1551();
      boolean hovered = mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
      long now = System.currentTimeMillis();
      float delta = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      this.hoverProgress = AnimationUtils.smoothDelta(this.hoverProgress, hovered ? 1.0F : 0.0F, 0.3F, delta * 60.0F);
      this.selectProgress = AnimationUtils.smoothDelta(this.selectProgress, this.selected ? 1.0F : 0.0F, 0.25F, delta * 60.0F);
      TgClientUI.button(graphics, this.x, this.y, this.width, this.height, this.selected, hovered);
      String icon = this.category.getIcon();
      int iconX = this.x + 8;
      int iconY = this.y + (this.height - 8) / 2;
      int iconColor = this.selected ? -723724 : -7303024;
      graphics.method_51433(mc.field_1772, icon, iconX, iconY, iconColor, false);
      String name = this.category.getDisplayName();
      int textX = this.x + 24;
      int textY = this.y + (this.height - 8) / 2;
      int textColor = this.selected ? -723724 : TgClientUI.blend(-7303024, -723724, this.hoverProgress);
      graphics.method_51433(mc.field_1772, name, textX, textY, textColor, this.selected);
   }

   public boolean mouseClicked(class_11909 event, boolean bl) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      if (event.method_74245() == 0 && mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.height)) {
         if (this.onClick != null) {
            this.onClick.accept(this.category);
         }

         return true;
      } else {
         return false;
      }
   }

   public Category getCategory() {
      return this.category;
   }

   public boolean isSelected() {
      return this.selected;
   }

   public void setSelected(boolean selected) {
      this.selected = selected;
   }

   public int getY() {
      return this.y;
   }

   public void setY(int y) {
      this.y = y;
   }
}
