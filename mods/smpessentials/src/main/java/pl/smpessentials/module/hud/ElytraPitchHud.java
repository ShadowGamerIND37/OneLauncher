package pl.smpessentials.module.hud;

import java.util.Locale;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_746;
import pl.smpessentials.Compat;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Setting;

public class ElytraPitchHud extends HudModule {
   public final Setting.KeySetting toggleKey;
   public final Setting.KeySetting lockKey;
   public final Setting.KeySetting ascendKey;
   public final Setting.KeySetting descendKey;
   public final Setting.KeySetting glideKey;
   public final Setting.BoolSetting optimalIndicator;
   public final Setting.ColorSetting textColor;
   public final Setting.BoolSetting shadow;
   public final Setting.ModeSetting delimiter;
   public final Setting.BoolSetting showYaw;
   public final Setting.BoolSetting showAltitude;
   public final Setting.BoolSetting showSpeed;
   public final Setting.BoolSetting showDirection;
   public final Setting.BoolSetting showDurability;
   public final Setting.BoolSetting showElytra;
   public final Setting.NumberSetting ascendAngle;
   public final Setting.NumberSetting descendAngle;
   public final Setting.NumberSetting glideAngle;
   public final Setting.NumberSetting indicatorWidth;
   public final Setting.NumberSetting warning;
   public final Setting.BoolSetting percentage;
   public boolean hudVisible = true;
   public boolean pitchLocked;
   public boolean inFlight;
   public float lockedPitch;
   public String line = "";
   public class_1799 elytra;

   public ElytraPitchHud() {
      super("elytra_pitch", "Elytra Pitch", "Shows your flight pitch to glide at the best angle", false, 0, 0);
      this.elytra = class_1799.field_8037;
      this.toggleKey = this.key("toggle_key", "Toggle Flight HUD", () -> SMPEssentials.elytraToggleKey);
      this.lockKey = this.key("lock_key", "Toggle Pitch Lock", () -> SMPEssentials.elytraLockKey);
      this.ascendKey = this.key("ascend_key", "Snap To Ascend", () -> SMPEssentials.elytraAscendKey);
      this.descendKey = this.key("descend_key", "Snap To Descend", () -> SMPEssentials.elytraDescendKey);
      this.glideKey = this.key("glide_key", "Snap To Glide", () -> SMPEssentials.elytraGlideKey);
      this.optimalIndicator = this.bool("optimal", "Optimal Angle Indicator", true);
      this.textColor = this.color("text_color", "Text Color", -1);
      this.shadow = this.bool("shadow", "Text Shadow", true);
      this.delimiter = this.mode("delimiter", "Delimiter", 0, new String[]{"None", "|", "/", "-", ","});
      this.showYaw = this.bool("yaw", "Show Yaw", false);
      this.showAltitude = this.bool("altitude", "Show Altitude", false);
      this.showSpeed = this.bool("speed", "Show Speed", false);
      this.showDirection = this.bool("direction", "Show Direction", false);
      this.showDurability = this.bool("durability", "Show Durability", false);
      this.showElytra = this.bool("elytra_item", "Show Elytra Item", false);
      this.ascendAngle = this.number("ascend", "Ascend Angle", (double)-90.0F, (double)0.0F, (double)1.0F, (double)-40.0F, "°");
      this.descendAngle = this.number("descend", "Descend Angle", (double)0.0F, (double)90.0F, (double)1.0F, (double)40.0F, "°");
      this.glideAngle = this.number("glide", "Glide Angle", (double)-45.0F, (double)45.0F, (double)1.0F, (double)0.0F, "°");
      this.indicatorWidth = this.number("indicator_width", "Indicator Width", (double)0.0F, (double)45.0F, (double)1.0F, (double)5.0F, "°");
      this.warning = this.number("warning", "Durability Warning", (double)0.0F, (double)50.0F, (double)1.0F, (double)5.0F, "%");
      this.percentage = this.bool("percentage", "Durability As Percentage", true);
   }

