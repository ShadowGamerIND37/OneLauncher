package net.tgclient.core.data;

public enum PetAnimationState {
   IDLE("idle"),
   RUN("run"),
   FLY("fly"),
   SWIM("swim");

   private final String clipName;

   private PetAnimationState(String clipName) {
      this.clipName = clipName;
   }

   public String clipName() {
      return this.clipName;
   }

   // $FF: synthetic method
   private static PetAnimationState[] $values() {
      return new PetAnimationState[]{IDLE, RUN, FLY, SWIM};
   }
}
