package pl.smpessentials.module;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;

public class Module {
   public final String id;
   public final String name;
   public final String description;
   public final boolean defaultEnabled;
   public final List<Setting> settings = new ArrayList();
   public boolean enabled;
   public class_1792 iconItem;
   public class_1799 icon;
   public class_2960 iconSprite;
   public int badge;
   public boolean menu;

   public Module(String id, String name, String description, boolean enabled) {
      this.id = id;
      this.name = name;
      this.description = description;
      this.defaultEnabled = enabled;
      this.enabled = enabled;
   }

   public Setting.BoolSetting bool(String id, String name, boolean value) {
      Setting.BoolSetting setting = new Setting.BoolSetting(id, name, value);
      this.settings.add(setting);
      return setting;
   }

   public Setting.NumberSetting number(String id, String name, double min, double max, double step, double value, String suffix) {
      Setting.NumberSetting setting = new Setting.NumberSetting(id, name, min, max, step, value, suffix);
      this.settings.add(setting);
      return setting;
   }

   public Setting.ColorSetting color(String id, String name, int value) {
      Setting.ColorSetting setting = new Setting.ColorSetting(id, name, value);
      this.settings.add(setting);
      return setting;
   }

   public Setting.TextSetting text(String id, String name, String value, String hint) {
      Setting.TextSetting setting = new Setting.TextSetting(id, name, value, hint);
      this.settings.add(setting);
      return setting;
   }

   public Setting.KeySetting key(String id, String name, Supplier<class_304> mapping) {
      Setting.KeySetting setting = new Setting.KeySetting(id, name, mapping);
      this.settings.add(setting);
      return setting;
   }

   public Setting.ModeSetting mode(String id, String name, int index, String... modes) {
      Setting.ModeSetting setting = new Setting.ModeSetting(id, name, index, modes);
      this.settings.add(setting);
      return setting;
   }

   public void tick(class_310 minecraft) {
   }
}
