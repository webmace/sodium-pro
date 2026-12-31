package de.vigo.becull;

import de.vigo.becull.config.ModConfig;
import net.minecraft.world.phys.Vec3;

public final class ParticleCulling {
    private ParticleCulling() {
    }

    public static boolean shouldCull(Vec3 cameraPos, double x, double y, double z) {
        ModConfig config = ModConfig.get();
        double maxDistance = config.particleDistance;
        return config.particleCulling && cameraPos.distanceToSqr(x, y, z) > maxDistance * maxDistance;
    }
}
