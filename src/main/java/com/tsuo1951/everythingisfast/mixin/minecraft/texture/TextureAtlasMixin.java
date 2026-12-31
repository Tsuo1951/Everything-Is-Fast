package com.tsuo1951.everythingisfast.mixin.minecraft.texture;

import com.tsuo1951.everythingisfast.client.texture.AnimationUpload;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TextureAtlas.class)
abstract class TextureAtlasMixin {
    @Redirect(method = "cycleAnimationFrames", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite$Ticker;tickAndUpload()V"))
    private void everythingisfast$tick(TextureAtlasSprite.Ticker ticker) {
        AnimationUpload.tick((TextureAtlas) (Object) this, ticker);
    }
}
