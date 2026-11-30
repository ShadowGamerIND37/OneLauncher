package net.tgclient.hud.modules.impl.hud;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ArrayListModule extends Module {
   private final ModeSetting sortMode = (ModeSetting)this.register(new ModeSetting("sort_mode", "Sort order", "length", new String[]{"length", "alphabetical"}));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public ArrayListModule() {
      super("ArrayList", "List of active modules", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame()) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         List<Module> enabledModules = this.displayedModules();
         if (this.sortMode.is("length")) {
            enabledModules.sort((a, b) -> mc.field_1772.method_1727(b.getDisplayName()) - mc.field_1772.method_1727(a.getDisplayName()));
         } else {
            enabledModules.sort(Comparator.comparing(Module::getDisplayName));
         }

         int offsetY = 0;
         int index = 0;
         int originX = x;
         int columnWidth = this.getHudWidth() / this.columns();
         if ((Boolean)this.background.getValue()) {
            this.drawHudPanel(graphics, x - 5, y - 4, this.getHudWidth(), this.getHudHeight());
         }

         for(Module module : enabledModules) {
            x = originX + index / this.hudListRows() * columnWidth;
            offsetY = index++ % this.hudListRows() * 17;
            String name = module.getDisplayName();
            graphics.method_51433(mc.field_1772, name, x, y + offsetY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      List<Module> enabledModules = this.displayedModules();
      int maxWidth = 0;

      for(Module module : enabledModules) {
         int width = mc.field_1772.method_1727(module.getDisplayName());
         if (width > maxWidth) {
            maxWidth = width;
         }
      }

      return (maxWidth + 16) * this.columns();
   }

   public int getHudHeight() {
      List<Module> enabledModules = this.displayedModules();
      return Math.max(1, Math.min(this.hudListRows(), enabledModules.size())) * 17;
   }

   private int columns() {
      return Math.max(1, (int)Math.ceil((double)this.displayedModules().size() / (double)this.hudListRows()));
   }

   private List<Module> displayedModules() {
      return (List)ModuleManager.getInstance().getModules().stream().filter((m) -> m != this).filter((m) -> this.isHudPreview() ? List.of("FPS", "ArmorHUD", "ServerInfo").contains(m.getName()) : m.isEnabled()).collect(Collectors.toList());
   }
}
