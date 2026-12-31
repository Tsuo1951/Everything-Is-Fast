package com.tsuo1951.everythingisfast.mixin.mods.embeddium.culling;

import com.tsuo1951.everythingisfast.client.culling.AsyncCulling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.RenderSection", remap = false)
public abstract class SectionMixin implements AsyncCulling.Section {
    @Shadow private long visibilityData;
    @Shadow private int adjacentMask;
    @Shadow private int incomingDirections;
    @Shadow private int lastVisibleFrame;

    @Override
    public long eif$visibility() {
        return visibilityData;
    }

    @Override
    public int eif$neighbors() {
        return adjacentMask;
    }

    @Override
    public void eif$mark(int frame, int incoming) {
        lastVisibleFrame = frame;
        incomingDirections = incoming;
    }

    @Inject(method = {"setInfo", "setAdjacentNode", "delete"}, at = @At("RETURN"))
    private void eif$invalidate(CallbackInfo ci) {
        AsyncCulling.invalidate();
    }
}
