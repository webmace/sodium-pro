package de.vigo.becull.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.vigo.becull.EntityDistanceCulling;
import de.vigo.becull.OcclusionManager;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @WrapOperation(
            method = "shouldRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z"
            )
    )
    private boolean becull$cullEntity(EntityRenderer<?, ?> renderer, Entity entity, Frustum frustum,
                                      double camX, double camY, double camZ, Operation<Boolean> original) {
        // Erst Distanz und Cache-Abfrage, dann die Vanilla-Pruefung.
        return !EntityDistanceCulling.shouldCull(entity, camX, camY, camZ)
                && !OcclusionManager.isOccluded(renderer, entity)
                && original.call(renderer, entity, frustum, camX, camY, camZ);
    }
}
