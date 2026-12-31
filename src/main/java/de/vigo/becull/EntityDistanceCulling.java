package de.vigo.becull;

import de.vigo.becull.config.ModConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;

public final class EntityDistanceCulling {
    private EntityDistanceCulling() {
    }

    public static boolean shouldCull(Entity entity, double camX, double camY, double camZ) {
        ModConfig config = ModConfig.get();
        double maxDistance = config.entityDistance;
        // Erst die billigen Pruefungen: nahe Entities sind sofort fertig.
        return config.entityDistanceCulling
                && entity.distanceToSqr(camX, camY, camZ) > maxDistance * maxDistance
                && isUnimportant(entity);
    }

    private static boolean isUnimportant(Entity entity) {
        // Enemy umfasst alle Monster samt Enderdrache und Wither, auch Schleime, Ghasts und Hoglins.
        if (entity instanceof Player || entity instanceof Enemy) {
            return false;
        }
        if (!isCullableType(entity) || entity.isCurrentlyGlowing()) {
            return false;
        }
        // Reittiere von Spielern oder Monstern bleiben sichtbar, sonst schwebt der Reiter.
        for (Entity passenger : entity.getPassengers()) {
            if (!isUnimportant(passenger)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isCullableType(Entity entity) {
        if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
            return true;
        }
        // ItemFrame umfasst auch leuchtende Rahmen.
        if (entity instanceof ArmorStand || entity instanceof ItemFrame) {
            return true;
        }
        if (entity instanceof AbstractArrow) {
            return !(entity instanceof ThrownTrident);
        }
        return entity instanceof AbstractVillager || entity instanceof Mob && isPassiveCategory(entity);
    }

    public static boolean isPassiveCategory(Entity entity) {
        return switch (entity.getType().getCategory()) {
            case CREATURE, AMBIENT, AXOLOTLS, UNDERGROUND_WATER_CREATURE, WATER_CREATURE, WATER_AMBIENT -> true;
            // MISC enthaelt u. a. Golems, Boote und Gemaelde.
            case MONSTER, MISC -> false;
        };
    }
}
