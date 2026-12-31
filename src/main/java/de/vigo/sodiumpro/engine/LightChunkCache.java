package de.vigo.sodiumpro.engine;

import java.util.Arrays;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LightChunk;
import org.jspecify.annotations.Nullable;

/**
 * 4x4 Chunks grosser Cache fuer einen einzelnen Durchlauf der Licht-Engine.
 * Vanilla merkt sich nur zwei Chunks, an Chunk-Ecken verdraengen sie sich gegenseitig.
 */
public final class LightChunkCache {
    private static final int SIZE = 16;

    private final long[] positions = new long[SIZE];
    private final LightChunk[] chunks = new LightChunk[SIZE];
    private boolean active;

    /** Nur waehrend eines Durchlaufs wird gecacht, damit kein veralteter Chunk liegen bleibt. */
    public void begin() {
        // Raeumt auf, falls der letzte Durchlauf mit einer Exception abgebrochen ist.
        end();
        active = true;
    }

    public void end() {
        if (active) {
            active = false;
            Arrays.fill(chunks, null);
        }
    }

    public @Nullable LightChunk get(Lookup source, int chunkX, int chunkZ) {
        if (!active) {
            return source.find(chunkX, chunkZ);
        }
        int slot = chunkX & 3 | (chunkZ & 3) << 2;
        long position = ChunkPos.pack(chunkX, chunkZ);
        LightChunk chunk = chunks[slot];
        if (chunk != null && positions[slot] == position) {
            return chunk;
        }
        chunk = source.find(chunkX, chunkZ);
        // Fehlende Chunks (null) nicht merken: Sie koennen gleich darauf geladen sein.
        positions[slot] = position;
        chunks[slot] = chunk;
        return chunk;
    }

    @FunctionalInterface
    public interface Lookup {
        @Nullable LightChunk find(int chunkX, int chunkZ);
    }

    /** Wird per Mixin von jeder LightEngine umgesetzt. */
    public interface Holder {
        LightChunkCache sodiumpro$chunkCache();
    }
}
