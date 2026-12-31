package de.vigo.becull.mixin.logic;

import de.vigo.becull.engine.RedstoneCache;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Level.class)
public abstract class LevelMixin implements RedstoneCache.Holder {
    @Unique
    private final RedstoneCache becull$redstoneCache = new RedstoneCache();

    @Override
    public RedstoneCache becull$redstoneCache() {
        return becull$redstoneCache;
    }
}
