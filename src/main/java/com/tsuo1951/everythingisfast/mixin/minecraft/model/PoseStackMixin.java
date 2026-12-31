package com.tsuo1951.everythingisfast.mixin.minecraft.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tsuo1951.everythingisfast.client.model.ModelPoseStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.Deque;

@Mixin(PoseStack.class)
abstract class PoseStackMixin implements ModelPoseStack {
    @Shadow @Final private Deque<PoseStack.Pose> poseStack;
    @Shadow public abstract void pushPose();

    @Unique private PoseStack.Pose[] everythingisfast$free;
    @Unique private int everythingisfast$count;

    @Override
    public void everythingisfast$pushModelPose() {
        if (everythingisfast$count == 0) {
            pushPose();
            return;
        }

        PoseStack.Pose parent = poseStack.getLast();
        int index = --everythingisfast$count;
        PoseStack.Pose child = everythingisfast$free[index];
        everythingisfast$free[index] = null;
        child.pose().set(parent.pose());
        child.normal().set(parent.normal());
        poseStack.addLast(child);
    }

    @Override
    public void everythingisfast$popModelPose() {
        PoseStack.Pose child = poseStack.removeLast();
        // Allocate only for stacks used by model rendering. Deeper models still work.
        if (everythingisfast$free == null) {
            everythingisfast$free = new PoseStack.Pose[16];
        }
        if (everythingisfast$count < everythingisfast$free.length) {
            everythingisfast$free[everythingisfast$count++] = child;
        }
    }
}
