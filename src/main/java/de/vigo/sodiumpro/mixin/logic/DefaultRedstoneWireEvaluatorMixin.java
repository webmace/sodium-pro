package de.vigo.sodiumpro.mixin.logic;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.vigo.sodiumpro.engine.RedstoneCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.DefaultRedstoneWireEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DefaultRedstoneWireEvaluator.class)
public abstract class DefaultRedstoneWireEvaluatorMixin {
    // Umhuellt nur den Aufruf: Lithiums schnellere Berechnung dahinter bleibt wirksam.
    @WrapOperation(
            method = "updatePowerStrength",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/redstone/DefaultRedstoneWireEvaluator;calculateTargetStrength(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I"
            )
    )
    private int sodiumpro$cachedStrength(DefaultRedstoneWireEvaluator evaluator, Level level, BlockPos pos,
                                      Operation<Integer> original) {
        return ((RedstoneCache.Holder) level).sodiumpro$redstoneCache()
                .get(pos, () -> original.call(evaluator, level, pos));
    }
}
