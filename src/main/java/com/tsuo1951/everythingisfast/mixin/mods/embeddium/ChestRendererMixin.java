package com.tsuo1951.everythingisfast.mixin.mods.embeddium;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tsuo1951.everythingisfast.client.compat.embeddium.EmbeddiumPoses;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ChestRenderer.class, priority = 800)
abstract class ChestRendererMixin {
    @Unique private static final String EIF_RENDER = "render(Lnet/minecraft/world/level/block/entity/BlockEntity;F"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V";

    @Redirect(method = EIF_RENDER, require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
    private void everythingisfast$push(PoseStack stack) throws Throwable {
        EmbeddiumPoses.push(stack);
    }

    @Redirect(method = EIF_RENDER, require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void everythingisfast$pop(PoseStack stack) throws Throwable {
        EmbeddiumPoses.pop(stack);
    }
}
