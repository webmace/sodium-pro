package de.vigo.sodiumpro.engine;

import de.vigo.sodiumpro.config.ModConfig;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;

/** Entscheidet je Tier, ob teure Wegfindungs-Schritte in diesem Tick ausfallen. */
public final class PathThrottle {
    private static final int INTERVAL = 4;

    private boolean farAway;
    private int nextCheck = Integer.MIN_VALUE;

    public boolean shouldSkip(Mob mob) {
        ModConfig config = ModConfig.get();
        // Die ID verteilt die Tiere auf verschiedene Ticks, sonst rechnen alle gleichzeitig.
        if (!config.pathfindingThrottle || (mob.tickCount + mob.getId()) % INTERVAL == 0) {
            return false;
        }
        if (mob.tickCount >= nextCheck) {
            nextCheck = mob.tickCount + INTERVAL;
            farAway = isIdleAnimal(mob) && mob.level().getNearestPlayer(mob, config.pathfindingDistance) == null;
        }
        return farAway;
    }

    private static boolean isIdleAnimal(Mob mob) {
        return !(mob instanceof Enemy)
                && isPassiveCategory(mob)
                && mob.getTarget() == null
                && !mob.isLeashed()
                && !mob.isVehicle();
    }

    private static boolean isPassiveCategory(Mob entity) {
        return switch (entity.getType().getCategory()) {
            case CREATURE, AMBIENT, AXOLOTLS, UNDERGROUND_WATER_CREATURE, WATER_CREATURE, WATER_AMBIENT -> true;
            // MISC enthaelt u. a. Golems, Boote und Gemaelde.
            case MONSTER, MISC -> false;
        };
    }
}
