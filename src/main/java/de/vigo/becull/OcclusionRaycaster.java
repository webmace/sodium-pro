package de.vigo.becull;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Reine Sichtlinien-Mathematik ohne Zugriff auf die Welt. */
public final class OcclusionRaycaster {
    /** Groesster Abstand der Messpunkte. Unter 1, damit Luecken von einem Block auffallen. */
    private static final double SAMPLE_SPACING = 0.75;

    @FunctionalInterface
    public interface BlockTest {
        boolean blocksView(int x, int y, int z);
    }

    private OcclusionRaycaster() {
    }

    /** true, sobald eine einzige Sichtlinie von der Kamera zur Box frei ist. */
    public static boolean isVisible(Vec3 camera, AABB box, BlockTest blocks) {
        // Erst die acht Ecken: Bei sichtbaren Objekten ist hier meist sofort Schluss.
        for (int corner = 0; corner < 8; corner++) {
            double x = (corner & 1) == 0 ? box.minX : box.maxX;
            double y = (corner & 2) == 0 ? box.minY : box.maxY;
            double z = (corner & 4) == 0 ? box.minZ : box.maxZ;
            if (isLineClear(camera, x, y, z, blocks)) {
                return true;
            }
        }
        return isAnyFacePointVisible(camera, box, blocks);
    }

    /** Dichtes Raster auf den Seiten, die zur Kamera zeigen. Findet auch Fenster zwischen den Ecken. */
    private static boolean isAnyFacePointVisible(Vec3 camera, AABB box, BlockTest blocks) {
        int stepsX = steps(box.maxX - box.minX);
        int stepsY = steps(box.maxY - box.minY);
        int stepsZ = steps(box.maxZ - box.minZ);
        for (int ix = 0; ix <= stepsX; ix++) {
            for (int iy = 0; iy <= stepsY; iy++) {
                for (int iz = 0; iz <= stepsZ; iz++) {
                    boolean facesCamera = ix == 0 && camera.x < box.minX || ix == stepsX && camera.x > box.maxX
                            || iy == 0 && camera.y < box.minY || iy == stepsY && camera.y > box.maxY
                            || iz == 0 && camera.z < box.minZ || iz == stepsZ && camera.z > box.maxZ;
                    if (facesCamera && isLineClear(camera,
                            Mth.lerp((double) ix / stepsX, box.minX, box.maxX),
                            Mth.lerp((double) iy / stepsY, box.minY, box.maxY),
                            Mth.lerp((double) iz / stepsZ, box.minZ, box.maxZ), blocks)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static int steps(double size) {
        return Math.max(1, Mth.ceil(size / SAMPLE_SPACING));
    }

    /** Laeuft Block fuer Block die Linie entlang (Amanatides und Woo). Der Kamera-Block zaehlt nicht. */
    static boolean isLineClear(Vec3 from, double toX, double toY, double toZ, BlockTest blocks) {
        double dx = toX - from.x;
        double dy = toY - from.y;
        double dz = toZ - from.z;
        int x = Mth.floor(from.x);
        int y = Mth.floor(from.y);
        int z = Mth.floor(from.z);
        int stepX = dx > 0 ? 1 : -1;
        int stepY = dy > 0 ? 1 : -1;
        int stepZ = dz > 0 ? 1 : -1;
        double deltaX = dx == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dx);
        double deltaY = dy == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dy);
        double deltaZ = dz == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dz);
        double nextX = firstCrossing(from.x, x, dx, deltaX);
        double nextY = firstCrossing(from.y, y, dy, deltaY);
        double nextZ = firstCrossing(from.z, z, dz, deltaZ);

        while (Math.min(nextX, Math.min(nextY, nextZ)) <= 1.0) {
            if (nextX <= nextY && nextX <= nextZ) {
                x += stepX;
                nextX += deltaX;
            } else if (nextY <= nextZ) {
                y += stepY;
                nextY += deltaY;
            } else {
                z += stepZ;
                nextZ += deltaZ;
            }
            if (blocks.blocksView(x, y, z)) {
                return false;
            }
        }
        return true;
    }

    private static double firstCrossing(double start, int block, double direction, double delta) {
        if (direction == 0) {
            return Double.POSITIVE_INFINITY;
        }
        return (direction > 0 ? block + 1 - start : start - block) * delta;
    }
}
