package pl.smpessentials.feature;

import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3417;
import pl.smpessentials.Compat;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.module.Modules;

public class Zoom {
   public static boolean oldSmoothCamera;
   public static boolean smoothApplied;
   public static boolean isZoomActive;
   public static float currentModifier = 4.0F;
   public static float desiredModifier = 4.0F;
   public static float smoothZoomProgress;
   public static boolean hasScrolledYet;
   public static boolean zoomingOut;
   public static long timeOfLastUpdate = System.currentTimeMillis();
   public static boolean isZoomToggled;
   public static boolean isZoomBeingHeld;
   public static boolean scoping;

   public static float normalModifier() {
      return Modules.ZOOM_SPYGLASS.value ? 10.0F : 4.0F;
   }

   public static boolean getZoomState() {
      if (Modules.ZOOM.enabled && class_310.method_1551().field_1724 != null) {
         boolean down = SMPEssentials.zoomKey.method_1434();
         if (!Modules.ZOOM_TOGGLE.value) {
            return down;
         } else {
            if (down) {
               if (isZoomBeingHeld) {
                  return isZoomToggled;
               }

               isZoomBeingHeld = true;
               isZoomToggled = !isZoomToggled;
            } else {
               isZoomBeingHeld = false;
            }

            return isZoomToggled;
         }
      } else {
         return false;
      }
   }

   public static float apply(float fov) {
      class_315 options = class_310.method_1551().field_1690;
      if (Compat.screen() == null && getZoomState()) {
         if (!isZoomActive) {
            isZoomActive = true;
            timeOfLastUpdate = System.currentTimeMillis();
            if (Modules.ZOOM_SMOOTH_CAMERA.value && !smoothApplied) {
               oldSmoothCamera = options.field_1914;
               options.field_1914 = true;
               smoothApplied = true;
            }

            currentModifier = desiredModifier = normalModifier();
            startScope();
         }

         if (smoothApplied && !Modules.ZOOM_SMOOTH_CAMERA.value) {
            restoreSmoothCamera();
         }

         fov /= getZoomHeldModifier();
         if (Modules.ZOOM_SMOOTH.value) {
            fov *= getConstantModifier();
         }
      } else {
         if (isZoomActive) {
            isZoomActive = false;
            hasScrolledYet = false;
            restoreSmoothCamera();
            zoomingOut = true;
            stopScope();
         }

         if (zoomingOut) {
            if (Modules.ZOOM_SMOOTH.value) {
               if (smoothZoomProgress > 0.0F) {
                  fov *= getConstantModifier();
               } else {
                  zoomingOut = false;
               }
            } else {
               zoomingOut = false;
            }
         }
      }

      return fov;
   }

   public static void restoreSmoothCamera() {
      if (smoothApplied) {
         smoothApplied = false;
         class_310.method_1551().field_1690.field_1914 = oldSmoothCamera;
      }
   }

   public static void tick() {
      if (smoothApplied && (!isZoomActive || Compat.screen() != null || !getZoomState())) {
         restoreSmoothCamera();
      }

   }

   public static boolean scroll(double amount) {
      if (isZoomActive && getZoomState() && Compat.screen() == null) {
         if (amount > (double)0.0F) {
            smoothZoomProgress = 0.0F;
            hasScrolledYet = true;
            desiredModifier += 0.25F * desiredModifier;
         } else if (amount < (double)0.0F) {
            smoothZoomProgress = 0.0F;
            hasScrolledYet = true;
            desiredModifier -= 0.25F * desiredModifier;
         }

         return true;
      } else {
         return false;
      }
   }

   public static float getZoomHeldModifier() {
      long time = System.currentTimeMillis();
      long delta = time - timeOfLastUpdate;
      if (desiredModifier < 1.0F) {
         desiredModifier = 1.0F;
      }

      if (desiredModifier > 600.0F) {
         desiredModifier = 600.0F;
      }

      if (Modules.ZOOM_SMOOTH.value) {
         if (hasScrolledYet && smoothZoomProgress < 1.0F) {
            smoothZoomProgress += 0.004F * (float)delta;
            smoothZoomProgress = smoothZoomProgress > 1.0F ? 1.0F : smoothZoomProgress;
            return currentModifier += (desiredModifier - currentModifier) * easing(smoothZoomProgress);
         }
      } else {
         currentModifier = desiredModifier;
      }

      return desiredModifier;
   }

   public static float getConstantModifier() {
      long time = System.currentTimeMillis();
      long delta = time - timeOfLastUpdate;
      timeOfLastUpdate = time;
      float base = normalModifier();
      if (isZoomActive) {
         if (hasScrolledYet) {
            return 1.0F;
         }

         if (smoothZoomProgress < 1.0F) {
            smoothZoomProgress += 0.005F * (float)delta;
            smoothZoomProgress = smoothZoomProgress > 1.0F ? 1.0F : smoothZoomProgress;
            return base - (base - 1.0F) * easing(smoothZoomProgress);
         }
      } else {
         if (hasScrolledYet) {
            hasScrolledYet = false;
            smoothZoomProgress = 1.0F;
         }

         if (smoothZoomProgress > 0.0F) {
            smoothZoomProgress -= 0.005F * (float)delta;
            smoothZoomProgress = smoothZoomProgress < 0.0F ? 0.0F : smoothZoomProgress;
            float progress = 1.0F - smoothZoomProgress;
            float inverse = 1.0F / currentModifier;
            return inverse + (1.0F - inverse) * easing(progress);
         }
      }

      return 1.0F;
   }

   public static float easing(float t) {
      return t < 0.5F ? 2.0F * t * t : -1.0F + (4.0F - 2.0F * t) * t;
   }

   public static void startScope() {
      if (Modules.ZOOM_SPYGLASS.value) {
         scoping = true;
         class_310 minecraft = class_310.method_1551();
         if (minecraft.field_1724 != null) {
            minecraft.field_1724.method_5783(class_3417.field_26972, 1.0F, 1.0F);
         }

      }
   }

   public static void stopScope() {
      if (scoping) {
         scoping = false;
         class_310 minecraft = class_310.method_1551();
         if (minecraft.field_1724 != null) {
            minecraft.field_1724.method_5783(class_3417.field_26973, 1.0F, 1.0F);
         }

      }
   }

   public static boolean fakeScoping() {
      return scoping && isZoomActive && Modules.ZOOM.enabled && Modules.ZOOM_SPYGLASS.value;
   }

   public static boolean hideHand() {
      return Modules.ZOOM.enabled && (isZoomActive || zoomingOut) && (Modules.ZOOM_HIDE_HAND.value || fakeScoping());
   }
}
