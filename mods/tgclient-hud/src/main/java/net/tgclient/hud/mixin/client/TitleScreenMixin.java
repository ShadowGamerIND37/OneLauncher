package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.screens.ClickGUIScreen;
import net.tgclient.hud.launcher.LauncherRenderer;
import net.tgclient.hud.launcher.LauncherSkinPreference;
import net.tgclient.hud.launcher.OptionalMenuIntegrations;
import net.minecraft.class_10799;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_407;
import net.minecraft.class_412;
import net.minecraft.class_429;
import net.minecraft.class_4325;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_526;
import net.minecraft.class_5375;
import net.minecraft.class_639;
import net.minecraft.class_642;
import net.minecraft.class_9112;
import net.minecraft.class_642.class_8678;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_442.class})
public class TitleScreenMixin {
   private static final int BACKGROUND_WIDTH = 3840;
   private static final int BACKGROUND_HEIGHT = 2160;
   private static final class_2960 BACKGROUND = class_2960.method_60655("tgclient-hud", "textures/gui/new-background.png");

   @Inject(
      method = {"method_25426"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInit(CallbackInfo ci) {
      if (LauncherSkinPreference.isTgClientSkinEnabled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_25420"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onExtractBackground(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (LauncherSkinPreference.isTgClientSkinEnabled()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_25394"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onExtractRenderState(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (LauncherSkinPreference.isTgClientSkinEnabled()) {
         class_310 mc = class_310.method_1551();
         int width = DisplaySpace.width();
         int height = DisplaySpace.height();
         int pxMouseX = DisplaySpace.mouseX((double)mouseX);
         int pxMouseY = DisplaySpace.mouseY((double)mouseY);
         DisplaySpace.push(graphics);
         float backgroundAspect = 1.7777778F;
         int backgroundWidth = width;
         int backgroundHeight = Math.round((float)width / backgroundAspect);
         if (backgroundHeight < height) {
            backgroundHeight = height;
            backgroundWidth = Math.round((float)height * backgroundAspect);
         }

         int backgroundX = (width - backgroundWidth) / 2;
         int backgroundY = (height - backgroundHeight) / 2;
         graphics.method_25291(class_10799.field_56883, DisplaySpace.texture(BACKGROUND), backgroundX, backgroundY, 0.0F, 0.0F, backgroundWidth, backgroundHeight, backgroundWidth, backgroundHeight, -1);
         LauncherRenderer.render(graphics, mc.field_1772, width, height, pxMouseX, pxMouseY);
         DisplaySpace.pop(graphics);
         ci.cancel();
      }
   }

   @Inject(
      method = {"method_25394"},
      at = {@At("TAIL")}
   )
   private void onVanillaRender(class_332 graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (!LauncherSkinPreference.isTgClientSkinEnabled()) {
         DisplaySpace.push(graphics);
         LauncherRenderer.renderVanillaOverlay(graphics, class_310.method_1551().field_1772, DisplaySpace.width(), DisplaySpace.height(), DisplaySpace.mouseX((double)mouseX), DisplaySpace.mouseY((double)mouseY));
         DisplaySpace.pop(graphics);
      }
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onMouseClicked(class_11909 event, boolean bl, CallbackInfoReturnable<Boolean> cir) {
      if (event.method_74245() == 0) {
         int mouseX = DisplaySpace.mouseX(event.comp_4798());
         int mouseY = DisplaySpace.mouseY(event.comp_4799());
         class_310 mc = class_310.method_1551();
         if (LauncherRenderer.isSkinToggleClicked(DisplaySpace.width(), DisplaySpace.height(), mouseX, mouseY)) {
            LauncherSkinPreference.toggle();
            mc.method_1507(new class_442());
            cir.setReturnValue(true);
         } else if (!LauncherSkinPreference.isTgClientSkinEnabled()) {
            if (LauncherRenderer.isDiscordClicked(DisplaySpace.width(), DisplaySpace.height(), mouseX, mouseY)) {
               class_407.method_60866((class_437)(Object)this, "https://discord.gg/RGzATq3v7J", true);
               cir.setReturnValue(true);
            }

         } else {
            String clicked = LauncherRenderer.getClickedButton(mouseX, mouseY);
            if (clicked == null) {
               cir.setReturnValue(true);
            } else {
               class_437 self = (class_437)(Object)this;
               switch (clicked) {
                  case "profile":
                  case "skins":
                  case "chat":
                  case "camera":
                     OptionalMenuIntegrations.openMenuAction(clicked, self);
                     break;
                  case "singleplayer":
                     mc.method_1507(new class_526(self));
                     break;
                  case "multiplayer":
                     mc.method_1507(new class_500(self));
                     break;
                  case "modmenu":
                     OptionalMenuIntegrations.openModMenu(self);
                     break;
                  case "flashback_replays":
                     OptionalMenuIntegrations.openFlashbackReplays(self);
                     break;
                  case "store":
                  case "coins":
                  case "shop":
                     OptionalMenuIntegrations.openMenuAction(clicked, self);
                     break;
                  case "quit":
                     mc.method_1592();
                     break;
                  case "bananasmp":
                     connectToServer(self, mc, "Banana SMP", "play.bananasmp.net");
                     break;
                  case "settings":
                     mc.method_1507(new class_429(self, mc.field_1690));
                     break;
                  case "box":
                     openResourcePacks(mc, self);
                     break;
                  case "diamond":
                     mc.method_1507(new class_4325(self));
                     break;
                  case "window":
                     mc.method_1507(new ClickGUIScreen());
                     break;
                  case "joindiscord1":
                     class_407.method_60866(self, "https://discord.gg/RGzATq3v7J", true);
               }

               cir.setReturnValue(true);
            }
         }
      }
   }

   private static void openResourcePacks(class_310 mc, class_437 parent) {
      mc.method_1507(new class_5375(mc.method_1520(), (repository) -> {
         mc.field_1690.method_49598(repository);
         mc.method_1507(parent);
      }, mc.method_1479(), class_2561.method_43471("resourcePack.title")));
   }

   private static void connectToServer(class_437 parent, class_310 mc, String name, String ip) {
      class_639 address = class_639.method_2950(ip);
      class_642 data = new class_642(name, ip, class_8678.field_45611);
      class_412.method_36877(parent, mc, address, data, false, (class_9112)null);
   }
}
