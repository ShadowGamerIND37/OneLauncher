package net.tgclient.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.client.gui.CosmeticPreviewPlayer;
import net.tgclient.core.data.ModelCosmetic;
import net.tgclient.core.data.PlayerCosmetics;
import net.tgclient.core.data.ShieldSkinCosmetic;
import net.tgclient.core.emote.EmoteClip;
import net.tgclient.core.equip.CosmeticModelCache;
import net.minecraft.class_1657;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class ShieldSkins {
   private static final CosmeticModelCache<EmoteClip> CLIPS = new CosmeticModelCache<EmoteClip>();

   private ShieldSkins() {
   }

   public static @Nullable Skin skinFor(class_1657 player) {
      PlayerCosmetics cosmetics = cosmeticsFor(player);
      if (cosmetics != null && !cosmetics.shields().isEmpty()) {
         ShieldSkinCosmetic skin = (ShieldSkinCosmetic)cosmetics.shields().get(0);
         class_2960 texture = CosmeticTextures.get("shield_skin/" + skin.id(), skin.texture(), 1, ModelCosmetic.Flags.frameDelayMs(skin.flags()));
         if (texture == null) {
            return null;
         } else {
            CosmeticModel model = skin.hasModel() ? CosmeticModel.get(skin.id(), skin.modelJson()) : null;
            EmoteClip clip = model != null && skin.isAnimated() ? clip(skin) : null;
            return new Skin(texture, model, clip);
         }
      } else {
         return null;
      }
   }

   private static @Nullable EmoteClip clip(ShieldSkinCosmetic skin) {
      return CLIPS.get(skin.id() + "#" + skin.animationJson().hashCode(), () -> EmoteClip.parse(skin.animationJson()));
   }

   private static @Nullable PlayerCosmetics cosmeticsFor(class_1657 player) {
      PlayerCosmetics cosmetics = (PlayerCosmetics)TgClientCoreClient.cache().get(player.method_5667(), player.method_5477().getString()).orElse((Object)null);
      class_310 mc = class_310.method_1551();
      if (!(player instanceof CosmeticPreviewPlayer) && (mc.field_1724 == null || !player.method_5667().equals(mc.field_1724.method_5667()))) {
         return cosmetics;
      } else {
         TgClientCoreClient.localEquip().syncFromBackend(cosmetics);
         return TgClientCoreClient.localCosmeticsForRender();
      }
   }

   @Environment(EnvType.CLIENT)
   public static record Skin(class_2960 texture, @Nullable CosmeticModel model, @Nullable EmoteClip clip) {
   }
}
