package de.vigo.becull;

import de.vigo.becull.config.ModConfig;
import de.vigo.becull.mixin.EntityRendererAccessor;
import de.vigo.becull.shader.ShaderCompatManager;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Prueft im Hintergrund, welche Objekte komplett hinter undurchsichtigen Bloecken liegen.
 *
 * <p>Der Render-Thread meldet Objekte mit einer unveraenderlichen Box an und liest das letzte Ergebnis.
 * Der Hintergrund-Thread sieht nur diese Boxen und die Bloecke, nie eine Entity. Niemand wartet auf den
 * anderen. Fehlt ein frisches Ergebnis, gilt das Objekt als sichtbar.
 */
public final class OcclusionManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("becull");

    private static final long INTERVAL_MS = 30;
    /** So oft muss ein Objekt hintereinander verdeckt sein, bevor es verschwindet. Verhindert Flackern. */
    private static final int PASSES_UNTIL_HIDDEN = 3;
    private static final int CAUTIOUS_PASSES_UNTIL_HIDDEN = 6;
    private static final long RESULT_MAX_AGE_NS = TimeUnit.MILLISECONDS.toNanos(250);
    private static final long TARGET_MAX_AGE_NS = TimeUnit.SECONDS.toNanos(1);

    private static final double MIN_DISTANCE_SQR = 4.0 * 4.0;
    private static final double CAUTIOUS_MIN_DISTANCE_SQR = 8.0 * 8.0;
    private static final double MAX_DISTANCE_SQR = 96.0 * 96.0;
    /** Groessere Objekte bleiben immer sichtbar, ihre Pruefung waere teuer. */
    private static final double MAX_SIZE = 5.0;
    private static final double MARGIN = 0.5;
    private static final double CAUTIOUS_MARGIN = 1.0;
    /** Nach einem groesseren Kamerasprung sind alte Ergebnisse wertlos. */
    private static final double MAX_CAMERA_MOVE_SQR = 3.0 * 3.0;

    private static final Map<Object, Target> TARGETS = new ConcurrentHashMap<>();
    /** Vom Render-Thread fuer den Hintergrund-Thread bereitgestellt. */
    private static final AtomicReference<View> PUBLISHED_VIEW = new AtomicReference<>();
    /** Kameraposition des letzten fertigen Durchlaufs. */
    private static volatile Vec3 lastPassCamera;

    // Nur der Render-Thread benutzt diese Felder.
    private static ScheduledExecutorService worker;
    /** Schwach, damit eine verlassene Welt nicht im Speicher haengen bleibt. */
    private static WeakReference<Level> currentLevel = new WeakReference<>(null);
    private static View currentView;
    private static boolean resultsUsable;

    /** cautious: Ein Shader ist aktiv, also spaeter und mit mehr Abstand ausblenden. */
    private record View(Level level, Vec3 camera, long time, boolean cautious) {
        double margin() {
            return cautious ? CAUTIOUS_MARGIN : MARGIN;
        }

        double minDistanceSqr() {
            return cautious ? CAUTIOUS_MIN_DISTANCE_SQR : MIN_DISTANCE_SQR;
        }

        int passesUntilHidden() {
            return cautious ? CAUTIOUS_PASSES_UNTIL_HIDDEN : PASSES_UNTIL_HIDDEN;
        }
    }

    private static final class Target {
        volatile AABB box;
        volatile long lastRequest;
        volatile boolean occluded;
        volatile long checkedAt;
        /** Block, der nie als Sichtsperre zaehlt (die Block-Entity selbst), sonst null. */
        final BlockPos ownBlock;
        /** Nur vom Hintergrund-Thread benutzt. */
        int hiddenPasses;

        Target(BlockPos ownBlock) {
            this.ownBlock = ownBlock;
        }
    }

    private OcclusionManager() {
    }

    // ---- Render-Thread ----

    /** Startet einen Haupt-Durchlauf. Ausserhalb davon (z. B. bei Iris-Schatten) wird nichts verdeckt. */
    public static void beginPass(Level level, Vec3 camera) {
        // Im Schattendurchlauf zaehlt die Sicht der Sonne, nicht die der Kamera.
        if (!ModConfig.get().occlusionCulling || level == null || ShaderCompatManager.isShadowPass()) {
            return;
        }
        if (level != currentLevel.get()) {
            currentLevel = new WeakReference<>(level);
            TARGETS.clear();
            lastPassCamera = null;
        }
        currentView = new View(level, camera, System.nanoTime(), ShaderCompatManager.isCautious());
        PUBLISHED_VIEW.set(currentView);
        Vec3 checkedCamera = lastPassCamera;
        resultsUsable = checkedCamera != null && checkedCamera.distanceToSqr(camera) < MAX_CAMERA_MOVE_SQR;
        if (worker == null) {
            worker = startWorker();
        }
    }

    public static void endPass() {
        currentView = null;
    }

    public static boolean isOccluded(EntityRenderer<?, ?> renderer, Entity entity) {
        if (currentView == null || mustStayVisible(renderer, entity)) {
            return false;
        }
        AABB box = ((EntityRendererAccessor) renderer).becull$getBoundingBoxForCulling(entity);
        return lookup(entity, box.inflate(currentView.margin()), null);
    }

    public static boolean isOccluded(BlockEntityRenderer<?, ?> renderer, BlockEntity blockEntity) {
        if (currentView == null || BlockEntityCulling.isOversized(renderer)
                || blockEntity.getType() == BlockEntityTypes.END_GATEWAY) {
            return false;
        }
        BlockPos pos = blockEntity.getBlockPos();
        AABB box = new AABB(pos).inflate(currentView.margin());
        if (blockEntity instanceof BannerBlockEntity) {
            // Stehende Banner ragen nach oben, Wandbanner haengen nach unten.
            box = box.inflate(0, 1, 0);
        }
        return lookup(blockEntity, box, pos);
    }

    private static boolean mustStayVisible(EntityRenderer<?, ?> renderer, Entity entity) {
        return entity.isOnFire()
                // Namensschilder, auch die von Spielern, zeigt Vanilla durch Waende.
                || entity.shouldShowName()
                || Minecraft.getInstance().shouldEntityAppearGlowing(entity)
                // Leinen und Strahlen reichen weit ueber die eigene Box hinaus.
                || entity instanceof Leashable leashable && leashable.isLeashed()
                || entity instanceof Guardian
                || entity instanceof EndCrystal
                || entity instanceof Display
                || !((EntityRendererAccessor) renderer).becull$affectedByCulling(entity);
    }

    private static boolean lookup(Object key, AABB box, BlockPos ownBlock) {
        View view = currentView;
        double distanceSqr = box.distanceToSqr(view.camera);
        // Die Verneinung faengt auch NaN ab.
        if (!(distanceSqr >= view.minDistanceSqr() && distanceSqr <= MAX_DISTANCE_SQR)
                || box.getXsize() > MAX_SIZE || box.getYsize() > MAX_SIZE || box.getZsize() > MAX_SIZE) {
            return false;
        }
        Target target = TARGETS.get(key);
        if (target == null) {
            target = new Target(ownBlock);
            target.box = box;
            target.lastRequest = view.time;
            TARGETS.put(key, target);
            return false;
        }
        target.box = box;
        target.lastRequest = view.time;
        return resultsUsable && target.occluded && view.time - target.checkedAt < RESULT_MAX_AGE_NS;
    }

    private static ScheduledExecutorService startWorker() {
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "becull-occlusion");
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY);
            return thread;
        });
        // Fester Abstand statt fester Takt: Langsame Durchlaeufe stauen sich nie auf.
        executor.scheduleWithFixedDelay(OcclusionManager::runPass, 0, INTERVAL_MS, TimeUnit.MILLISECONDS);
        return executor;
    }

    // ---- Hintergrund-Thread ----

    private static void runPass() {
        try {
            View view = PUBLISHED_VIEW.get();
            if (view == null) {
                return;
            }
            long now = System.nanoTime();
            if (now - view.time > TARGET_MAX_AGE_NS) {
                // Welt verlassen oder abgeschaltet: nichts festhalten.
                if (PUBLISHED_VIEW.compareAndSet(view, null)) {
                    TARGETS.clear();
                }
                return;
            }
            checkTargets(view, now);
            lastPassCamera = view.camera;
        } catch (RuntimeException e) {
            // Eine Ausnahme wuerde den Zeitplan beenden. Alte Ergebnisse verfallen von selbst.
            LOGGER.debug("Occlusion-Durchlauf abgebrochen", e);
        }
    }

    private static void checkTargets(View view, long now) {
        WorldBlocks blocks = new WorldBlocks(view.level);
        int passesUntilHidden = view.passesUntilHidden();
        // Kamera steckt in einem Block (z. B. Zuschauermodus): Dann waere alles verdeckt.
        boolean cameraBlocked = blocks.blocksView(BlockPos.containing(view.camera));

        for (Map.Entry<Object, Target> entry : TARGETS.entrySet()) {
            Target target = entry.getValue();
            if (now - target.lastRequest > TARGET_MAX_AGE_NS) {
                TARGETS.remove(entry.getKey(), target);
                continue;
            }
            boolean visible = true;
            if (!cameraBlocked) {
                blocks.ownBlock = target.ownBlock;
                try {
                    visible = OcclusionRaycaster.isVisible(view.camera, target.box, blocks);
                } catch (RuntimeException e) {
                    // Der Chunk wurde gerade umgebaut: im Zweifel sichtbar.
                    LOGGER.debug("Sichtpruefung uebersprungen", e);
                }
            }
            target.hiddenPasses = visible ? 0 : Math.min(target.hiddenPasses + 1, passesUntilHidden);
            target.occluded = target.hiddenPasses >= passesUntilHidden;
            target.checkedAt = System.nanoTime();
        }
    }

    /** Liest Bloecke fuer genau einen Durchlauf und merkt sich den zuletzt benutzten Chunk. */
    private static final class WorldBlocks implements OcclusionRaycaster.BlockTest {
        private final Level level;
        private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        private BlockPos ownBlock;
        private ChunkAccess chunk;
        private int chunkX;
        private int chunkZ;
        private boolean chunkKnown;

        WorldBlocks(Level level) {
            this.level = level;
        }

        boolean blocksView(BlockPos pos) {
            return blocksView(pos.getX(), pos.getY(), pos.getZ());
        }

        @Override
        public boolean blocksView(int x, int y, int z) {
            if (ownBlock != null && ownBlock.getX() == x && ownBlock.getY() == y && ownBlock.getZ() == z) {
                return false;
            }
            int wantedX = SectionPos.blockToSectionCoord(x);
            int wantedZ = SectionPos.blockToSectionCoord(z);
            if (!chunkKnown || wantedX != chunkX || wantedZ != chunkZ) {
                chunk = level.getChunkSource().getChunk(wantedX, wantedZ, ChunkStatus.FULL, false);
                chunkX = wantedX;
                chunkZ = wantedZ;
                chunkKnown = true;
            }
            // Nicht geladen heisst durchsichtig. isSolidRender ist nur bei vollen, undurchsichtigen
            // Bloecken wahr, also nie bei Glas, Wasser, Laub, Zaeunen, Treppen oder Stufen.
            return chunk != null && chunk.getBlockState(cursor.set(x, y, z)).isSolidRender();
        }
    }
}
