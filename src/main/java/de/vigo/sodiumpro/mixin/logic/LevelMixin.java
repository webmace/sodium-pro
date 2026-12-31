package de.vigo.sodiumpro.mixin.logic;

import de.vigo.sodiumpro.engine.RedstoneCache;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Level.class)
public abstract class LevelMixin implements RedstoneCache.Holder {
    @Unique
    private final RedstoneCache sodiumpro$redstoneCache = new RedstoneCache();

    @Override
    public RedstoneCache sodiumpro$redstoneCache() {
        return sodiumpro$redstoneCache;
    }
}
