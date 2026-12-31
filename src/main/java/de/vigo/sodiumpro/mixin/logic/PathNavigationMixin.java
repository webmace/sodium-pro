package de.vigo.sodiumpro.mixin.logic;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.vigo.sodiumpro.engine.PathThrottle;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drosselt nur die teuren Schritte. tick() selbst muss jeden Tick laufen: MoveControl vergisst sein Ziel
 * nach jedem Tick, sonst wuerden die Tiere stocken.
 */
@Mixin(PathNavigation.class)
public abstract class PathNavigationMixin {
    @Shadow
    @Final
    protected Mob mob;

    @Shadow
    protected boolean hasDelayedRecomputation;

    @Unique
    private final PathThrottle sodiumpro$throttle = new PathThrottle();

    // Neuberechnung verschieben, genau wie Vanilla es innerhalb der 20-Tick-Sperre macht.
    @Inject(method = "recomputePath", at = @At("HEAD"), cancellable = true)
    private void sodiumpro$delayRecompute(CallbackInfo ci) {
        if (sodiumpro$throttle.shouldSkip(mob)) {
            hasDelayedRecomputation = true;
            ci.cancel();
        }
    }

    // Raycast fuer das Abkuerzen von Ecken. "false" heisst nur: dem Weg normal weiter folgen.
    @WrapOperation(
            method = "shouldTargetNextNodeInDirection",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/navigation/PathNavigation;canMoveDirectly(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Z"
            )
    )
    private boolean sodiumpro$throttleRaycast(PathNavigation navigation, Vec3 start, Vec3 stop, Operation<Boolean> original) {
        return !sodiumpro$throttle.shouldSkip(mob) && original.call(navigation, start, stop);
    }
}
