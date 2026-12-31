package com.tsuo1951.everythingisfast.mixin.minecraft.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.tsuo1951.everythingisfast.client.texture.AnimationUpload;
import net.minecraft.client.renderer.texture.SpriteContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SpriteContents.class)
abstract class SpriteContentsMixin {
    @Redirect(method = "upload", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/platform/NativeImage;upload(IIIIIIIZZ)V"))
    private void everythingisfast$upload(NativeImage image, int level, int x, int y,
                                         int skipX, int skipY, int width, int height,
                                         boolean mipmap, boolean close) {
        if (close || !AnimationUpload.tryUpload(image, level, x, y, skipX, skipY, width, height, mipmap)) {
            image.upload(level, x, y, skipX, skipY, width, height, mipmap, close);
        }
    }
}
