package net.tgclient.hud.modules.impl.utility;

import java.io.IOException;
import java.nio.file.Files;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.GameplayInput;
import net.tgclient.hud.input.ZoomActivation;
import net.tgclient.hud.input.ZoomFov;
import net.tgclient.hud.input.ZoomLevels;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.KeybindSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_3675;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class ZoomModule extends Module {
   private final NumberSetting zoomLevel = (NumberSetting)this.register(new NumberSetting("zoom_level", "Zoom multiplier", (double)4.0F, (double)1.5F, (double)10.0F, (double)0.5F));
   private final BooleanSetting holdToZoom = (BooleanSetting)this.register(new BooleanSetting("hold_to_zoom", "Hold key to zoom (vs toggle)", true));
   private final BooleanSetting smoothZoom = (BooleanSetting)this.register(new BooleanSetting("smooth_zoom", "Smooth zoom transition", true));
   private final BooleanSetting reduceSensitivity = (BooleanSetting)this.register(new BooleanSetting("reduce_sensitivity", "Scale camera sensitivity with the zoom level", true));
   private final KeybindSetting activationKey = (KeybindSetting)this.register(new KeybindSetting("activation_key", "Key that activates zoom", 67) {
      public void setValue(Integer value) {
         super.setValue(value);
         if (ZoomModule.this.activationModifiers != null) {
            ZoomModule.this.activationModifiers.setValue((double)0.0F);
         }

         ZoomModule.this.stopZoom();
      }
   });
   private final NumberSetting activationModifiers = (NumberSetting)this.register(new NumberSetting("activation_modifiers", "Activation key modifiers", (double)0.0F, (double)0.0F, (double)7.0F, (double)1.0F));
   private final ZoomActivation activation = new ZoomActivation();
   private final ZoomFov cameraZoom = new ZoomFov();
   private boolean zooming;
   private boolean importedLegacyKey;
   private final BooleanSetting scrollZoom = (BooleanSetting)this.register(new BooleanSetting("scroll_zoom", "Adjust zoom with the mouse wheel while zoomed", true));
   private final NumberSetting scrollMinimum = (NumberSetting)this.register(new NumberSetting("scroll_minimum", "Minimum wheel zoom multiplier", (double)1.5F, (double)1.0F, (double)50.0F, (double)0.5F));
   private final NumberSetting scrollMaximum = (NumberSetting)this.register(new NumberSetting("scroll_maximum", "Maximum wheel zoom multiplier", (double)20.0F, (double)1.0F, (double)50.0F, (double)0.5F));
   private final NumberSetting zoomInDuration = (NumberSetting)this.register(new NumberSetting("zoom_in_duration", "Zoom in duration in milliseconds (zero is instant)", (double)200.0F, (double)0.0F, (double)2000.0F, (double)25.0F));
   private final NumberSetting zoomOutDuration = (NumberSetting)this.register(new NumberSetting("zoom_out_duration", "Zoom out duration in milliseconds (zero is instant)", (double)200.0F, (double)0.0F, (double)2000.0F, (double)25.0F));
   private final BooleanSetting affectHandFov = (BooleanSetting)this.register(new BooleanSetting("affect_hand_fov", "Also zoom the first-person hand and held item", false));
   private final KeybindSetting secondaryKey = (KeybindSetting)this.register(new KeybindSetting("secondary_key", "Hold for secondary zoom; takes priority over primary zoom", 0));
   private final NumberSetting secondaryLevel = (NumberSetting)this.register(new NumberSetting("secondary_level", "Secondary zoom multiplier", (double)8.0F, (double)1.5F, (double)50.0F, (double)0.5F));
   private final NumberSetting zoomSensitivity = (NumberSetting)this.register(new NumberSetting("zoom_sensitivity", "Additional zoom sensitivity multiplier", (double)1.0F, 0.05, (double)2.0F, 0.05));
   private final ZoomLevels levels = new ZoomLevels();

   public ZoomModule() {
      super("Zoom", "Zoom the camera", Category.UTILITY);
      this.setEnabled(true);
      this.activationKey.setDisplayName("Activation hotkey");
      this.reduceSensitivity.setDisplayName("Reduce Sensitivity While Zoomed");
      this.activationModifiers.visibleWhen(() -> false);
   }

   public int getActivationModifiers() {
      return this.activationModifiers.getIntValue();
   }

   public void setActivationKey(int key, int modifiers) {
      this.activationKey.setKey(key);
      this.activationModifiers.setValue((double)modifiers);
   }

   public void migrateLegacyBinding() {
      if (this.getKeyBinding() > 0 || !this.importedLegacyKey) {
         this.activationKey.setKey(this.getKeyBinding());
         this.activationModifiers.setValue((double)this.getKeyModifiers());
         this.setKeyBinding(0, 0);
      }

   }

   public void importLegacyOptions() {
      try {
         for(String line : Files.readAllLines(mc.field_1697.toPath().resolve("options.txt"))) {
            if (line.startsWith("key_key.tg-client-hud.zoom:")) {
               int key = class_3675.method_15981(line.substring(line.indexOf(58) + 1)).method_1444();
               if (key > 0) {
                  this.activationKey.setKey(key);
                  this.importedLegacyKey = true;
               }

               return;
            }
         }
      } catch (IllegalArgumentException | IOException var4) {
      }

   }

   protected void onDisable() {
      this.stopZoom();
   }

   public void onInputSuppressed() {
      this.stopZoom();
   }

   private void stopZoom() {
      this.zooming = false;
      if (this.cameraZoom != null) {
         this.cameraZoom.reset();
      }

      if (this.activation != null) {
         this.activation.reset();
      }

      if (this.levels != null) {
         this.levels.reset();
      }

   }

   public void onTick() {
      int key = this.activationKey.getKey();
      long window = mc.method_22683().method_4490();
      int modifiers = 0;
      if (GLFW.glfwGetKey(window, 340) == 1 || GLFW.glfwGetKey(window, 344) == 1) {
         modifiers |= 1;
      }

      if (GLFW.glfwGetKey(window, 341) == 1 || GLFW.glfwGetKey(window, 345) == 1) {
         modifiers |= 2;
      }

      if (GLFW.glfwGetKey(window, 342) == 1 || GLFW.glfwGetKey(window, 346) == 1) {
         modifiers |= 4;
      }

      boolean down = GameplayInput.isKeyDown(key) && ZoomActivation.modifiersMatch(modifiers, this.activationModifiers.getIntValue(), 1);
      boolean active = this.activation.update(this.isEnabled(), key > 0, GameplayInput.eligible(), (Boolean)this.holdToZoom.getValue(), down);
      boolean secondary = this.isEnabled() && GameplayInput.eligible() && this.secondaryKey.getKey() > 0 && GameplayInput.isKeyDown(this.secondaryKey.getKey());
      this.levels.update(active, secondary, (Double)this.zoomLevel.getValue(), (Double)this.secondaryLevel.getValue());
      this.zooming = this.levels.active();
   }

   public double sensitivityFactor() {
      this.onTick();
      if (this.isEnabled() && GameplayInput.eligible()) {
         return this.cameraZoom.sensitivityFactor((Boolean)this.reduceSensitivity.getValue()) * (this.cameraZoom.factor() < (double)1.0F ? (Double)this.zoomSensitivity.getValue() : (double)1.0F);
      } else {
         this.cameraZoom.reset();
         return (double)1.0F;
      }
   }

   public double applyZoom(double fov) {
      this.onTick();
      if (this.isEnabled() && GameplayInput.eligible()) {
         return this.cameraZoom.apply(fov, this.zooming, this.levels.level(), (Boolean)this.smoothZoom.getValue(), (Double)this.zoomInDuration.getValue(), (Double)this.zoomOutDuration.getValue(), System.nanoTime());
      } else {
         this.cameraZoom.reset();
         return fov;
      }
   }

   public double applyHandZoom(double fov) {
      if (this.isEnabled() && GameplayInput.eligible()) {
         return (Boolean)this.affectHandFov.getValue() ? fov * this.cameraZoom.factor() : fov;
      } else {
         return fov;
      }
   }

   public boolean scroll(double amount) {
      this.onTick();
      return this.levels.scroll(amount, (Boolean)this.scrollZoom.getValue(), (Double)this.scrollMinimum.getValue(), (Double)this.scrollMaximum.getValue());
   }
}
