package com.tsuo1951.everythingisfast.client.culling;

import net.minecraft.core.SectionPos;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Resolve the optional mod once, using the lookup supplied by the culler itself. */
final class EmbeddiumCalls {
    private final MethodHandle camera;
    private final MethodHandle visible;
    private final MethodHandle visit;

    EmbeddiumCalls(MethodHandles.Lookup lookup) throws ReflectiveOperationException {
        Class<?> owner = lookup.lookupClass();
        ClassLoader loader = owner.getClassLoader();
        Class<?> visitor = loader.loadClass(owner.getName() + "$Visitor");
        Class<?> viewport = loader.loadClass("me.jellysquid.mods.sodium.client.render.viewport.Viewport");
        Class<?> section = loader.loadClass("me.jellysquid.mods.sodium.client.render.chunk.RenderSection");

        camera = lookup.findVirtual(viewport, "getChunkCoord", MethodType.methodType(SectionPos.class))
                .asType(MethodType.methodType(SectionPos.class, Object.class));
        visible = lookup.findStatic(owner, "isSectionVisible",
                        MethodType.methodType(boolean.class, section, viewport, float.class))
                .asType(MethodType.methodType(boolean.class, Object.class, Object.class, float.class));
        visit = lookup.findVirtual(visitor, "visit", MethodType.methodType(void.class, section, boolean.class))
                .asType(MethodType.methodType(void.class, Object.class, Object.class, boolean.class));
    }

    long origin(Object viewport) throws Throwable {
        return ((SectionPos) camera.invokeExact(viewport)).asLong();
    }

    boolean visible(Object section, Object viewport, float distance) throws Throwable {
        return (boolean) visible.invokeExact(section, viewport, distance);
    }

    void visit(Object visitor, Object section, boolean visible) throws Throwable {
        visit.invokeExact(visitor, section, visible);
    }
}
