package net.tgclient.hud.modules.impl.utility;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class Notifications extends Module {
   private final ColorSetting messageColor = (ColorSetting)this.register(new ColorSetting("message_color", "Notification message color", 255, 255, 255));
   private final BooleanSetting moduleToggle = (BooleanSetting)this.register(new BooleanSetting("module_toggle", "Show notification when modules are toggled", true));
   private final BooleanSetting showEnabled = (BooleanSetting)this.register(new BooleanSetting("show_enabled", "Show when modules are enabled", true));
   private final BooleanSetting showDisabled = (BooleanSetting)this.register(new BooleanSetting("show_disabled", "Show when modules are disabled", true));
   private final NumberSetting duration = (NumberSetting)this.register(new NumberSetting("duration", "How long notifications stay on screen", (double)3.0F, (double)1.0F, (double)10.0F, (double)0.5F));
   private static final List<Notification> notifications = new ArrayList();

   public Notifications() {
      super("Notifications", "Shows popup notifications for module toggles", Category.UTILITY);
   }

   public static void addNotification(String title, String message, NotificationType type) {
      notifications.add(new Notification(title, message, type, System.currentTimeMillis()));
   }

   public void onModuleToggle(String moduleName, boolean enabled) {
      if (this.isEnabled() && (Boolean)this.moduleToggle.getValue()) {
         if (!enabled || (Boolean)this.showEnabled.getValue()) {
            if (enabled || (Boolean)this.showDisabled.getValue()) {
               String title = enabled ? "Module Enabled" : "Module Disabled";
               NotificationType type = enabled ? Notifications.NotificationType.INFO : Notifications.NotificationType.WARNING;
               addNotification(title, moduleName, type);
            }
         }
      }
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame()) {
         long now = System.currentTimeMillis();
         long durationMs = (long)((Double)this.duration.getValue() * (double)1000.0F);
         List<Notification> displayed = this.isHudPreview() ? List.of(new Notification("Module Preview", "TgClient HUD", Notifications.NotificationType.INFO, now - durationMs / 2L)) : notifications;
         Iterator<Notification> iter = displayed.iterator();

         while(iter.hasNext()) {
            Notification n = (Notification)iter.next();
            if (now - n.timestamp > durationMs) {
               iter.remove();
            }
         }

         int notifWidth = 160;
         int notifHeight = 30;
         int padding = 8;
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)this.getHudX(), (float)this.getHudY());
         graphics.method_51448().scale(this.getHudScale(), this.getHudScale());
         int y = this.getHudHeight() - notifHeight;

         for(int i = 0; i < Math.min(displayed.size(), 5); ++i) {
            Notification n = (Notification)displayed.get(i);
            float age = (float)(now - n.timestamp) / (float)durationMs;
            float alpha = 1.0F;
            if (age < 0.1F) {
               alpha = age / 0.1F;
            } else if (age > 0.8F) {
               alpha = (1.0F - age) / 0.2F;
            }

            if (!(alpha < 0.02F)) {
               int x = 0;
               if (age < 0.1F) {
                  x += (int)((1.0F - age / 0.1F) * (float)(notifWidth + padding));
               }

               int var10000;
               switch (n.type.ordinal()) {
                  case 1 -> var10000 = -13721533;
                  case 2 -> var10000 = -11633665;
                  case 3 -> var10000 = -11633665;
                  default -> var10000 = 1725422816;
               }

               int accentColor = var10000;
               int panelColor = TgClientUI.withAlpha(this.getHudAppearance().backgroundColor(), (int)(alpha * (float)this.getHudAppearance().opacity.getIntValue()));
               if ((Boolean)this.getHudAppearance().background.getValue()) {
                  TgClientUI.hudPanelColored(graphics, x, y, notifWidth, notifHeight, panelColor);
               }

               graphics.method_25294(x + 1, y + 1, x + 4, y + notifHeight - 1, TgClientUI.withAlpha(accentColor, (int)(alpha * 255.0F)));
               graphics.method_51433(mc.field_1772, n.title, x + 8, y + 4, TgClientUI.withAlpha(this.getHudAppearance().textColor(), (int)(alpha * 255.0F)), this.getHudAppearance().shadow());
               graphics.method_51433(mc.field_1772, n.message, x + 8, y + 16, TgClientUI.withAlpha(this.messageColor.getRGB(), (int)(alpha * 255.0F)), this.getHudAppearance().shadow());
               y -= notifHeight + 4;
            }
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      return 160;
   }

   public int getHudHeight() {
      return this.isHudPreview() ? 30 : 166;
   }

   @Environment(EnvType.CLIENT)
   public static enum NotificationType {
      INFO,
      SUCCESS,
      WARNING,
      ERROR;

      // $FF: synthetic method
      private static NotificationType[] $values() {
         return new NotificationType[]{INFO, SUCCESS, WARNING, ERROR};
      }
   }

   @Environment(EnvType.CLIENT)
   private static class Notification {
      String title;
      String message;
      NotificationType type;
      long timestamp;

      Notification(String title, String message, NotificationType type, long timestamp) {
         this.title = title;
         this.message = message;
         this.type = type;
         this.timestamp = timestamp;
      }
   }
}
