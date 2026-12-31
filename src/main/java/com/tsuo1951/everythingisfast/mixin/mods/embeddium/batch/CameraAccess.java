package com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.viewport.CameraTransform", remap = false)
public interface CameraAccess {
    @Accessor("intX") int eif$x();
    @Accessor("intY") int eif$y();
    @Accessor("intZ") int eif$z();
}
