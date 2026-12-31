package de.vigo.sodiumpro.engine;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

public final class LightChecks {
    private static final Direction[] DIRECTIONS = Direction.values();

    private LightChecks() {
    }

    /**
     * Vanilla prueft jeden Wechsel neu, sobald einer der Bloecke eine Teilform hat, auch wenn die Form
     * gleich bleibt (Ackerboden wird feucht, Lesepult bekommt ein Buch). Die Licht-Engine liest aber nur
     * Daempfung, Leuchtkraft und die sechs Seitenformen. Sind alle gleich, kann sich kein Licht aendern.
     */
    public static boolean isLightEquivalent(BlockState oldState, BlockState newState) {
        if (oldState.getLightDampening() != newState.getLightDampening()
                || oldState.getLightEmission() != newState.getLightEmission()) {
            return false;
        }
        for (Direction direction : DIRECTIONS) {
            // Vergleich per Identitaet: billig, und im Zweifel wird wie in Vanilla geprueft.
            if (LightEngine.getOcclusionShape(oldState, direction) != LightEngine.getOcclusionShape(newState, direction)) {
                return false;
            }
        }
        return true;
    }
}
