package de.vigo.becull.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.vigo.becull.BlockEntityCulling;
import de.vigo.becull.OcclusionManager;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @WrapOperation(
            method = "tryExtractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/blockentity/BlockEntityRenderer;shouldRender(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/phys/Vec3;)Z"
            )
    )
    private boolean becull$cull(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity, Vec3 cameraPos,
                                Operation<Boolean> original) {
        return !BlockEntityCulling.shouldCull(renderer, blockEntity, cameraPos)
                && !OcclusionManager.isOccluded(renderer, blockEntity)
                && original.call(renderer, blockEntity, cameraPos);
    }
}
