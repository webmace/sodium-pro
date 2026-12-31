package de.vigo.sodiumpro.engine;

import de.vigo.sodiumpro.config.ModConfig;
import de.vigo.sodiumpro.mixin.memory.VoxelShapeAccessor;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.ArrayVoxelShape;
import net.minecraft.world.phys.shapes.CubeVoxelShape;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.SliceShape;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Fuehrt inhaltsgleiche Kollisions-, Hitbox- und Verdeckungsformen zu einer Instanz zusammen.
 *
 * <p>Laeuft nur beim Anlegen der Bloecke, nie waehrend der Kollisionsberechnung. Geteilt wird nur, was in
 * Klasse, Koordinaten und allen Zellen exakt gleich ist, die Physik bleibt also dieselbe. Der Cache haelt
 * die Formen nur schwach: Was kein Block mehr benutzt, darf der Garbage Collector abraeumen.
 */
public final class ShapeCacheManager {
    private static final Direction.Axis[] AXES = Direction.Axis.values();

    private static final ConcurrentMap<Entry, Entry> CACHE = new ConcurrentHashMap<>();
    private static final ReferenceQueue<VoxelShape> COLLECTED = new ReferenceQueue<>();

    private ShapeCacheManager() {
    }

    public static VoxelShape share(VoxelShape shape) {
        if (!ModConfig.get().memoryDeduplication || !isShareable(shape)) {
            return shape;
        }
        removeCollected();
        Entry entry = new Entry(shape);
        while (true) {
            Entry existing = CACHE.putIfAbsent(entry, entry);
            if (existing == null) {
                return shape;
            }
            VoxelShape shared = existing.get();
            if (shared != null) {
                return shared;
            }
            // Zwischen Fund und Zugriff abgeraeumt: Platz freimachen und neu versuchen.
            CACHE.remove(existing);
        }
    }

    public static int size() {
        removeCollected();
        return CACHE.size();
    }

    private static boolean isShareable(VoxelShape shape) {
        // Vanilla vergleicht diese beiden per Identitaet, sie bleiben immer sie selbst.
        if (shape == null || shape == Shapes.block() || shape == Shapes.empty()) {
            return false;
        }
        // Unbekannte Klassen (etwa aus Lithium) koennen eigene Felder haben und bleiben unberuehrt.
        Class<?> type = shape.getClass();
        return type == ArrayVoxelShape.class || type == CubeVoxelShape.class || type == SliceShape.class;
    }

    private static void removeCollected() {
        Reference<? extends VoxelShape> reference;
        while ((reference = COLLECTED.poll()) != null) {
            CACHE.remove(reference);
        }
    }

    /** Schwacher Verweis, der wie der Inhalt seiner Form verglichen wird. */
    private static final class Entry extends WeakReference<VoxelShape> {
        // Gemerkt, damit der Eintrag auch nach dem Abraeumen der Form noch auffindbar ist.
        private final int hash;

        Entry(VoxelShape shape) {
            super(shape, COLLECTED);
            this.hash = contentHash(shape);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Entry entry) || hash != entry.hash) {
                return false;
            }
            VoxelShape a = get();
            VoxelShape b = entry.get();
            return a != null && b != null && sameContent(a, b);
        }
    }

    private static int contentHash(VoxelShape shape) {
        int hash = shape.getClass().hashCode();
        for (Direction.Axis axis : AXES) {
            hash = 31 * hash + Arrays.hashCode(shape.getCoords(axis).toDoubleArray());
        }
        return hash;
    }

    private static boolean sameContent(VoxelShape a, VoxelShape b) {
        if (a == b) {
            return true;
        }
        if (a.getClass() != b.getClass()) {
            return false;
        }
        for (Direction.Axis axis : AXES) {
            if (!Arrays.equals(a.getCoords(axis).toDoubleArray(), b.getCoords(axis).toDoubleArray())) {
                return false;
            }
        }
        return sameCells(((VoxelShapeAccessor) a).sodiumpro$cells(), ((VoxelShapeAccessor) b).sodiumpro$cells());
    }

    private static boolean sameCells(DiscreteVoxelShape a, DiscreteVoxelShape b) {
        int sizeX = a.getSize(Direction.Axis.X);
        int sizeY = a.getSize(Direction.Axis.Y);
        int sizeZ = a.getSize(Direction.Axis.Z);
        if (sizeX != b.getSize(Direction.Axis.X) || sizeY != b.getSize(Direction.Axis.Y)
                || sizeZ != b.getSize(Direction.Axis.Z)) {
            return false;
        }
        for (int x = 0; x < sizeX; x++) {
            for (int y = 0; y < sizeY; y++) {
                for (int z = 0; z < sizeZ; z++) {
                    if (a.isFull(x, y, z) != b.isFull(x, y, z)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
