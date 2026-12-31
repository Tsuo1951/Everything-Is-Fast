package com.tsuo1951.everythingisfast.mixin.minecraft.texture;

import com.tsuo1951.everythingisfast.client.texture.AnimationUpload;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TextureAtlas.class)
abstract class TextureAtlasMixin {
    @Redirect(method = "tick", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureAtlas;cycleAnimationFrames()V"))
    private void everythingisfast$cycle(TextureAtlas atlas) {
        AnimationUpload.cycle(atlas);
    }
}