   public void tick(class_310 minecraft) {
      class_746 player = minecraft.field_1724;

      while(SMPEssentials.elytraToggleKey.method_1436()) {
         this.hudVisible = !this.hudVisible;
         if (player != null) {
            Compat.overlay(player, class_2561.method_43470(this.hudVisible ? "Flight HUD Visible" : "Flight HUD Hidden"));
         }
      }

      while(SMPEssentials.elytraLockKey.method_1436()) {
         this.pitchLocked = !this.pitchLocked;
         if (player != null) {
            if (this.pitchLocked) {
               this.lockedPitch = player.method_36455();
            }

            Compat.overlay(player, class_2561.method_43470(this.pitchLocked ? "Flight Pitch Locked" : "Flight Pitch Unlocked"));
         }
      }

      while(SMPEssentials.elytraAscendKey.method_1436()) {
         this.snap(player, (float)this.ascendAngle.value);
      }

      while(SMPEssentials.elytraDescendKey.method_1436()) {
         this.snap(player, (float)this.descendAngle.value);
      }

      while(SMPEssentials.elytraGlideKey.method_1436()) {
         this.snap(player, (float)this.glideAngle.value);
      }

      if (player != null) {
         if (this.pitchLocked && player.method_6128()) {
            if (!this.inFlight) {
               this.lockedPitch = player.method_36455();
               this.inFlight = true;
            }

            player.method_36457(this.lockedPitch);
         } else if (!player.method_6128() && this.inFlight) {
            this.inFlight = false;
         }

         this.line = player.method_6128() ? this.build(player) : "";
      }
   }

   public void snap(class_746 player, float angle) {
      if (player != null && player.method_6128()) {
         if (this.pitchLocked) {
            this.lockedPitch = angle;
         } else {
            player.method_36457(angle);
         }

      }
   }

   public String build(class_746 player) {
      int pitch = (int)player.method_36455();
      String text = pitch + "°";
      String separator = this.delimiter.index == 0 ? " " : " " + this.delimiter.current() + " ";
      if (this.pitchLocked) {
         text = "(" + text + ")";
      }

      if (this.showYaw.value) {
         int yaw = (int)player.method_36454() % 180;
         if (Math.ceil((double)Math.abs(player.method_36454() / 180.0F)) % (double)2.0F == (double)0.0F) {
            if (yaw > 0) {
               yaw -= 180;
            } else {
               yaw += 180;
            }
         }

         text = text + separator + yaw + "°";
      }

      if (this.showAltitude.value) {
         text = text + separator + ((int)player.method_23318() - player.method_73183().method_8615()) + "m";
      }

      if (this.showSpeed.value) {
         text = text + separator + (int)(player.method_18798().method_1033() * (double)20.0F) + "㎧";
      }

      if (this.showDirection.value) {
         text = text + separator + player.method_5755().name().substring(0, 1).toUpperCase(Locale.ROOT);
      }

      this.elytra = player.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833) ? player.method_6118(class_1304.field_6174) : class_1799.field_8037;
      if (!this.elytra.method_7960() && this.elytra.method_7963()) {
         double durability = (double)(this.elytra.method_7936() - this.elytra.method_7919()) / (double)this.elytra.method_7936();
         if (durability < this.warning.value / (double)100.0F) {
            Compat.overlay(player, class_2561.method_43470("Elytra Durability Warning").method_27694((style) -> style.method_36139(12451840).method_10982(true)));
         }

         if (this.showDurability.value) {
            if (this.percentage.value) {
               text = text + separator + String.format(Locale.ROOT, "%.1f", durability * (double)100.0F) + "%";
            } else if (this.elytra.method_7919() > 0) {
               text = text + separator + "-" + this.elytra.method_7919();
            } else {
               text = text + separator + this.elytra.method_7919();
            }
         }
      }

      double optimal = pitch > 0 ? this.descendAngle.value : this.ascendAngle.value;
      if (this.optimalIndicator.value && Math.abs((double)Math.abs(pitch) - Math.abs(optimal)) <= this.indicatorWidth.value) {
         text = "[ " + text + " ]";
      }

      return text;
   }

   public boolean visible() {
      return this.hudVisible && !this.line.isEmpty();
   }

   public String shown(boolean editing) {
      return editing && this.line.isEmpty() ? "[ 40° ]" : this.line;
   }

   public int width(boolean editing) {
      return Math.max(20, class_310.method_1551().field_1772.method_1727(this.shown(editing)));
   }

   public int height(boolean editing) {
      return this.showElytra.value ? 26 : 9;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return (screenWidth - scaledWidth) / 2;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return screenHeight - 90 - (this.showElytra.value ? 17 : 0);
   }

   public void render(class_332 graphics, boolean editing) {
      class_327 font = class_310.method_1551().field_1772;
      String text = this.shown(editing);
      int width = this.width(editing);
      int textY = 0;
      if (this.showElytra.value) {
         class_1799 item = this.elytra.method_7960() ? new class_1799(class_1802.field_8833) : this.elytra;
         Draw.item(graphics, item, (width - 16) / 2, 0);
         textY = 17;
      }

      Draw.text(graphics, font, text, (width - font.method_1727(text)) / 2, textY, this.textColor.argb(), this.shadow.value);
   }
}
