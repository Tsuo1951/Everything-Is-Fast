package com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import com.tsuo1951.everythingisfast.client.batch.DrawBatchCache;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.DefaultChunkRenderer", remap = false)
abstract class RendererMixin {
    @Inject(method = "fillCommandBuffer", at = @At("HEAD"), cancellable = true)
    private static void eif$lookup(@Coerce Object batch, @Coerce Object region, @Coerce Object storage,
                                   @Coerce Object list, @Coerce Object camera, @Coerce Object pass,
                                   boolean cull, CallbackInfo ci) {
        ListAccess visible = (ListAccess) list;
        int count = visible.eif$count();
        if (count < DrawBatchCache.MIN_SECTIONS) {
            return;
        }
        PassAccess terrain = (PassAccess) pass;
        if (terrain.eif$reverse() || terrain.eif$translucent()) {
            return;
        }
        CameraAccess view = (CameraAccess) camera;
        DrawBatchCache cache = ((DrawBatchCache.Owner) storage).eif$cache(true);
        if (cache.tryRestore((DrawBatchCache.Batch) batch, visible.eif$sections(), count,
                cull, view.eif$x(), view.eif$y(), view.eif$z())) {
            ci.cancel();
        }
    }

    @Inject(method = "fillCommandBuffer", at = @At("TAIL"))
    private static void eif$store(@Coerce Object batch, @Coerce Object region, @Coerce Object storage,
                                   @Coerce Object list, @Coerce Object camera, @Coerce Object pass,
                                   boolean cull, CallbackInfo ci) {
        DrawBatchCache cache = ((DrawBatchCache.Owner) storage).eif$cache(false);
        if (cache != null) {
            cache.afterFill((DrawBatchCache.Batch) batch);
        }
    }
}
