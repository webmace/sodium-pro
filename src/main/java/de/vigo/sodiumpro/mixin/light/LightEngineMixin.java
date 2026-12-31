package de.vigo.sodiumpro.mixin.light;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.vigo.sodiumpro.config.ModConfig;
import de.vigo.sodiumpro.engine.LightChecks;
import de.vigo.sodiumpro.engine.LightChunkCache;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightEngine.class)
public abstract class LightEngineMixin implements LightChunkCache.Holder {
    @Unique
    private final LightChunkCache sodiumpro$chunkCache = new LightChunkCache();

    @Override
    public LightChunkCache sodiumpro$chunkCache() {
        return sodiumpro$chunkCache;
    }

    @ModifyReturnValue(method = "hasDifferentLightProperties", at = @At("RETURN"))
    private static boolean sodiumpro$skipEquivalentStates(boolean different, BlockState oldState, BlockState newState) {
        return different && !(ModConfig.get().lightOptimization && LightChecks.isLightEquivalent(oldState, newState));
    }

    @Inject(method = "runLightUpdates", at = @At("HEAD"))
    private void sodiumpro$beginRun(CallbackInfoReturnable<Integer> cir) {
        if (ModConfig.get().lightOptimization) {
            sodiumpro$chunkCache.begin();
        }
    }

    @Inject(method = "runLightUpdates", at = @At("RETURN"))
    private void sodiumpro$endRun(CallbackInfoReturnable<Integer> cir) {
        sodiumpro$chunkCache.end();
    }

    // Greift erst, wenn der Chunk nicht in den zwei Vanilla-Plaetzen liegt.
    @WrapOperation(
            method = "getChunk",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/LightChunkGetter;getChunkForLighting(II)Lnet/minecraft/world/level/chunk/LightChunk;"
            )
    )
    private LightChunk sodiumpro$cachedChunk(LightChunkGetter source, int chunkX, int chunkZ, Operation<LightChunk> original) {
        return sodiumpro$chunkCache.get((x, z) -> original.call(source, x, z), chunkX, chunkZ);
    }
}
