package net.tgclient.hud.launcher;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class LauncherTheme {
   public static final int OVERLAY = 1376389644;
   public static final int TEXT = -1;
   public static final int TEXT_SECONDARY = -7829368;
   public static final int BUTTON_BG = -652666594;
   public static final int BUTTON_HOVER = -450024137;
   public static final int STORE_GRADIENT_TOP = -45747;
   public static final int STORE_GRADIENT_BOT = -3073494;
   public static final int QUIT_BG = 1721111572;
   public static final int QUIT_HOVER = -2134368738;
   public static final int ICON_BG = -16118768;
   public static final int ICON_HOVER = -15526373;
   public static final int SHADOW = 1073741824;
   public static final int BADGE_RED = -1096636;

   private LauncherTheme() {
   }

   public static int withAlpha(int color, int alpha) {
      return color & 16777215 | (alpha & 255) << 24;
   }

   public static int blend(int a, int b, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int aa = a >> 24 & 255;
      int ar = a >> 16 & 255;
      int ag = a >> 8 & 255;
      int ab = a & 255;
      int ba = b >> 24 & 255;
      int br = b >> 16 & 255;
      int bg = b >> 8 & 255;
      int bb = b & 255;
      return (int)((float)aa + (float)(ba - aa) * t) << 24 | (int)((float)ar + (float)(br - ar) * t) << 16 | (int)((float)ag + (float)(bg - ag) * t) << 8 | (int)((float)ab + (float)(bb - ab) * t);
   }
}
