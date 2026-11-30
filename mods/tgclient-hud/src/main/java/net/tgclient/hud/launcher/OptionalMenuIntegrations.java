package net.tgclient.hud.launcher;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.client.account.AccountSwitcher;
import net.tgclient.client.account.FriendsScreen;
import net.tgclient.client.gui.CosmeticsScreen;
import net.tgclient.hud.TgClientHUDClient;
import net.minecraft.class_124;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_370;
import net.minecraft.class_403;
import net.minecraft.class_410;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_370.class_9037;

@Environment(EnvType.CLIENT)
public final class OptionalMenuIntegrations {
   private static final String MOD_MENU_ID = "modmenu";
   private static final String FLASHBACK_ID = "flashback";
   private static final String MOD_MENU_API = "com.terraformersmc.modmenu.api.ModMenuApi";
   private static final String FLASHBACK_MAIN = "com.moulberry.flashback.Flashback";
   private static final String FLASHBACK_REPLAY_SCREEN = "com.moulberry.flashback.screen.select_replay.SelectReplayScreen";
   private static final boolean MOD_MENU_LOADED = FabricLoader.getInstance().isModLoaded("modmenu");
   private static final boolean FLASHBACK_LOADED = FabricLoader.getInstance().isModLoaded("flashback");
   private static Boolean modMenuAvailable;
   private static Method modMenuCreateScreenMethod;
   private static Boolean flashbackReplaysAvailable;
   private static Method flashbackIncompatibleModsMethod;
   private static Constructor<?> flashbackReplayScreenConstructor;
   private static Boolean flashbackRecordingAvailable;
   private static Class<?> flashbackClass;
   private static Field flashbackRecorderField;
   private static Method flashbackIsInReplayMethod;
   private static Method flashbackStartRecordingMethod;
   private static Method flashbackFinishRecordingMethod;
   private static Method flashbackPauseRecordingMethod;
   private static Method flashbackCancelRecordingMethod;
   private static Method recorderIsPausedMethod;

   private OptionalMenuIntegrations() {
   }

   public static boolean openMenuAction(String action, class_437 parent) {
      class_310 mc = class_310.method_1551();
      switch (action) {
         case "profile":
            AccountSwitcher.open(parent);
            return true;
         case "store":
         case "pause_store":
         case "coins":
         case "shop":
            mc.method_1507(new class_403(() -> mc.method_1507(parent), class_2561.method_43470("TgClient Store"), class_2561.method_43470("The store will be available soon.")));
            return true;
         case "skins":
            mc.method_1507(new CosmeticsScreen());
            return true;
         case "chat":
            FriendsScreen.open(parent);
            return true;
         case "camera":
            File screenshots = new File(mc.field_1697, "screenshots");
            class_156.method_668().method_672(screenshots.isDirectory() ? screenshots : mc.field_1697);
            return true;
         default:
            return false;
      }
   }

   public static boolean isModMenuAvailable() {
      if (!MOD_MENU_LOADED) {
         return false;
      } else if (modMenuAvailable != null) {
         return modMenuAvailable;
      } else {
         try {
            Class<?> api = loadOptionalClass("com.terraformersmc.modmenu.api.ModMenuApi");
            modMenuCreateScreenMethod = requireStaticMethod(api, "createModsScreen", class_437.class, class_437.class);
            modMenuAvailable = true;
         } catch (Throwable error) {
            disableModMenu("the expected screen API is unavailable", error);
         }

         return Boolean.TRUE.equals(modMenuAvailable);
      }
   }

   public static boolean isFlashbackReplaysAvailable() {
      if (!FLASHBACK_LOADED) {
         return false;
      } else if (flashbackReplaysAvailable != null) {
         return flashbackReplaysAvailable;
      } else {
         try {
            Class<?> mainClass = flashbackClass();
            flashbackIncompatibleModsMethod = requireStaticMethod(mainClass, "getReplayIncompatibleMods", List.class);
            Class<?> replayScreenClass = loadOptionalClass("com.moulberry.flashback.screen.select_replay.SelectReplayScreen");
            if (!class_437.class.isAssignableFrom(replayScreenClass)) {
               throw new NoSuchMethodException("Flashback replay selector is not a Minecraft screen");
            }

            flashbackReplayScreenConstructor = replayScreenClass.getConstructor(class_437.class);
            requireFlashbackResource("icon_pixelated.png");
            flashbackReplaysAvailable = true;
         } catch (Throwable error) {
            disableFlashbackReplays("the expected replay API or icon is unavailable", error);
         }

         return Boolean.TRUE.equals(flashbackReplaysAvailable);
      }
   }

