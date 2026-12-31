package de.vigo.sodiumpro.mixin.light;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.vigo.sodiumpro.engine.LightChunkCache;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.SkyLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SkyLightEngine.class)
public abstract class SkyLightEngineMixin {
    // Vanilla schlaegt den Chunk hier bei jedem Aufruf neu nach, bis zu fuenfmal pro Block.
    @WrapOperation(
            method = "getChunkSources",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/chunk/LightChunkGetter;getChunkForLighting(II)Lnet/minecraft/world/level/chunk/LightChunk;"
            )
    )
    private LightChunk sodiumpro$cachedChunk(LightChunkGetter source, int chunkX, int chunkZ, Operation<LightChunk> original) {
        return ((LightChunkCache.Holder) this).sodiumpro$chunkCache()
                .get((x, z) -> original.call(source, x, z), chunkX, chunkZ);
    }
}
