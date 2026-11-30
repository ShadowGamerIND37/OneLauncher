package net.tgclient.client.gui;

import java.io.ByteArrayInputStream;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.equip.CosmeticAssetWork;
import net.minecraft.class_1011;
import net.minecraft.class_310;

@Environment(EnvType.CLIENT)
public final class CosmeticImageDecode {
   private CosmeticImageDecode() {
   }

   public static boolean submit(byte[] png, Consumer<class_1011> upload, Consumer<Exception> failed) {
      return CosmeticAssetWork.submit(() -> {
         class_1011 image;
         try {
            CosmeticAssetWork.validatePng(png);
            image = class_1011.method_4309(new ByteArrayInputStream(png));
         } catch (Exception failure) {
            failed.accept(failure);
            return;
         }

         class_310.method_1551().execute(() -> upload.accept(image));
      });
   }
}
