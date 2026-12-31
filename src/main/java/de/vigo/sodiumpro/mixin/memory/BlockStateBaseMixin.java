package de.vigo.sodiumpro.mixin.memory;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.vigo.sodiumpro.engine.ShapeCacheManager;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    @ModifyExpressionValue(
            method = "initCache",
            at = {
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/level/block/Block;getOcclusionShape(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
                    ),
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/phys/shapes/VoxelShape;getFaceShape(Lnet/minecraft/core/Direction;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
                    )
            }
    )
    private VoxelShape sodiumpro$shareOcclusionShape(VoxelShape shape) {
        return ShapeCacheManager.share(shape);
    }
}
