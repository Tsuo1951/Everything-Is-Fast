package com.tsuo1951.everythingisfast.mixin.mods.embeddium.culling;

import com.tsuo1951.everythingisfast.client.culling.AsyncCulling;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.invoke.MethodHandles;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.occlusion.OcclusionCuller", remap = false)
public abstract class CullerMixin {
    @Shadow @Final private Long2ReferenceMap<?> sections;
    @Unique private AsyncCulling eif$culling;

    @Inject(method = "findVisible", at = @At("HEAD"), cancellable = true, require = 0)
    private void eif$find(@Coerce Object visitor, @Coerce Object viewport, float distance,
                          boolean occlusion, int frame, CallbackInfo ci) {
        if (!occlusion) {
            if (eif$culling != null) eif$culling.reset();
            return;
        }

        if (eif$culling == null) {
            eif$culling = new AsyncCulling(MethodHandles.lookup());
        }
        if (eif$culling.collect(sections, visitor, viewport, distance, frame)) {
            ci.cancel();
        }
    }
}
