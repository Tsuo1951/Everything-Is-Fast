package com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.lists.ChunkRenderList", remap = false)
public interface ListAccess {
    @Accessor("sectionsWithGeometry") byte[] eif$sections();
    @Accessor("sectionsWithGeometryCount") int eif$count();
}
