package net.tgclient.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.layout.HudAppearance;
import net.tgclient.hud.modules.impl.render.WaypointsModule;
import net.minecraft.class_11658;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_5250;
import net.minecraft.class_327.class_6415;

@Environment(EnvType.CLIENT)
public final class WaypointWorldRenderer {
   private static final int FULL_BRIGHT = 15728880;

   private WaypointWorldRenderer() {
   }

   public static void onBeforeEntities(WorldRenderContext context) {
      ModuleManager manager = ModuleManager.getInstance();
      if (manager != null) {
         WaypointsModule module = (WaypointsModule)manager.getModule(WaypointsModule.class);
         if (module != null && module.isEnabled()) {
            class_4587 poseStack = context.matrices();
            class_11659 output = context.commandQueue();
            class_11658 worldState = context.worldState();
            if (poseStack != null && output != null && worldState != null) {
               class_12075 camera = worldState.field_63082;

               for(WaypointsModule.Waypoint waypoint : module.getVisibleWorldWaypoints()) {
                  renderMarker(poseStack, output, camera, camera.field_63078, module, waypoint);
               }

            }
         }
      }
   }

   private static void renderMarker(class_4587 poseStack, class_11659 output, class_12075 camera, class_243 cameraPos, WaypointsModule module, WaypointsModule.Waypoint waypoint) {
      poseStack.method_22903();
      poseStack.method_22904(waypoint.x - cameraPos.field_1352, waypoint.y - cameraPos.field_1351, waypoint.z - cameraPos.field_1350);
      double distance = module.distanceToPlayer(waypoint);
      float markerScale = (float)Math.max(1.4, Math.min((double)64.0F, distance / (double)16.0F));
      poseStack.method_22905(markerScale, markerScale, markerScale);
      class_5250 var10000 = class_2561.method_43470("◆").method_54663(waypoint.color & 16777215);
      String var10001 = module.getWorldLabel(waypoint);
      class_2561 label = var10000.method_10852(class_2561.method_43470("  " + var10001).method_54663(module.getHudAppearance().textColor() & 16777215));
      poseStack.method_22907(camera.field_63081);
      poseStack.method_22905(0.025F, -0.025F, 0.025F);
      class_327 font = class_310.method_1551().field_1772;
      HudAppearance appearance = module.getHudAppearance();
      int background = (Boolean)appearance.background.getValue() ? appearance.backgroundColor() : 0;
      output.method_73478(poseStack, (float)(-font.method_27525(label)) / 2.0F, 0.0F, label.method_30937(), appearance.shadow(), class_6415.field_33994, 15728880, -1073741825, background, 0);
      output.method_73478(poseStack, (float)(-font.method_27525(label)) / 2.0F, 0.0F, label.method_30937(), appearance.shadow(), class_6415.field_33993, 15728880, -1, 0, 0);
      poseStack.method_22909();
   }
}
