package de.vigo.becull.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import de.vigo.becull.ParticleCulling;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(QuadParticleGroup.class)
public abstract class QuadParticleGroupMixin {
    @WrapOperation(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/culling/Frustum;pointInFrustum(DDD)Z"
            )
    )
    private boolean becull$cullDistantParticle(Frustum frustum, double x, double y, double z,
                                               Operation<Boolean> original,
                                               @Local(argsOnly = true) Camera camera) {
        return !ParticleCulling.shouldCull(camera.position(), x, y, z)
                && original.call(frustum, x, y, z);
    }
}
