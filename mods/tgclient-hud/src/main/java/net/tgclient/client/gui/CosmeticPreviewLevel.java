package net.tgclient.client.gui;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11653;
import net.minecraft.class_12199;
import net.minecraft.class_1267;
import net.minecraft.class_1937;
import net.minecraft.class_2535;
import net.minecraft.class_2598;
import net.minecraft.class_2874;
import net.minecraft.class_310;
import net.minecraft.class_338;
import net.minecraft.class_437;
import net.minecraft.class_5455;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_642;
import net.minecraft.class_6880;
import net.minecraft.class_6885;
import net.minecraft.class_7134;
import net.minecraft.class_7225;
import net.minecraft.class_7701;
import net.minecraft.class_7887;
import net.minecraft.class_7924;
import net.minecraft.class_7975;
import net.minecraft.class_8675;
import net.minecraft.class_9782;

@Environment(EnvType.CLIENT)
final class CosmeticPreviewLevel {
   private CosmeticPreviewLevel() {
   }

   static GameProfile profile(Object result) {
      return result == null ? null : ((ProfileResult)result).profile();
   }

   static class_7225.class_7874 lookup() {
      return class_7887.method_46817();
   }

   static class_638 create(class_310 client, class_5455.class_6890 access, GameProfile profile) {
      class_8675 cookie = new class_8675(new class_11653(), profile, (class_7975)null, access, class_7701.field_40183, "", (class_642)null, (class_437)null, Map.of(), (class_338.class_9477)null, Map.of(), class_9782.field_51977, Map.of(), false);
      class_634 connection = new class_634(client, new class_2535(class_2598.field_11942), cookie);
      class_2874 source = (class_2874)access.method_30530(class_7924.field_41241).method_46747(class_7134.field_37666).comp_349();
      class_2874 dimension = new class_2874(true, false, false, source.comp_646(), source.comp_651(), source.comp_652(), source.comp_653(), source.comp_654(), 1.0F, source.comp_847(), source.comp_5220(), source.comp_5221(), class_12199.field_63724, class_6885.method_40246(new class_6880[0]));
      return new class_638(connection, new class_638.class_5271(class_1267.field_5802, false, false), class_1937.field_25179, class_6880.method_40223(dimension), 2, 2, client.field_1769, false, 0L, 63);
   }
}
