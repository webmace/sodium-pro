package de.vigo.becull.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.vigo.becull.BlockEntityCulling;
import de.vigo.becull.OcclusionManager;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin {
    @Shadow
    private ClientLevel level;

    @WrapOperation(
            method = "extract",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;extractVisibleEntities(Lnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/renderer/state/level/LevelRenderState;)V"
            )
    )
    private void becull$entityPass(LevelExtractor self, Camera camera, Frustum frustum, DeltaTracker deltaTracker,
                                   LevelRenderState renderState, Operation<Void> original) {
        OcclusionManager.beginPass(level, camera.position());
        try {
            original.call(self, camera, frustum, deltaTracker, renderState);
        } finally {
            OcclusionManager.endPass();
        }
    }

    @WrapOperation(
            method = "extract",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;extractVisibleBlockEntities(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/state/level/LevelRenderState;)V"
            )
    )
    private void becull$blockEntityPass(LevelExtractor self, Camera camera, float partialTick,
                                        LevelRenderState renderState, Operation<Void> original) {
        BlockEntityCulling.begin(camera.getCullFrustum());
        OcclusionManager.beginPass(level, camera.position());
        try {
            original.call(self, camera, partialTick, renderState);
        } finally {
            OcclusionManager.endPass();
            BlockEntityCulling.end();
        }
    }
}