   public static boolean isFlashbackRecordingAvailable() {
      if (!FLASHBACK_LOADED) {
         return false;
      } else if (flashbackRecordingAvailable != null) {
         return flashbackRecordingAvailable;
      } else {
         try {
            Class<?> mainClass = flashbackClass();
            flashbackRecorderField = mainClass.getField("RECORDER");
            if (!Modifier.isStatic(flashbackRecorderField.getModifiers())) {
               throw new NoSuchFieldException("Flashback.RECORDER is no longer static");
            }

            recorderIsPausedMethod = requireInstanceMethod(flashbackRecorderField.getType(), "isPaused", Boolean.TYPE);
            flashbackIsInReplayMethod = requireStaticMethod(mainClass, "isInReplay", Boolean.TYPE);
            flashbackStartRecordingMethod = requireStaticMethod(mainClass, "startRecordingReplay", Void.TYPE);
            flashbackFinishRecordingMethod = requireStaticMethod(mainClass, "finishRecordingReplay", Void.TYPE);
            flashbackPauseRecordingMethod = requireStaticMethod(mainClass, "pauseRecordingReplay", Void.TYPE, Boolean.TYPE);
            flashbackCancelRecordingMethod = requireStaticMethod(mainClass, "cancelRecordingReplay", Void.TYPE);
            requireFlashbackResource("icon_pixelated_start.png");
            requireFlashbackResource("icon_pixelated_finish.png");
            requireFlashbackResource("icon_pixelated_pause.png");
            requireFlashbackResource("icon_pixelated_cancel.png");
            flashbackRecordingAvailable = true;
         } catch (Throwable error) {
            disableFlashbackRecording("the expected recording API or icons are unavailable", error);
         }

         return Boolean.TRUE.equals(flashbackRecordingAvailable);
      }
   }

   public static boolean openModMenu(class_437 parent) {
      if (!isModMenuAvailable()) {
         return openInstalledMods(parent, 0);
      } else {
         try {
            Object result = modMenuCreateScreenMethod.invoke((Object)null, parent);
            if (result instanceof class_437) {
               class_437 screen = (class_437)result;
               class_310.method_1551().method_1507(screen);
               return true;
            } else {
               throw new IllegalStateException("Mod Menu returned a non-screen result");
            }
         } catch (Throwable error) {
            disableModMenu("opening the Mods screen failed", error);
            reportFailure("Mod Menu", "Using the built-in installed-mods list", error);
            return openInstalledMods(parent, 0);
         }
      }
   }

   private static boolean openInstalledMods(class_437 parent, int page) {
      List<String> mods = FabricLoader.getInstance().getAllMods().stream().map((mod) -> {
         String var10000 = mod.getMetadata().getName();
         return var10000 + " (" + mod.getMetadata().getId() + ") " + mod.getMetadata().getVersion().getFriendlyString();
      }).sorted().toList();
      int pages = Math.max(1, (mods.size() + 7) / 8);
      int start = page * 8;
      class_310.method_1551().method_1507(new class_410((next) -> {
         if (next) {
            openInstalledMods(parent, (page + 1) % pages);
         } else {
            class_310.method_1551().method_1507(parent);
         }

      }, class_2561.method_43470("Installed Mods — " + (page + 1) + "/" + pages), class_2561.method_43470(String.join("\n", mods.subList(start, Math.min(start + 8, mods.size())))), class_2561.method_43470("Next page"), class_2561.method_43470("Back")));
      return true;
   }

