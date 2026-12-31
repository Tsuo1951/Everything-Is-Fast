package com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import com.tsuo1951.everythingisfast.client.batch.DrawBatchCache;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.data.SectionRenderDataStorage", remap = false)
abstract class StorageMixin implements DrawBatchCache.Owner {
    @Unique private DrawBatchCache eif$batchCache;

    @Override
    public DrawBatchCache eif$cache(boolean create) {
        if (create && eif$batchCache == null) {
            eif$batchCache = new DrawBatchCache();
        }
        return eif$batchCache;
    }

    @Inject(method = {"setMeshes", "removeMeshes", "onBufferResized", "removeIndexBuffer",
            "replaceIndexBuffer", "delete"}, at = @At("HEAD"), require = 6)
    private void eif$invalidate(CallbackInfo ci) {
        if (eif$batchCache != null) {
            eif$batchCache.invalidate();
        }
    }
}
