package com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.terrain.TerrainRenderPass", remap = false)
public interface PassAccess {
    @Invoker(value = "isReverseOrder", remap = false) boolean eif$reverse();
    @Invoker(value = "isSorted", remap = false) boolean eif$sorted();
}
