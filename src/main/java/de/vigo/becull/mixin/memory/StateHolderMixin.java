package de.vigo.becull.mixin.memory;

import de.vigo.becull.engine.MemoryDeduplication;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StateHolder.class)
public abstract class StateHolderMixin {
    @Shadow
    @Final
    @Mutable
    private Property<?>[] propertyKeys;

    @Shadow
    @Final
    @Mutable
    private Comparable<?>[] propertyValues;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void becull$shareProperties(CallbackInfo ci) {
        propertyKeys = MemoryDeduplication.keys(propertyKeys);
        propertyValues = MemoryDeduplication.values(propertyValues);
    }
}