   public static boolean openFlashbackReplays(class_437 parent) {
      if (!isFlashbackReplaysAvailable()) {
         return false;
      } else {
         try {
            class_310 minecraft = class_310.method_1551();
            List<String> incompatibleMods = (List)flashbackIncompatibleModsMethod.invoke((Object)null);
            if (!minecraft.method_74187() && incompatibleMods != null && !incompatibleMods.isEmpty()) {
               String mods = String.join(", ", incompatibleMods);
               class_2561 description = class_2561.method_43471("flashback.incompatible_with_viewing_description").method_10852(class_2561.method_43470(mods).method_27692(class_124.field_1061));
               minecraft.method_1507(new class_403(() -> minecraft.method_1507(parent), class_2561.method_43471("flashback.incompatible_with_viewing"), description));
               return true;
            } else {
               Object result = flashbackReplayScreenConstructor.newInstance(parent);
               if (result instanceof class_437) {
                  class_437 screen = (class_437)result;
                  minecraft.method_1507(screen);
                  return true;
               } else {
                  throw new IllegalStateException("Flashback returned a non-screen replay selector");
               }
            }
         } catch (Throwable error) {
            disableFlashbackReplays("opening the replay selector failed", error);
            reportFailure("Flashback", "The incompatible Replays button was disabled", error);
            return false;
         }
      }
   }

   public static FlashbackRecordingState getFlashbackRecordingState() {
      if (!isFlashbackRecordingAvailable()) {
         return OptionalMenuIntegrations.FlashbackRecordingState.HIDDEN;
      } else {
         try {
            if ((Boolean)flashbackIsInReplayMethod.invoke((Object)null)) {
               return OptionalMenuIntegrations.FlashbackRecordingState.HIDDEN;
            } else {
               Object recorder = flashbackRecorderField.get((Object)null);
               if (recorder == null) {
                  return OptionalMenuIntegrations.FlashbackRecordingState.READY;
               } else {
                  Method isPaused = recorderIsPausedMethod;
                  if (!isPaused.getDeclaringClass().isInstance(recorder)) {
                     isPaused = requireInstanceMethod(recorder.getClass(), "isPaused", Boolean.TYPE);
                     recorderIsPausedMethod = isPaused;
                  }

                  return (Boolean)isPaused.invoke(recorder) ? OptionalMenuIntegrations.FlashbackRecordingState.PAUSED : OptionalMenuIntegrations.FlashbackRecordingState.RECORDING;
               }
            }
         } catch (Throwable error) {
            disableFlashbackRecording("reading the recording state failed", error);
            return OptionalMenuIntegrations.FlashbackRecordingState.HIDDEN;
         }
      }
   }

   public static boolean startFlashbackRecording() {
      return !isFlashbackRecordingAvailable() ? false : invokeFlashbackAndClosePause(flashbackStartRecordingMethod);
   }

   public static boolean finishFlashbackRecording() {
      return !isFlashbackRecordingAvailable() ? false : invokeFlashbackAndClosePause(flashbackFinishRecordingMethod);
   }

   public static boolean pauseFlashbackRecording(boolean paused) {
      return !isFlashbackRecordingAvailable() ? false : invokeFlashbackAndClosePause(flashbackPauseRecordingMethod, paused);
   }

   public static boolean confirmCancelFlashbackRecording() {
      if (!isFlashbackRecordingAvailable()) {
         return false;
      } else {
         try {
            class_310 minecraft = class_310.method_1551();
            minecraft.method_1507(new class_410((confirmed) -> {
               if (confirmed) {
                  if (invokeFlashback(flashbackCancelRecordingMethod)) {
                     minecraft.method_1507((class_437)null);
                  }
               } else {
                  minecraft.method_1507(new class_433(true));
               }

            }, class_2561.method_43471("flashback.confirm_cancel_recording"), class_2561.method_43471("flashback.confirm_cancel_recording_description")));
            return true;
         } catch (Throwable error) {
            disableFlashbackRecording("opening the cancel confirmation failed", error);
            reportFailure("Flashback", "The incompatible recording buttons were disabled", error);
            return false;
         }
      }
   }

