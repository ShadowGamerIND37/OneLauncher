package net.tgclient.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.client.emote.EmoteManager;
import net.tgclient.client.gui.CosmeticPreviewPlayer;
import net.tgclient.client.render.CosmeticLayer;
import net.tgclient.client.render.CosmeticTextures;
import net.tgclient.client.render.CosmeticsStateHolder;
import net.tgclient.core.data.PlayerCosmetics;
import net.minecraft.class_10055;
import net.minecraft.class_1007;
import net.minecraft.class_11890;
import net.minecraft.class_12079;
import net.minecraft.class_238;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5617;
import net.minecraft.class_591;
import net.minecraft.class_8685;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_1007.class})
public abstract class AvatarRendererMixin extends class_922<class_11890, class_10055, class_591> {
   protected AvatarRendererMixin(class_5617.class_5618 context, class_591 model, float shadowRadius) {
      super(context, model, shadowRadius);
   }

   protected class_238 getBoundingBoxForCulling(class_11890 entity) {
      class_238 bounds = super.method_62463(entity);
      return TgClientCoreClient.isCosmeticsEnabled() ? bounds.method_1009((double)2.0F, (double)1.0F, (double)2.0F) : bounds;
   }

   @Inject(
      method = {"<init>"},
      at = {@At("TAIL")}
   )
   private void tgclientcore$addCosmeticLayers(class_5617.class_5618 context, boolean slim, CallbackInfo ci) {
      this.method_4046(new CosmeticLayer(this));
   }

   @Inject(
      method = {"method_62604"},
      at = {@At("TAIL")}
   )
   private void tgclientcore$extractCosmetics(class_11890 entity, class_10055 state, float partialTick, CallbackInfo ci) {
      CosmeticsStateHolder holder = (CosmeticsStateHolder)state;
      holder.tgclientcore$setPreview(entity instanceof CosmeticPreviewPlayer);
      if (entity instanceof CosmeticPreviewPlayer preview) {
         state.field_53328 = preview.animationAge();
      }

      PlayerCosmetics cosmetics = (PlayerCosmetics)TgClientCoreClient.cache().get(entity.method_5667(), entity.method_5477().getString()).orElse((Object)null);
      class_310 mc = class_310.method_1551();
      if (entity instanceof CosmeticPreviewPlayer || mc.field_1724 != null && entity.method_5667().equals(mc.field_1724.method_5667())) {
         TgClientCoreClient.localEquip().syncFromBackend(cosmetics);
         cosmetics = TgClientCoreClient.localCosmeticsForRender();
      }

      holder.tgclientcore$setCosmetics(cosmetics);
      EmoteManager.Active emote = EmoteManager.get(entity.method_5667());
      holder.tgclientcore$setEmotePose(emote == null ? null : emote.pose(partialTick));
      if (cosmetics != null && cosmetics.cape() != null && !state.field_53333) {
         class_2960 capeTexture = CosmeticTextures.get("cape/" + cosmetics.cape().id(), cosmetics.cape().texture(), 2, cosmetics.cape().mspf());
         if (capeTexture != null) {
            class_8685 skin = state.field_53520;
            state.field_53520 = new class_8685(skin.comp_1626(), new class_12079.class_10726(capeTexture, capeTexture), skin.comp_1628(), skin.comp_1629(), skin.comp_1630());
            state.field_53532 = true;
         }
      }

   }
}
