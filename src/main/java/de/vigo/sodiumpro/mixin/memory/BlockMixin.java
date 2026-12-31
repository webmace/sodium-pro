package de.vigo.sodiumpro.mixin.memory;

import de.vigo.sodiumpro.engine.ShapeCacheManager;
import java.util.function.Function;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Block.class)
public abstract class BlockMixin {
    // Hier legen Bloecke beim Laden ihre Hitbox-Formen fuer jeden Zustand an.
    @ModifyVariable(
            method = {
                    "getShapeForEachState(Ljava/util/function/Function;)Ljava/util/function/Function;",
                    "getShapeForEachState(Ljava/util/function/Function;[Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/util/function/Function;"
            },
            at = @At("HEAD"),
            argsOnly = true
    )
    private Function<BlockState, VoxelShape> sodiumpro$shareHitboxes(Function<BlockState, VoxelShape> shapeCalculator) {
        return state -> ShapeCacheManager.share(shapeCalculator.apply(state));
    }
}
