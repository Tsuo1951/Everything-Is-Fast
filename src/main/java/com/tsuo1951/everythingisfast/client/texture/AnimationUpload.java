package com.tsuo1951.everythingisfast.client.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tsuo1951.everythingisfast.mixin.minecraft.texture.NativeImageAccessor;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL45C.glTextureParameteri;
import static org.lwjgl.opengl.GL45C.glTextureSubImage2D;

public final class AnimationUpload {
    // Only accessed on the render thread, scoped to one synchronous animation tick.
    private static int atlasId;

    private AnimationUpload() {}

    public static void tick(TextureAtlas atlas, TextureAtlasSprite.Ticker ticker) {
        if (!RenderSystem.isOnRenderThread()) {
            ticker.tickAndUpload();
            return;
        }

        GLCapabilities caps = GL.getCapabilities();
        boolean supported = (caps.OpenGL45 || caps.GL_ARB_direct_state_access)
                && caps.glTextureSubImage2D != 0L && caps.glTextureParameteri != 0L;
        int previous = atlasId;
        atlasId = supported ? atlas.getId() : 0;
        try {
            ticker.tickAndUpload();
        } finally {
            atlasId = previous;
        }
    }

    public static boolean tryUpload(NativeImage image, int level, int x, int y,
                                    int skipX, int skipY, int width, int height, boolean mipmap) {
        if (!RenderSystem.isOnRenderThread() || atlasId == 0) {
            return false;
        }
        long pixels = ((NativeImageAccessor) (Object) image).everythingisfast$getPixels();
        if (pixels == 0L) {
            return false;
        }

        // SpriteContents uploads levels in order. Filters belong to the whole texture.
        if (level == 0) {
            glTextureParameteri(atlasId, GL_TEXTURE_MIN_FILTER, mipmap ? GL_NEAREST_MIPMAP_LINEAR : GL_NEAREST);
            glTextureParameteri(atlasId, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        }

        // DSA still uses the context's pixel unpack state, including offsets in sprite sheets.
        GlStateManager._pixelStore(GL_UNPACK_ROW_LENGTH, width == image.getWidth() ? 0 : image.getWidth());
        GlStateManager._pixelStore(GL_UNPACK_SKIP_PIXELS, skipX);
        GlStateManager._pixelStore(GL_UNPACK_SKIP_ROWS, skipY);
        image.format().setUnpackPixelStoreState();
        glTextureSubImage2D(atlasId, level, x, y, width, height, image.format().glFormat(), GL_UNSIGNED_BYTE, pixels);
        return true;
    }
}
