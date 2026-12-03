package pl.smpessentials;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.class_11327;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_268;
import net.minecraft.class_310;
import net.minecraft.class_338;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import net.minecraft.class_9276;
import net.minecraft.class_9288;

public class Compat {
   public static class_437 screen() {
      return class_310.method_1551().field_1755;
   }

   public static void closeScreen() {
      class_310.method_1551().method_1507((class_437)null);
   }

   public static class_338 chat() {
      return class_310.method_1551().field_1705.method_1743();
   }

   public static boolean hudHidden() {
      return class_310.method_1551().field_1690.field_1842;
   }

   public static void overlay(class_1657 player, class_2561 message) {
      player.method_7353(message, true);
   }

   public static boolean keyDown(int key) {
      return class_3675.method_15987(class_310.method_1551().method_22683(), key);
   }

   public static void resizeGui() {
      class_310.method_1551().method_15993();
   }

   public static class_11327 waypointStyles() {
      return class_310.method_1551().method_71267();
   }

   public static Integer teamColor(class_268 team) {
      return team.method_1202().method_532();
   }

   public static List<class_1799> filled(class_9288 contents) {
      List<class_1799> items = new ArrayList();
      Iterable<class_1799> var10000 = contents.method_59715();
      Objects.requireNonNull(items);
      var10000.forEach(items::add);
      return items;
   }

   public static List<class_1799> slots(class_9288 contents) {
      List<class_1799> items = new ArrayList();
      Stream<class_1799> var10000 = contents.method_57489().map(class_1799::method_7972);
      Objects.requireNonNull(items);
      var10000.forEach(items::add);
      return items;
   }

   public static List<class_1799> bundle(class_9276 contents) {
      List<class_1799> items = new ArrayList();
      Iterable<class_1799> var10000 = contents.method_59708();
      Objects.requireNonNull(items);
      var10000.forEach(items::add);
      return items;
   }
}
