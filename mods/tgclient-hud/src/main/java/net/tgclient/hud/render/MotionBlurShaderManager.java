package net.tgclient.hud.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.mixin.client.PostChainAccessor;
import net.tgclient.hud.mixin.client.PostPassAccessor;
import net.tgclient.hud.mixin.client.ShaderManagerAccessor;
import net.tgclient.hud.modules.impl.render.MotionBlurModule;
import net.minecraft.class_10151;
import net.minecraft.class_279;
import net.minecraft.class_283;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5498;
import net.minecraft.class_9922;
import net.minecraft.class_9960;
import org.joml.Matrix4f;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

@Environment(EnvType.CLIENT)
public class MotionBlurShaderManager {
   private static long lastNano;
   private static float currentFPS;
   private static int sampleAmount = 100;
   private static final Matrix4f tempMvInverse = new Matrix4f();
   private static final Matrix4f tempProjInverse = new Matrix4f();
   private static final Matrix4f tempPrevModelView = new Matrix4f();
   private static final Matrix4f tempPrevProjection = new Matrix4f();
   private static float camDX;
   private static float camDY;
   private static float camDZ;
   private static final Matrix4f scratchMatrix = new Matrix4f();
   private static GpuBuffer motionBlurUBO;
   private static final int UBO_SIZE = 304;
   private static boolean loadErrorLogged;
   private static class_279 cachedProcessor;
   private static Method createBufferMethod;
   private static class_9922 frameAllocator;
   private static long lastMonitorHandle;
   private static int lastRefreshRate = 60;
   private static long lastCheckTime;
   private static final long CHECK_INTERVAL_NS = 1000000000L;

   public static void captureAllocator(class_9922 allocator) {
      frameAllocator = allocator;
   }

   public static void applyMotionBlur() {
      try {
         long now = System.nanoTime();
         float deltaTime = (float)(now - lastNano) / 1.0E9F;
         lastNano = now;
         if (deltaTime > 0.0F && deltaTime < 1.0F) {
            currentFPS = 1.0F / deltaTime;
         } else {
            currentFPS = 0.0F;
         }

         MotionBlurModule module = getModule();
         if (module != null && module.isEnabled() && module.getStrength() != 0.0F) {
            applyMotionBlurInternal(module);
            return;
         }
      } finally {
         frameAllocator = null;
      }

   }

   private static MotionBlurModule getModule() {
      ModuleManager mm = ModuleManager.getInstance();
      return mm == null ? null : (MotionBlurModule)mm.getModule(MotionBlurModule.class);
   }

   private static void applyMotionBlurInternal(MotionBlurModule module) {
      class_310 client = class_310.method_1551();
      updateDisplayInfo();
      int displayRefreshRate = lastRefreshRate;
      float baseStrength = module.getStrength();
      float scaledStrength = baseStrength;
      sampleAmount = 100;
      if (module.isRefreshRateScaling()) {
         float fpsOverRefresh = displayRefreshRate > 0 ? currentFPS / (float)displayRefreshRate : 1.0F;
         if (fpsOverRefresh < 1.0F) {
            fpsOverRefresh = 1.0F;
         }

         scaledStrength = baseStrength * fpsOverRefresh;
         if (fpsOverRefresh > 1.0F) {
            sampleAmount = (int)(100.0F * fpsOverRefresh);
         }
      }

      if (frameAllocator != null) {
         class_279 processor = getProcessor(client);
         if (processor != null) {
            replaceUniformBuffer(processor, scaledStrength, (float)client.method_1522().field_1482, (float)client.method_1522().field_1481, module.getBlurAlgorithmOrdinal());
            processor.method_1258(client.method_1522(), frameAllocator);
         }
      }
   }

   private static class_279 getProcessor(class_310 client) {
      try {
         class_10151.class_10170 cache = ((ShaderManagerAccessor)client.method_62887()).getCompilationCache();
         if (cache == null) {
            cachedProcessor = null;
            return null;
         } else {
            class_279 processor = cache.method_63523(class_2960.method_60655("tgclient-hud", "motion_blur"), class_9960.field_53902);
            if (processor != cachedProcessor) {
               cachedProcessor = processor;
               motionBlurUBO = null;
            }

            loadErrorLogged = false;
            return cachedProcessor;
         }
      } catch (Exception e) {
         if (!loadErrorLogged) {
            System.err.println("[TgClientHUD] Failed to load motion blur shader: " + e.getMessage());
            loadErrorLogged = true;
         }

         cachedProcessor = null;
         return null;
      }
   }

