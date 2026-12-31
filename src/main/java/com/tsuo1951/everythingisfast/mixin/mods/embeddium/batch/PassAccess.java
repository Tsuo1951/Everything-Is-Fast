package com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.terrain.TerrainRenderPass", remap = false)
public interface PassAccess {
    @Accessor("useReverseOrder") boolean eif$reverse();
    @Accessor("useTranslucencySorting") boolean eif$translucent();
}
