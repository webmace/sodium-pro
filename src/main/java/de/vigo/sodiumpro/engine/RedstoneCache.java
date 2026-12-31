package de.vigo.sodiumpro.engine;

import java.util.Arrays;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;

/**
 * Merkt sich berechnete Signalstaerken von Redstone-Leitungen, solange sich in der Welt kein Block aendert.
 * Es faellt kein Nachbar-Update weg und die Reihenfolge bleibt gleich, nur die Rechnung wird gespart.
 */
public final class RedstoneCache {
    private static final int SIZE = 1024;

    private final long[] positions = new long[SIZE];
    private final int[] versions = new int[SIZE];
    private final byte[] strengths = new byte[SIZE];
    private int version = 1;
    private boolean active;

    /** Beginn einer Update-Kette. Ausserhalb davon wird nie gecacht. */
    public void begin() {
        invalidate();
        active = true;
    }

    public void end() {
        active = false;
    }

    /** Ein Block hat sich geaendert: alle Eintraege sind auf einen Schlag ungueltig. */
    public void invalidate() {
        if (++version == 0) {
            Arrays.fill(versions, 0);
            version = 1;
        }
    }

    public int get(BlockPos pos, IntSupplier calculation) {
        if (!active) {
            return calculation.getAsInt();
        }
        long key = pos.asLong();
        int slot = (int) (key * 0x9E3779B97F4A7C15L >>> 54);
        if (versions[slot] == version && positions[slot] == key) {
            return strengths[slot];
        }
        int strength = calculation.getAsInt();
        positions[slot] = key;
        versions[slot] = version;
        strengths[slot] = (byte) strength;
        return strength;
    }

    /** Wird per Mixin von jeder Level umgesetzt. */
    public interface Holder {
        RedstoneCache sodiumpro$redstoneCache();
    }
}
