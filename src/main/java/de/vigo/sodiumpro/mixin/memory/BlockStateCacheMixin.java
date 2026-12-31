package de.vigo.sodiumpro.mixin.memory;

import de.vigo.sodiumpro.engine.MemoryDeduplication;
import de.vigo.sodiumpro.engine.ShapeCacheManager;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase$Cache")
public abstract class BlockStateCacheMixin {
    @Shadow
    @Final
    @Mutable
    public VoxelShape collisionShape;

    @Shadow
    @Final
    @Mutable
    private boolean[] faceSturdy;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sodiumpro$shareCache(CallbackInfo ci) {
        collisionShape = ShapeCacheManager.share(collisionShape);
        faceSturdy = MemoryDeduplication.flags(faceSturdy);
    }
}
