package de.vigo.sodiumpro.mixin.logic;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import de.vigo.sodiumpro.config.ModConfig;
import de.vigo.sodiumpro.engine.RedstoneCache;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.CollectingNeighborUpdater;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CollectingNeighborUpdater.class)
public abstract class CollectingNeighborUpdaterMixin {
    @Shadow
    @Final
    private Level level;

    @WrapMethod(method = "runUpdates")
    private void sodiumpro$cacheDuringChain(Operation<Void> original) {
        if (level.isClientSide() || !ModConfig.get().redstoneCache) {
            original.call();
            return;
        }
        RedstoneCache cache = ((RedstoneCache.Holder) level).sodiumpro$redstoneCache();
        cache.begin();
        try {
            original.call();
        } finally {
            cache.end();
        }
    }
}
