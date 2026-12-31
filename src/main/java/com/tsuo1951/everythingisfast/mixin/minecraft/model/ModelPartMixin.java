package com.tsuo1951.everythingisfast.mixin.minecraft.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tsuo1951.everythingisfast.client.model.ModelPoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ModelPart.class, priority = 800)
abstract class ModelPartMixin {
    @Unique private static final String EIF_RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V";

    @Redirect(method = EIF_RENDER, require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V"))
    private void everythingisfast$push(PoseStack stack) {
        if (stack.getClass() == PoseStack.class) {
            ((ModelPoseStack) stack).everythingisfast$pushModelPose();
        } else {
            stack.pushPose();
        }
    }

    @Redirect(method = EIF_RENDER, require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void everythingisfast$pop(PoseStack stack) {
        if (stack.getClass() == PoseStack.class) {
            ((ModelPoseStack) stack).everythingisfast$popModelPose();
        } else {
            stack.popPose();
        }
    }
}
