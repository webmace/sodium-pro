package de.vigo.becull;

import de.vigo.becull.config.ModConfig;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BlockEntityCulling {
    /** Zuschlag fuer Modelle, die ueber ihren Block hinausragen (Banner, offene Truhen). */
    private static final double MARGIN = 1.0;

    /** Nur waehrend des Haupt-Durchlaufs gesetzt, sonst null (z. B. bei Iris-Schatten). */
    private static Frustum activeFrustum;

    private BlockEntityCulling() {
    }

    public static void begin(Frustum frustum) {
        activeFrustum = frustum;
    }

    public static void end() {
        activeFrustum = null;
    }

    /** Eine groessere Sichtweite als ueblich deutet auf grosse Modelle hin, oft aus anderen Mods. */
    static boolean isOversized(BlockEntityRenderer<?, ?> renderer) {
        return renderer.shouldRenderOffScreen() || renderer.getViewDistance() > ModConfig.BLOCK_ENTITY_MAX;
    }

    public static boolean shouldCull(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity, Vec3 cameraPos) {
        ModConfig config = ModConfig.get();
        Frustum frustum = activeFrustum;
        if (!config.blockEntityCulling || frustum == null) {
            return false;
        }
        // Leuchtfeuer, Konstruktionsbloecke und End-Gateways zeichnen weit ueber ihren Block hinaus.
        if (isOversized(renderer) || blockEntity.getType() == BlockEntityTypes.END_GATEWAY) {
            return false;
        }
        // Erst die billige Distanzpruefung, dann das Frustum.
        double maxDistance = config.blockEntityDistance;
        if (Vec3.atCenterOf(blockEntity.getBlockPos()).distanceToSqr(cameraPos) > maxDistance * maxDistance) {
            return true;
        }
        return !frustum.isVisible(new AABB(blockEntity.getBlockPos()).inflate(MARGIN));
    }
}
