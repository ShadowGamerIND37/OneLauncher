package net.tgclient.client.render;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.core.data.Attach;
import net.tgclient.core.data.AuraCosmetic;
import net.tgclient.core.data.ModelCosmetic;
import net.tgclient.core.data.PetAnimationState;
import net.tgclient.core.data.PetCosmetic;
import net.tgclient.core.data.PlayerCosmetics;
import net.tgclient.core.data.WingCosmetic;
import net.tgclient.core.model.BedrockAnimation;
import net.tgclient.core.model.BonePose;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4050;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class CosmeticLayer extends class_3887<class_10055, class_591> {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   private static final AtomicBoolean LOGGED_FIRST_RENDER = new AtomicBoolean(false);
   private static final AtomicBoolean WARNED_PARTICLE_AURA = new AtomicBoolean(false);
   private static final Quaternionf Y_FLIP = (new Quaternionf()).rotationY((float)Math.PI);
   private static final float DEG_TO_RAD = ((float)Math.PI / 180F);
   private static final float WORN_ITEM_SCALE = 0.625F;
   private static final float FAIRY_SWEEP = 22.5F;
   private static final float FAIRY_RATE = 0.22847946F;
   private static final float ITEM_PIVOT_Y = 0.5F;

   public CosmeticLayer(class_3883<class_10055, class_591> parent) {
      super(parent);
   }

   private static void applyHeadDisplay(class_4587 poseStack, CosmeticModel.HeadDisplay head, float grow) {
      poseStack.method_46416(0.0F, -0.25F, 0.0F);
      poseStack.method_22907(Y_FLIP);
      poseStack.method_22905(0.625F * grow, -0.625F * grow, -0.625F * grow);
      poseStack.method_46416(head.translation().x(), head.translation().y(), head.translation().z());
      poseStack.method_22907((new Quaternionf()).rotationXYZ(head.rotation().x() * ((float)Math.PI / 180F), head.rotation().y() * ((float)Math.PI / 180F), head.rotation().z() * ((float)Math.PI / 180F)));
      poseStack.method_22905(head.scale().x(), head.scale().y(), head.scale().z());
      poseStack.method_46416(0.0F, -0.5F, 0.0F);
   }

   private static Vector3f restOrigin(Attach attach) {
      Vector3f var10000;
      switch (attach) {
         case HEAD:
         case BODY:
            var10000 = new Vector3f(8.0F, 24.0F, 8.0F);
            break;
         case LEFT_ARM:
            var10000 = new Vector3f(3.0F, 22.0F, 8.0F);
            break;
         case RIGHT_ARM:
            var10000 = new Vector3f(13.0F, 22.0F, 8.0F);
            break;
         case LEFT_LEG:
         case BOTH_LEGS:
            var10000 = new Vector3f(6.1F, 12.0F, 8.0F);
            break;
         case RIGHT_LEG:
            var10000 = new Vector3f(9.9F, 12.0F, 8.0F);
            break;
         default:
            throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private static Vector3f offset(int flags, Attach attach, float ox, float oy, float oz) {
      if (!ModelCosmetic.Flags.playerSpace(flags)) {
         return new Vector3f(ox, oy, oz);
      } else {
         Vector3f rest = restOrigin(attach);
         return new Vector3f((8.0F - rest.x()) / 16.0F, -rest.y() / 16.0F, (8.0F - rest.z()) / 16.0F);
      }
   }

   private static @Nullable Map<String, BonePose> fairyBeat(@Nullable CosmeticModel model, float age) {
      if (model != null && !model.namedGroups().isEmpty()) {
         float beat = ((float)Math.sin((double)(age * 0.22847946F)) - 1.0F) * 11.25F;
         Map<String, BonePose> pose = new HashMap();

         for(Map.Entry<String, float[]> group : model.namedGroups().entrySet()) {
            float side = ((float[])group.getValue())[0] < 0.0F ? -1.0F : 1.0F;
            pose.put((String)group.getKey(), BonePose.rotation(0.0F, side * beat, 0.0F));
         }

         return pose;
      } else {
         return null;
      }
   }

   private static CosmeticModel.@Nullable HeadDisplay headDisplayOf(String id, String modelJson) {
      CosmeticModel model = CosmeticModel.get(id, modelJson);
      return model == null ? null : model.headDisplay();
   }

   private static @Nullable Quaternionf headDisplayRotation(CosmeticModel.@Nullable HeadDisplay head) {
      if (head == null) {
         return null;
      } else {
         Vector3f rotation = head.rotation();
         return rotation.x() == 0.0F && rotation.y() == 0.0F && rotation.z() == 0.0F ? null : (new Quaternionf()).rotationXYZ(rotation.x() * ((float)Math.PI / 180F), rotation.y() * ((float)Math.PI / 180F), rotation.z() * ((float)Math.PI / 180F));
      }
   }

   private static void ringVertex(class_4588 vc, class_4587.class_4665 pose, int light, float x, float z, float u, float v, float normalY) {
      vc.method_56824(pose, x, 0.0F, z).method_1336(255, 255, 255, 255).method_22913(u, v).method_22922(class_4608.field_21444).method_60803(light).method_60831(pose, 0.0F, normalY, 0.0F);
   }

   @Override
   public void method_4199(class_4587 poseStack, class_11659 collector, int packedLight, class_10055 state, float yRot, float xRot) {
      if (!state.field_53333 && TgClientCoreClient.isCosmeticsEnabled()) {
         PlayerCosmetics cosmetics = ((CosmeticsStateHolder)state).tgclientcore$getCosmetics();
         if (cosmetics != null) {
            class_591 model = (class_591)(Object)this.method_17165();
            class_310 mc = class_310.method_1551();
            boolean fullDetail = ((CosmeticsStateHolder)state).tgclientcore$isPreview() || mc.field_1724 != null && state.field_53528 == mc.field_1724.method_5628();
            boolean smallDetails = CosmeticDetail.smallDetails(state.field_53332, mc.method_22683().method_4506(), (double)(Integer)mc.field_1690.method_41808().method_41753(), fullDetail);
            float age = CosmeticDetail.animationAge(state.field_53328, state.field_53332, fullDetail);
            int hatIndex = 0;

            for(ModelCosmetic hat : cosmetics.hats()) {
               boolean locked = (hat.flags() & 2) != 0;
               boolean headBlock = !locked && !ModelCosmetic.Flags.playerSpace(hat.flags());
               Vector3f o = offset(hat.flags(), locked ? Attach.BODY : Attach.HEAD, 0.0F, 0.5F, 0.0F);
               this.submitCosmetic(poseStack, collector, packedLight, hat.id(), hat.modelJson(), hat.texture(), hat.flags(), locked ? model.field_3391 : model.field_3398, o.x(), o.y(), o.z(), false, 1.0F + 0.001F * (float)(hatIndex++), (Quaternionf)null, 1.0F, headBlock);
            }

            for(ModelCosmetic face : cosmetics.face()) {
               if (smallDetails) {
                  Vector3f o = offset(face.flags(), Attach.HEAD, 0.0F, 0.0F, -0.26F);
                  this.submitCosmetic(poseStack, collector, packedLight, face.id(), face.modelJson(), face.texture(), face.flags(), model.field_3398, o.x(), o.y(), o.z(), false, 1.001F, (Quaternionf)null, 1.0F);
               }
            }

            for(ModelCosmetic arm : cosmetics.arm()) {
               if (smallDetails) {
                  boolean left = arm.attach() == Attach.LEFT_ARM;
                  Vector3f o = offset(arm.flags(), left ? Attach.LEFT_ARM : Attach.RIGHT_ARM, 0.0F, 0.0F, 0.0F);
                  this.submitCosmetic(poseStack, collector, packedLight, arm.id(), arm.modelJson(), arm.texture(), arm.flags(), left ? model.field_27433 : model.field_3401, o.x(), o.y(), o.z(), !left && (arm.flags() & 4) == 0, 1.001F, (Quaternionf)null, 1.0F);
               }
            }

            for(ModelCosmetic boots : cosmetics.boots()) {
               if (smallDetails) {
                  boolean both = boots.attach() == Attach.BOTH_LEGS;
                  boolean mirror = (boots.flags() & 4) == 0;
                  if (both || boots.attach() == Attach.LEFT_LEG) {
                     Vector3f o = offset(boots.flags(), Attach.LEFT_LEG, 0.0F, -0.75F, 0.0F);
                     this.submitCosmetic(poseStack, collector, packedLight, boots.id(), boots.modelJson(), boots.texture(), boots.flags(), model.field_3397, o.x(), o.y(), o.z(), false, 1.001F, (Quaternionf)null, 1.0F);
                  }

                  if (both || boots.attach() == Attach.RIGHT_LEG) {
                     Vector3f o = offset(boots.flags(), Attach.RIGHT_LEG, 0.0F, -0.75F, 0.0F);
                     this.submitCosmetic(poseStack, collector, packedLight, boots.id(), boots.modelJson(), boots.texture(), boots.flags(), model.field_3392, o.x(), o.y(), o.z(), mirror, 1.001F, (Quaternionf)null, 1.0F);
                  }
               }
            }

            for(ModelCosmetic back : cosmetics.back()) {
               this.submitCosmetic(poseStack, collector, packedLight, back.id(), back.modelJson(), back.texture(), back.flags(), model.field_3391, 0.0F, -1.43F, 0.05F, false, 1.001F, (Quaternionf)null, 1.0F);
            }

            for(WingCosmetic wing : cosmetics.wings()) {
               boolean playerSpace = ModelCosmetic.Flags.playerSpace(wing.flags());
               CosmeticModel.HeadDisplay head = playerSpace ? null : headDisplayOf(wing.id(), wing.modelJson());
               Quaternionf stand = headDisplayRotation(head);
               Quaternionf spin = stand;
               Map<String, BonePose> groupPose = clipPose(wing.id(), wing.animationJson(), age);
               if (groupPose == null && "fairy".equalsIgnoreCase(wing.anim())) {
                  groupPose = fairyBeat(CosmeticModel.get(wing.id(), wing.modelJson()), age);
               } else if (groupPose == null && !"none".equalsIgnoreCase(wing.anim())) {
                  float beat = (float)Math.sin((double)(age * 0.2F)) * 10.0F - 5.0F;
                  Quaternionf flap = (new Quaternionf()).rotationX(beat * ((float)Math.PI / 180F));
                  spin = stand == null ? flap : flap.mul(stand, new Quaternionf());
               }

               boolean item = head != null;
               Vector3f o = offset(wing.flags(), Attach.BODY, 0.0F, item ? -0.48F : -0.15F, 0.16F);
               this.submitCosmetic(poseStack, collector, packedLight, wing.id(), wing.modelJson(), wing.texture(), wing.flags(), model.field_3391, o.x(), o.y(), o.z(), false, 1.0F, spin, item ? 0.625F : 1.0F, false, item ? 0.5F : 0.0F, groupPose);
            }

            PetAnimationState petState = petAnimationState(state);

            for(PetCosmetic pet : cosmetics.pets()) {
               Map<String, BonePose> groupPose = clipPose(pet.id(), pet.animationJson(), petState.clipName(), age);
               float bob = groupPose == null ? (float)Math.sin((double)(age * 0.1F)) * 0.05F : 0.0F;
               Vector3f o = offset(pet.flags(), Attach.BODY, 0.0F, -0.45F + bob, 0.55F);
               class_2960 textureOverride = pet.usesPlayerSkin() ? state.field_53520.comp_1626().comp_3627() : null;
               this.submitCosmetic(poseStack, collector, packedLight, pet.id(), pet.modelJson(), pet.texture(), pet.flags(), model.field_3391, o.x() + pet.offsetX(), o.y() + (ModelCosmetic.Flags.playerSpace(pet.flags()) ? bob : 0.0F) + pet.offsetY(), o.z() + pet.offsetZ(), false, 1.0F, (Quaternionf)null, Math.max(0.05F, pet.scale()), false, 0.0F, groupPose, textureOverride);
            }

            for(AuraCosmetic aura : cosmetics.auras()) {
               if (aura.hasModel()) {
                  this.submitAuraModel(poseStack, collector, packedLight, aura, age);
               } else if ("ring".equalsIgnoreCase(aura.style())) {
                  this.submitAuraRing(poseStack, collector, packedLight, aura, age);
               } else if (WARNED_PARTICLE_AURA.compareAndSet(false, true)) {
                  LOGGER.warn("Aura style '{}' is not implemented yet (only 'ring', or give it a model)", aura.style());
               }
            }

         }
      }
   }

   private static @Nullable Map<String, BonePose> clipPose(String id, @Nullable String animationJson, float age) {
      BedrockAnimation clip = BedrockAnimation.getAsync(id, animationJson);
      return clip == null ? null : clip.pose(age);
   }

   private static @Nullable Map<String, BonePose> clipPose(String id, @Nullable String animationJson, String clipName, float age) {
      BedrockAnimation clip = BedrockAnimation.getAsync(id, animationJson, clipName);
      return clip == null ? null : clip.pose(age);
   }

   private static PetAnimationState petAnimationState(class_10055 state) {
      if (state.method_62613(class_4050.field_18079)) {
         return PetAnimationState.SWIM;
      } else if (!(state.field_53534 > 0.0F) && !state.method_62613(class_4050.field_18077)) {
         return state.field_53451 > 0.08F ? PetAnimationState.RUN : PetAnimationState.IDLE;
      } else {
         return PetAnimationState.FLY;
      }
   }

   private void submitCosmetic(class_4587 poseStack, class_11659 collector, int packedLight, String id, String modelJson, byte[] textureBytes, int flags, class_630 bone, float ox, float oy, float oz, boolean mirror, float grow, @Nullable Quaternionf extraRotation, float scale) {
      this.submitCosmetic(poseStack, collector, packedLight, id, modelJson, textureBytes, flags, bone, ox, oy, oz, mirror, grow, extraRotation, scale, false);
   }

   private void submitCosmetic(class_4587 poseStack, class_11659 collector, int packedLight, String id, String modelJson, byte[] textureBytes, int flags, class_630 bone, float ox, float oy, float oz, boolean mirror, float grow, @Nullable Quaternionf extraRotation, float scale, boolean honorHeadDisplay) {
      this.submitCosmetic(poseStack, collector, packedLight, id, modelJson, textureBytes, flags, bone, ox, oy, oz, mirror, grow, extraRotation, scale, honorHeadDisplay, 0.0F);
   }

   private void submitCosmetic(class_4587 poseStack, class_11659 collector, int packedLight, String id, String modelJson, byte[] textureBytes, int flags, class_630 bone, float ox, float oy, float oz, boolean mirror, float grow, @Nullable Quaternionf extraRotation, float scale, boolean honorHeadDisplay, float rotationPivotY) {
      this.submitCosmetic(poseStack, collector, packedLight, id, modelJson, textureBytes, flags, bone, ox, oy, oz, mirror, grow, extraRotation, scale, honorHeadDisplay, rotationPivotY, (Map)null);
   }

   private void submitCosmetic(class_4587 poseStack, class_11659 collector, int packedLight, String id, String modelJson, byte[] textureBytes, int flags, class_630 bone, float ox, float oy, float oz, boolean mirror, float grow, @Nullable Quaternionf extraRotation, float scale, boolean honorHeadDisplay, float rotationPivotY, @Nullable Map<String, BonePose> groupPose) {
      this.submitCosmetic(poseStack, collector, packedLight, id, modelJson, textureBytes, flags, bone, ox, oy, oz, mirror, grow, extraRotation, scale, honorHeadDisplay, rotationPivotY, groupPose, (class_2960)null);
   }

   private void submitCosmetic(class_4587 poseStack, class_11659 collector, int packedLight, String id, String modelJson, byte[] textureBytes, int flags, class_630 bone, float ox, float oy, float oz, boolean mirror, float grow, @Nullable Quaternionf extraRotation, float scale, boolean honorHeadDisplay, float rotationPivotY, @Nullable Map<String, BonePose> groupPose, @Nullable class_2960 textureOverride) {
      CosmeticModel model = CosmeticModel.get(id, modelJson);
      class_2960 texture = textureOverride != null ? textureOverride : CosmeticTextures.get(id, textureBytes, 1, ModelCosmetic.Flags.frameDelayMs(flags));
      if (model != null && texture != null && bone.field_3665) {
         CosmeticModel.HeadDisplay head = honorHeadDisplay ? model.headDisplay() : null;
         poseStack.method_22903();
         bone.method_22703(poseStack);
         if (head != null) {
            applyHeadDisplay(poseStack, head, grow);
         } else {
            poseStack.method_22905(grow, -grow, -grow);
            poseStack.method_22907(Y_FLIP);
            poseStack.method_46416(ox, oy + rotationPivotY * scale, oz);
         }

         if (extraRotation != null) {
            poseStack.method_22907(extraRotation);
         }

         if (scale != 1.0F) {
            poseStack.method_22905(scale, scale, scale);
         }

         if (rotationPivotY != 0.0F) {
            poseStack.method_46416(0.0F, -rotationPivotY, 0.0F);
         }

         if (mirror) {
            poseStack.method_22905(-1.0F, 1.0F, 1.0F);
         }

         collector.method_73529(0).method_73483(poseStack, CosmeticTextures.isTranslucent(texture) ? class_12249.method_76000(texture) : class_12249.method_75994(texture), (pose, vertexConsumer) -> model.render(pose, vertexConsumer, packedLight, groupPose));
         poseStack.method_22909();
         if (LOGGED_FIRST_RENDER.compareAndSet(false, true)) {
            LOGGER.info("Cosmetics are rendering — first cosmetic '{}' submitted", id);
         }

      }
   }

   private void submitAuraModel(class_4587 poseStack, class_11659 collector, int packedLight, AuraCosmetic aura, float age) {
      String id = "aura/" + aura.id();
      Map<String, BonePose> groupPose = clipPose(id, aura.animationJson(), age);
      this.submitCosmetic(poseStack, collector, packedLight, id, aura.modelJson(), aura.texture(), aura.flags(), ((class_591)(Object)this.method_17165()).field_3391, aura.offsetX(), -restOrigin(Attach.BODY).y() / 16.0F + aura.offsetY(), aura.offsetZ(), false, 1.0F, (Quaternionf)null, 1.0F, false, 0.0F, groupPose);
   }

   private void submitAuraRing(class_4587 poseStack, class_11659 collector, int packedLight, AuraCosmetic aura, float age) {
      class_2960 texture = CosmeticTextures.get("aura/" + aura.id(), aura.texture());
      if (texture != null) {
         float angle = age / 20.0F * aura.spinSpeed() * ((float)Math.PI / 180F);
         poseStack.method_22903();
         poseStack.method_46416(0.0F, 1.499F - aura.height(), 0.0F);
         poseStack.method_22907((new Quaternionf()).rotationY(angle));
         float r = 0.7F;
         collector.method_73529(0).method_73483(poseStack, CosmeticTextures.isTranslucent(texture) ? class_12249.method_76000(texture) : class_12249.method_75994(texture), (pose, vc) -> {
            ringVertex(vc, pose, packedLight, -0.7F, -0.7F, 0.0F, 0.0F, -1.0F);
            ringVertex(vc, pose, packedLight, -0.7F, 0.7F, 0.0F, 1.0F, -1.0F);
            ringVertex(vc, pose, packedLight, 0.7F, 0.7F, 1.0F, 1.0F, -1.0F);
            ringVertex(vc, pose, packedLight, 0.7F, -0.7F, 1.0F, 0.0F, -1.0F);
            ringVertex(vc, pose, packedLight, 0.7F, -0.7F, 1.0F, 0.0F, 1.0F);
            ringVertex(vc, pose, packedLight, 0.7F, 0.7F, 1.0F, 1.0F, 1.0F);
            ringVertex(vc, pose, packedLight, -0.7F, 0.7F, 0.0F, 1.0F, 1.0F);
            ringVertex(vc, pose, packedLight, -0.7F, -0.7F, 0.0F, 0.0F, 1.0F);
         });
         poseStack.method_22909();
      }
   }
}
