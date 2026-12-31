package com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import com.tsuo1951.everythingisfast.client.batch.DrawBatchCache;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Pointer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.nio.IntBuffer;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.gl.device.MultiDrawBatch", remap = false)
abstract class BatchMixin implements DrawBatchCache.Batch {
    @Shadow @Final private int capacity;
    @Shadow @Final public long pElementPointer;
    @Shadow @Final public long pElementCount;
    @Shadow @Final public long pBaseVertex;
    @Shadow public int size;

    // Views have exactly the lifetime of the original fixed-capacity batch.
    @Unique private IntBuffer eif$counts;
    @Unique private IntBuffer eif$vertices;

    @Unique
    private void eif$initViews() {
        eif$counts = MemoryUtil.memIntBuffer(pElementCount, capacity);
        eif$vertices = MemoryUtil.memIntBuffer(pBaseVertex, capacity);
    }

    @Override
    public int eif$size() {
        return size <= capacity ? size : -1;
    }

    @Override
    public void eif$save(int[] commands, int count) {
        if (eif$counts == null) {
            eif$initViews();
        }
        eif$counts.get(0, commands, 0, count);
        eif$vertices.get(0, commands, count, count);
    }

    @Override
    public boolean eif$restore(int[] commands, int count) {
        if (count > capacity) {
            return false;
        }
        if (count > 0) {
            if (eif$counts == null) {
                eif$initViews();
            }
            eif$counts.put(0, commands, 0, count);
            eif$vertices.put(0, commands, count, count);
            // Sorted passes share this batch and can leave nonzero offsets behind.
            MemoryUtil.memSet(pElementPointer, 0, (long) count * Pointer.POINTER_SIZE);
        }
        size = count;
        return true;
    }
}