   private static boolean invokeFlashbackAndClosePause(Method method, Object... arguments) {
      if (!invokeFlashback(method, arguments)) {
         return false;
      } else {
         class_310.method_1551().method_1507((class_437)null);
         return true;
      }
   }

   private static boolean invokeFlashback(Method method, Object... arguments) {
      if (!isFlashbackRecordingAvailable()) {
         return false;
      } else {
         try {
            method.invoke((Object)null, arguments);
            return true;
         } catch (Throwable error) {
            disableFlashbackRecording("performing a recording action failed", error);
            reportFailure("Flashback", "The incompatible recording buttons were disabled", error);
            return false;
         }
      }
   }

   private static Class<?> flashbackClass() throws ClassNotFoundException {
      if (flashbackClass == null) {
         flashbackClass = loadOptionalClass("com.moulberry.flashback.Flashback");
      }

      return flashbackClass;
   }

   private static Class<?> loadOptionalClass(String className) throws ClassNotFoundException {
      return Class.forName(className, false, OptionalMenuIntegrations.class.getClassLoader());
   }

   private static Method requireStaticMethod(Class<?> owner, String name, Class<?> returnType, Class<?>... parameterTypes) throws ReflectiveOperationException {
      Method method = owner.getMethod(name, parameterTypes);
      if (Modifier.isStatic(method.getModifiers()) && returnType.isAssignableFrom(method.getReturnType())) {
         return method;
      } else {
         String var10002 = owner.getName();
         throw new NoSuchMethodException(var10002 + "." + name + " has an incompatible signature");
      }
   }

   private static Method requireInstanceMethod(Class<?> owner, String name, Class<?> returnType, Class<?>... parameterTypes) throws ReflectiveOperationException {
      Method method = owner.getMethod(name, parameterTypes);
      if (!Modifier.isStatic(method.getModifiers()) && returnType.isAssignableFrom(method.getReturnType())) {
         return method;
      } else {
         String var10002 = owner.getName();
         throw new NoSuchMethodException(var10002 + "." + name + " has an incompatible signature");
      }
   }

   private static void requireFlashbackResource(String path) {
      class_2960 id = class_2960.method_60655("flashback", path);
      if (class_310.method_1551().method_1478().method_14486(id).isEmpty()) {
         throw new IllegalStateException("Missing Flashback resource " + String.valueOf(id));
      }
   }

   private static void disableModMenu(String reason, Throwable error) {
      modMenuAvailable = false;
      logDisabled("Mod Menu", reason, error);
   }

   private static void disableFlashbackReplays(String reason, Throwable error) {
      flashbackReplaysAvailable = false;
      logDisabled("Flashback replay", reason, error);
   }

   private static void disableFlashbackRecording(String reason, Throwable error) {
      flashbackRecordingAvailable = false;
      logDisabled("Flashback recording", reason, error);
   }

   private static void logDisabled(String integration, String reason, Throwable error) {
      TgClientHUDClient.LOGGER.warn("Disabled optional {} integration because {}", new Object[]{integration, reason, unwrap(error)});
   }

   private static Throwable unwrap(Throwable error) {
      if (error instanceof InvocationTargetException invocation) {
         if (invocation.getCause() != null) {
            return invocation.getCause();
         }
      }

      return error;
   }

   private static void reportFailure(String integration, String message, Throwable error) {
      TgClientHUDClient.LOGGER.error("{} integration failed: {}", new Object[]{integration, message, unwrap(error)});
      class_310 minecraft = class_310.method_1551();
      class_370.method_27024(minecraft.method_1566(), class_9037.field_47588, class_2561.method_43470(integration), class_2561.method_43470(message));
   }

   // $FF: synthetic method
   private static void lambda$openMenuAction$1(class_310 mc, class_437 parent) {
      mc.method_1507(parent);
   }

   @Environment(EnvType.CLIENT)
   public static enum FlashbackRecordingState {
      HIDDEN,
      READY,
      RECORDING,
      PAUSED;

      // $FF: synthetic method
      private static FlashbackRecordingState[] $values() {
         return new FlashbackRecordingState[]{HIDDEN, READY, RECORDING, PAUSED};
      }
   }
}
