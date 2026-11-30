package net.tgclient.core.data;

import java.util.List;

public record PlayerCosmetics(List<ModelCosmetic> hats, List<ModelCosmetic> face, List<ModelCosmetic> arm, List<ModelCosmetic> boots, List<ModelCosmetic> back, List<ShieldSkinCosmetic> shields, List<WingCosmetic> wings, CapeCosmetic cape, List<PetCosmetic> pets, List<AuraCosmetic> auras, List<EmoteCosmetic> emotes) {
   public PlayerCosmetics(List<ModelCosmetic> hats, List<ModelCosmetic> face, List<ModelCosmetic> arm, List<ModelCosmetic> boots, List<ModelCosmetic> back, List<ShieldSkinCosmetic> shields, List<WingCosmetic> wings, CapeCosmetic cape, List<PetCosmetic> pets, List<AuraCosmetic> auras, List<EmoteCosmetic> emotes) {
      hats = first(hats);
      face = first(face);
      arm = first(arm);
      boots = first(boots);
      back = first(back);
      shields = first(shields);
      wings = first(wings);
      pets = first(pets);
      auras = first(auras);
      emotes = first(emotes);
      this.hats = hats;
      this.face = face;
      this.arm = arm;
      this.boots = boots;
      this.back = back;
      this.shields = shields;
      this.wings = wings;
      this.cape = cape;
      this.pets = pets;
      this.auras = auras;
      this.emotes = emotes;
   }

   private static <T> List<T> first(List<T> items) {
      return items.isEmpty() ? List.of() : List.of(items.getFirst());
   }

   public static PlayerCosmetics emptyInstance() {
      return new PlayerCosmetics(List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), (CapeCosmetic)null, List.of(), List.of(), List.of());
   }

   public boolean isEmpty() {
      return this.hats.isEmpty() && this.face.isEmpty() && this.arm.isEmpty() && this.boots.isEmpty() && this.back.isEmpty() && this.shields.isEmpty() && this.wings.isEmpty() && this.cape == null && this.pets.isEmpty() && this.auras.isEmpty() && this.emotes.isEmpty();
   }
}
