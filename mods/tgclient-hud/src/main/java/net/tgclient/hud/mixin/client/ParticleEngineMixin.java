package net.tgclient.hud.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.Particles;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2398;
import net.minecraft.class_3940;
import net.minecraft.class_702;
import net.minecraft.class_703;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_702.class})
public class ParticleEngineMixin {
   @Unique
   private static final Random tgclient_random = new Random();
   @Unique
   private static final ThreadLocal<Boolean> tgclient_isSpawningExtra = ThreadLocal.withInitial(() -> false);

   @WrapOperation(
      method = {"method_3056"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_702;method_3058(Lnet/minecraft/class_703;)V"
)}
   )
   private void onAddParticle(class_702 engine, class_703 particle, Operation<Void> original, class_2394 particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm == null) {
         original.call(new Object[]{engine, particle});
      } else {
         Particles module = (Particles)mm.getModule(Particles.class);
         if (module != null && module.isEnabled()) {
            class_2396<?> type = particleData.method_10295();
            float multiplier = module.getMultiplier();
            if (multiplier < 1.0F && !(Boolean)tgclient_isSpawningExtra.get() && tgclient_random.nextFloat() > multiplier) {
               particle.method_3085();
            } else if (this.shouldBlockParticle(module, type)) {
               particle.method_3085();
            } else {
               original.call(new Object[]{engine, particle});
            }
         } else {
            original.call(new Object[]{engine, particle});
         }
      }
   }

   @Inject(
      method = {"method_3056"},
      at = {@At("RETURN")}
   )
   private <T extends class_2394> void afterCreateParticle(T particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, CallbackInfoReturnable<class_703> cir) {
      if (!(Boolean)tgclient_isSpawningExtra.get()) {
         ModuleManager mm = ModuleManager.getInstance();
         if (mm != null) {
            Particles module = (Particles)mm.getModule(Particles.class);
            if (module != null && module.isEnabled()) {
               class_703 particle = (class_703)cir.getReturnValue();
               if (particle != null && particle.method_3086()) {
                  class_2396<?> type = particleData.method_10295();
                  if (module.useCustomCritColor() && (type == class_2398.field_11205 || type == class_2398.field_11209)) {
                     int color = module.getCritColor();
                     float r = (float)(color >> 16 & 255) / 255.0F;
                     float g = (float)(color >> 8 & 255) / 255.0F;
                     float b = (float)(color & 255) / 255.0F;
                     if (particle instanceof class_3940) {
                        class_3940 singleQuadParticle = (class_3940)particle;
                        singleQuadParticle.method_74305(r, g, b);
                     }
                  }

                  float multiplier = module.getMultiplier();
                  if (multiplier > 1.0F) {
                     int extraCount = (int)((multiplier - 1.0F) * 2.0F);
                     tgclient_isSpawningExtra.set(true);

                     try {
                        class_702 engine = (class_702)(Object)this;

                        for(int i = 0; i < extraCount; ++i) {
                           double offsetX = (tgclient_random.nextDouble() - (double)0.5F) * 0.3;
                           double offsetY = (tgclient_random.nextDouble() - (double)0.5F) * 0.3;
                           double offsetZ = (tgclient_random.nextDouble() - (double)0.5F) * 0.3;
                           double velOffsetX = (tgclient_random.nextDouble() - (double)0.5F) * 0.1;
                           double velOffsetY = (tgclient_random.nextDouble() - (double)0.5F) * 0.1;
                           double velOffsetZ = (tgclient_random.nextDouble() - (double)0.5F) * 0.1;
                           engine.method_3056(particleData, x + offsetX, y + offsetY, z + offsetZ, xSpeed + velOffsetX, ySpeed + velOffsetY, zSpeed + velOffsetZ);
                        }
                     } finally {
                        tgclient_isSpawningExtra.set(false);
                     }
                  }

               }
            }
         }
      }
   }

   @Unique
   private boolean shouldBlockParticle(Particles module, class_2396<?> type) {
      if (type != class_2398.field_11205 && type != class_2398.field_11209) {
         if (type == class_2398.field_11208) {
            return !module.shouldShowEnchanted();
         } else if (type != class_2398.field_11236 && type != class_2398.field_11221) {
            if (type != class_2398.field_11245 && type != class_2398.field_11213 && type != class_2398.field_11226) {
               if (type != class_2398.field_11248 && type != class_2398.field_17909) {
                  if (type == class_2398.field_11220) {
                     return !module.shouldShowTotem();
                  } else if (type != class_2398.field_11251 && type != class_2398.field_11237 && type != class_2398.field_17430 && type != class_2398.field_17431) {
                     if (type != class_2398.field_11240 && type != class_2398.field_22246 && type != class_2398.field_27783) {
                        if (type != class_2398.field_11202 && type != class_2398.field_11244 && type != class_2398.field_11247 && type != class_2398.field_11241 && type != class_2398.field_11238 && type != class_2398.field_11243) {
                           if (type != class_2398.field_11242 && type != class_2398.field_11232 && type != class_2398.field_18306 && type != class_2398.field_28078 && type != class_2398.field_28079) {
                              return false;
                           } else {
                              return !module.shouldShowWeather();
                           }
                        } else {
                           return !module.shouldShowWaterSplash();
                        }
                     } else {
                        return !module.shouldShowFlame();
                     }
                  } else {
                     return !module.shouldShowSmoke();
                  }
               } else {
                  return !module.shouldShowFirework();
               }
            } else {
               return !module.shouldShowPotion();
            }
         } else {
            return !module.shouldShowExplosion();
         }
      } else {
         return !module.shouldShowCriticals();
      }
   }
}
