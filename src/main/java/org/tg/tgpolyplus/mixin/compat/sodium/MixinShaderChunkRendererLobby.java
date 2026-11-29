package org.tg.tgpolyplus.mixin.compat.sodium;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//? if sodium && < 26.2 {
/*import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.gl.shader.GlProgram;
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.GlUniformFloat2v;
import net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface;
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.tg.tgpolyplus.client.lobby.LobbySodiumWave;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.ShaderChunkRenderer", remap = false)
public abstract class MixinShaderChunkRendererLobby {
    //? if sodium && < 26.2 {
    /*@Unique
    private static final Logger tgpolyplus$LOGGER = LogManager.getLogger("TGPolyPlus/Lobby");
    @Unique
    private static final String tgpolyplus$LOBBY_PATH = "tgpolyplus_lobby/block_layer_opaque";
    @Unique
    private static final String tgpolyplus$WAVE_UNIFORM = "u_PolyLobbyWave";

    @Unique
    private static boolean tgpolyplus$resolved;
    @Unique
    private static MethodHandle tgpolyplus$createShader;
    @Unique
    private static MethodHandle tgpolyplus$activeProgram;

    @Unique
    private final Map<ChunkShaderOptions, GlProgram<ChunkShaderInterface>> tgpolyplus$lobbyPrograms = new HashMap<>();
    @Unique
    private final Map<GlProgram<ChunkShaderInterface>, GlUniformFloat2v> tgpolyplus$waveUniforms = new IdentityHashMap<>();

    @Unique
    private static boolean tgpolyplus$resolve() {
        if (!tgpolyplus$resolved) {
            tgpolyplus$resolved = true;
            try {
                Method create = ShaderChunkRenderer.class.getDeclaredMethod("createShader", String.class, ChunkShaderOptions.class);
                create.setAccessible(true);
                Field active = ShaderChunkRenderer.class.getDeclaredField("activeProgram");
                active.setAccessible(true);
                MethodHandles.Lookup lookup = MethodHandles.lookup();
                tgpolyplus$activeProgram = lookup.unreflectGetter(active);
                tgpolyplus$createShader = lookup.unreflect(create);
            } catch (Throwable error) {
                tgpolyplus$createShader = null;
                tgpolyplus$activeProgram = null;
                LobbySodiumWave.fail("Sodium's ShaderChunkRenderer has no createShader(String, ChunkShaderOptions) or activeProgram", error);
            }
        }
        return tgpolyplus$createShader != null;
    }

    @Inject(method = "compileProgram(Lnet/caffeinemc/mods/sodium/client/render/chunk/shader/ChunkShaderOptions;)Lnet/caffeinemc/mods/sodium/client/gl/shader/GlProgram;", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void tgpolyplus$lobbyProgram(ChunkShaderOptions options, CallbackInfoReturnable<GlProgram<ChunkShaderInterface>> cir) {
        if (!LobbySodiumWave.active()) {
            return;
        }
        GlProgram<ChunkShaderInterface> program = this.tgpolyplus$lobbyPrograms.get(options);
        if (program == null) {
            program = this.tgpolyplus$buildLobbyProgram(options);
        }
        if (program != null) {
            cir.setReturnValue(program);
        }
    }

    @Unique
    @SuppressWarnings("unchecked")
    private GlProgram<ChunkShaderInterface> tgpolyplus$buildLobbyProgram(ChunkShaderOptions options) {
        if (!tgpolyplus$resolve()) {
            return null;
        }
        GlProgram<ChunkShaderInterface> program;
        GlUniformFloat2v wave;
        try {
            Object built = tgpolyplus$createShader.invoke((Object) this, tgpolyplus$LOBBY_PATH, options);
            program = (GlProgram<ChunkShaderInterface>) built;
            wave = program.bindUniformOptional(tgpolyplus$WAVE_UNIFORM, GlUniformFloat2v::new);
        } catch (Throwable error) {
            LobbySodiumWave.fail("building the lobby chunk program", error);
            return null;
        }
        if (wave == null || !LobbySodiumWave.active()) {
            program.delete();
            if (wave == null) {
                LobbySodiumWave.fail("the lobby chunk program has no " + tgpolyplus$WAVE_UNIFORM, null);
            }
            return null;
        }
        this.tgpolyplus$lobbyPrograms.put(options, program);
        this.tgpolyplus$waveUniforms.put(program, wave);
        tgpolyplus$LOGGER.info("Built Sodium lobby chunk program for pass {}", options.pass());
        return program;
    }

    @Inject(method = "begin", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void tgpolyplus$lobbyWave(CallbackInfo ci) {
        if (this.tgpolyplus$waveUniforms.isEmpty() || tgpolyplus$activeProgram == null) {
            return;
        }
        Object active;
        try {
            active = tgpolyplus$activeProgram.invoke((Object) this);
        } catch (Throwable error) {
            return;
        }
        GlUniformFloat2v wave = this.tgpolyplus$waveUniforms.get(active);
        if (wave != null) {
            wave.set(LobbySodiumWave.seconds(), LobbySodiumWave.aim());
        }
    }

    @Inject(method = "delete", at = @At("TAIL"), remap = false, require = 0, expect = 0)
    private void tgpolyplus$deleteLobbyPrograms(CallbackInfo ci) {
        this.tgpolyplus$lobbyPrograms.values().forEach(GlProgram::delete);
        this.tgpolyplus$lobbyPrograms.clear();
        this.tgpolyplus$waveUniforms.clear();
    }
    *///?}
}