   private static void replaceUniformBuffer(class_279 processor, float blendFactor, float viewW, float viewH, int blurAlgorithm) {
      List<class_283> passes = ((PostChainAccessor)processor).getPasses();
      if (!passes.isEmpty()) {
         Map<String, GpuBuffer> uniformBuffers = ((PostPassAccessor)passes.getFirst()).getCustomUniforms();
         if (uniformBuffers.containsKey("MotionBlurUniforms")) {
            if (motionBlurUBO == null) {
               motionBlurUBO = createBufferCompat();
            }

            GpuBuffer old = (GpuBuffer)uniformBuffers.put("MotionBlurUniforms", motionBlurUBO);
            if (old != null && old != motionBlurUBO) {
               old.close();
            }

            GpuBuffer.MappedView view = RenderSystem.getDevice().createCommandEncoder().mapBuffer(motionBlurUBO, false, true);

            try {
               Std140Builder builder = Std140Builder.intoBuffer(view.data());
               builder.putMat4f(tempMvInverse);
               builder.putMat4f(tempProjInverse);
               builder.putMat4f(tempPrevModelView);
               builder.putMat4f(tempPrevProjection);
               builder.putVec3(camDX, camDY, camDZ);
               builder.putVec2(viewW, viewH);
               builder.putFloat(blendFactor);
               builder.putInt(sampleAmount);
               builder.putInt(blurAlgorithm);
               builder.putInt(1);
            } catch (Throwable var12) {
               if (view != null) {
                  try {
                     view.close();
                  } catch (Throwable var11) {
                     var12.addSuppressed(var11);
                  }
               }

               throw var12;
            }

            if (view != null) {
               view.close();
            }

         }
      }
   }

   private static GpuBuffer createBufferCompat() {
      Object device = RenderSystem.getDevice();
      Supplier<String> name = () -> "tgclient-hud:MotionBlurUniforms";

      try {
         if (createBufferMethod == null) {
            createBufferMethod = device.getClass().getMethod("createBuffer", Supplier.class, Integer.TYPE, Long.TYPE);
         }

         return (GpuBuffer)createBufferMethod.invoke(device, name, 130, 304L);
      } catch (NoSuchMethodException var3) {
         throw new RuntimeException("[TgClientHUD] No compatible createBuffer found on " + String.valueOf(device.getClass()));
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException("[TgClientHUD] createBuffer failed", e);
      }
   }

   public static boolean isEnabled() {
      MotionBlurModule module = getModule();
      return module != null && module.isEnabled() && module.getStrength() != 0.0F;
   }

   public static void setFrameMotionBlur(Matrix4f modelView, Matrix4f prevModelView, Matrix4f projection, Matrix4f prevProjection, float dx, float dy, float dz) {
      if (isEnabled()) {
         tempMvInverse.set(scratchMatrix.set(modelView).invert());
         tempProjInverse.set(scratchMatrix.set(projection).invert());
         tempPrevModelView.set(prevModelView);
         tempPrevProjection.set(prevProjection);
         camDX = dx;
         camDY = dy;
         camDZ = dz;
      }
   }

   public static boolean shouldExcludeEntities() {
      MotionBlurModule module = getModule();
      if (module != null && module.isEnabled()) {
         boolean var10000;
         switch (module.getExcludeEntities()) {
            case "Always" -> var10000 = true;
            case "Third Person" -> var10000 = class_310.method_1551().field_1690.method_31044() != class_5498.field_26664;
            default -> var10000 = false;
         }

         return var10000;
      } else {
         return false;
      }
   }

   private static void updateDisplayInfo() {
      long now = System.nanoTime();
      if (now - lastCheckTime >= 1000000000L) {
         lastCheckTime = now;
         class_310 client = class_310.method_1551();
         long window = client.method_22683().method_4490();
         long monitor = GLFW.glfwGetWindowMonitor(window);
         if (monitor == 0L) {
            monitor = getMonitorFromWindowPosition(window, client.method_22683().method_4480(), client.method_22683().method_4507());
         }

         if (monitor != lastMonitorHandle) {
            GLFWVidMode vidMode = GLFW.glfwGetVideoMode(monitor);
            lastRefreshRate = vidMode != null ? vidMode.refreshRate() : 60;
            lastMonitorHandle = monitor;
         }

      }
   }

   private static long getMonitorFromWindowPosition(long window, int windowWidth, int windowHeight) {
      int[] winX = new int[1];
      int[] winY = new int[1];
      GLFW.glfwGetWindowPos(window, winX, winY);
      int windowCenterX = winX[0] + windowWidth / 2;
      int windowCenterY = winY[0] + windowHeight / 2;
      long monitorResult = GLFW.glfwGetPrimaryMonitor();
      PointerBuffer monitors = GLFW.glfwGetMonitors();
      if (monitors != null) {
         for(int i = 0; i < monitors.limit(); ++i) {
            long m = monitors.get(i);
            int[] mx = new int[1];
            int[] my = new int[1];
            GLFW.glfwGetMonitorPos(m, mx, my);
            GLFWVidMode mode = GLFW.glfwGetVideoMode(m);
            if (mode != null) {
               int mw = mode.width();
               int mh = mode.height();
               if (windowCenterX >= mx[0] && windowCenterX < mx[0] + mw && windowCenterY >= my[0] && windowCenterY < my[0] + mh) {
                  monitorResult = m;
                  break;
               }
            }
         }
      }

      return monitorResult;
   }
}
