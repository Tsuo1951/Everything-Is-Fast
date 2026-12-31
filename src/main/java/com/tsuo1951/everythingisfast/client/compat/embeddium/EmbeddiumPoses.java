package com.tsuo1951.everythingisfast.client.compat.embeddium;

import com.mojang.blaze3d.vertex.PoseStack;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Shares Embeddium's own stack cache without a hard dependency on the renderer. */
public final class EmbeddiumPoses {
    private static final MethodHandle SET_CACHING = findCachingToggle();

    private EmbeddiumPoses() {}

    private static MethodHandle findCachingToggle() {
        try {
            return MethodHandles.publicLookup().findVirtual(PoseStack.class,
                    "embeddium$setCachingEnabled", MethodType.methodType(void.class, boolean.class));
        } catch (NoSuchMethodException | IllegalAccessException unavailable) {
            // Older versions or configurations without Embeddium's MatrixStackMixin.
            return null;
        }
    }

    public static void push(PoseStack stack) throws Throwable {
        if (SET_CACHING == null || stack.getClass() != PoseStack.class) {
            stack.pushPose();
            return;
        }

        // The toggle is a nesting counter. Only enable it during the stack operation
        // so a custom renderer between push and pop keeps its original behavior.
        SET_CACHING.invokeExact(stack, true);
        try {
            stack.pushPose();
        } finally {
            SET_CACHING.invokeExact(stack, false);
        }
    }

    public static void pop(PoseStack stack) throws Throwable {
        if (SET_CACHING == null || stack.getClass() != PoseStack.class) {
            stack.popPose();
            return;
        }
        SET_CACHING.invokeExact(stack, true);
        try {
            stack.popPose();
        } finally {
            SET_CACHING.invokeExact(stack, false);
        }
    }
}
