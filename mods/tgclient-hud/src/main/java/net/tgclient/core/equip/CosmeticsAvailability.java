package net.tgclient.core.equip;

public final class CosmeticsAvailability {
   public static final boolean AVAILABLE = !Boolean.getBoolean("tgclient.cosmetics.disabled");
   public static final String MESSAGE = "Cosmetics are disabled by tgclient.cosmetics.disabled.";

   private CosmeticsAvailability() {
   }
}
