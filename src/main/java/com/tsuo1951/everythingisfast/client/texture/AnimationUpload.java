package com.tsuo1951.everythingisfast.client.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.tsuo1951.everythingisfast.mixin.minecraft.texture.NativeImageAccessor;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GLCapabilities;

import static org.lwjgl.opengl.GL11C.*;
import static org.lwjgl.opengl.GL45C.glTextureParameteri;
import static org.lwjgl.opengl.GL45C.glTextureSubImage2D;

public final class AnimationUpload {
    private enum Backend { VANILLA, BOUND, DSA }

    // Render-thread state. Re-evaluate the backend when LWJGL switches contexts.
    private static GLCapabilities cachedCaps;
    private static Backend cachedBackend;
    private static Backend activeBackend = Backend.VANILLA;
    private static int atlasId;

    private AnimationUpload() {}

    private static Backend selectBackend(GLCapabilities caps) {
        // MobileGlues wraps DSA uploads in a temporary texture binding.
        // cycleAnimationFrames already binds the atlas for every ticker.
        String version = glGetString(GL_VERSION);
        if (version != null && version.contains("MobileGlues")) {
            return Backend.BOUND;
        }
        if ((caps.OpenGL45 || caps.GL_ARB_direct_state_access)
                && caps.glTextureSubImage2D != 0L && caps.glTextureParameteri != 0L) {
            return Backend.DSA;
        }
        return Backend.VANILLA;
    }

    public static void cycle(TextureAtlas atlas) {
        // Vanilla tick() calls this branch only on the render thread.
        // Leave the original loop and binding intact for custom sprite tickers.
        GLCapabilities caps = GL.getCapabilities();
        if (caps != cachedCaps) {
            cachedBackend = selectBackend(caps);
            cachedCaps = caps;
        }

        Backend previousBackend = activeBackend;
        int previousId = atlasId;
        atlasId = cachedBackend == Backend.DSA ? atlas.getId() : 0;
        activeBackend = cachedBackend;
        try {
            atlas.cycleAnimationFrames();
        } finally {
            activeBackend = previousBackend;
            atlasId = previousId;
        }
    }

    public static boolean tryUpload(NativeImage image, int level, int x, int y,
                                    int skipX, int skipY, int width, int height, boolean mipmap) {
        if (!RenderSystem.isOnRenderThread() || activeBackend == Backend.VANILLA) {
            return false;
        }

        // On the bound path vanilla sets both filters and uploads level zero.
        // With mipmaps disabled this leaves the entire upload to vanilla.
        if (activeBackend == Backend.BOUND && level == 0) {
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

        // Both paths use the same pixel unpack state, including sprite sheet offsets.
        GlStateManager._pixelStore(GL_UNPACK_ROW_LENGTH, width == image.getWidth() ? 0 : image.getWidth());
        GlStateManager._pixelStore(GL_UNPACK_SKIP_PIXELS, skipX);
        GlStateManager._pixelStore(GL_UNPACK_SKIP_ROWS, skipY);
        image.format().setUnpackPixelStoreState();
        int format = image.format().glFormat();
        if (activeBackend == Backend.BOUND) {
            GlStateManager._texSubImage2D(GL_TEXTURE_2D, level, x, y, width, height, format, GL_UNSIGNED_BYTE, pixels);
        } else {
            glTextureSubImage2D(atlasId, level, x, y, width, height, format, GL_UNSIGNED_BYTE, pixels);
        }
        return true;
    }
}
