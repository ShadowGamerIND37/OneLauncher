package net.tgclient.hud.layout;

public final class SocialPanelLayout {
   private SocialPanelLayout() {
   }

   public static float scale(int panelWidth, int panelHeight, float bodyScale) {
      return Math.max(0.1F, Math.min(bodyScale, Math.min((float)panelWidth / 360.0F, (float)panelHeight / 280.0F)));
   }
}
