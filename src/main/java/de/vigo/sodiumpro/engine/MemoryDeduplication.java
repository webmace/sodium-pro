package de.vigo.sodiumpro.engine;

import de.vigo.sodiumpro.config.ModConfig;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.Arrays;
import net.minecraft.world.level.block.state.properties.Property;

/** Laesst BlockStates gleiche Eigenschaften gemeinsam benutzen. Formen teilt der {@link ShapeCacheManager}. */
public final class MemoryDeduplication {
    private static final Pool<Property<?>[]> KEYS = new Pool<>(new IdentityArrayStrategy<>());
    private static final Pool<Comparable<?>[]> VALUES = new Pool<>(new IdentityArrayStrategy<>());
    private static final Pool<boolean[]> FLAGS = new Pool<>(new FlagStrategy());

    private MemoryDeduplication() {
    }

    public static Property<?>[] keys(Property<?>[] keys) {
        return enabled() ? KEYS.intern(keys) : keys;
    }

    public static Comparable<?>[] values(Comparable<?>[] values) {
        return enabled() ? VALUES.intern(values) : values;
    }

    public static boolean[] flags(boolean[] flags) {
        return enabled() ? FLAGS.intern(flags) : flags;
    }

    private static boolean enabled() {
        return ModConfig.get().memoryDeduplication;
    }

    private static final class Pool<T> {
        private final ObjectOpenCustomHashSet<T> entries;

        Pool(Hash.Strategy<? super T> strategy) {
            entries = new ObjectOpenCustomHashSet<>(strategy);
        }

        synchronized T intern(T value) {
            return entries.addOrGet(value);
        }
    }

    private static final class IdentityArrayStrategy<T> implements Hash.Strategy<T[]> {
        @Override
        public int hashCode(T[] array) {
            int hash = 1;
            if (array != null) {
                for (T element : array) {
                    hash = 31 * hash + System.identityHashCode(element);
                }
            }
            return hash;
        }

        @Override
        public boolean equals(T[] a, T[] b) {
            if (a == b) {
                return true;
            }
            if (a == null || b == null || a.length != b.length) {
                return false;
            }
            for (int i = 0; i < a.length; i++) {
                if (a[i] != b[i]) {
                    return false;
                }
            }
            return true;
        }
    }

    private static final class FlagStrategy implements Hash.Strategy<boolean[]> {
        @Override
        public int hashCode(boolean[] flags) {
            return Arrays.hashCode(flags);
        }

        @Override
        public boolean equals(boolean[] a, boolean[] b) {
            return Arrays.equals(a, b);
        }
    }
}
