package com.tsuo1951.everythingisfast.client.batch;

import java.util.Arrays;

/** One render-thread cache per region and terrain pass. No GPU objects or native addresses. */
public final class DrawBatchCache {
    public static final int MIN_SECTIONS = 32;
    private static final int MAX_COMMANDS = 1024;

    private static final int COLD = -1;
    private static final int OVERSIZED = -2;

    public interface Owner {
        DrawBatchCache eif$cache(boolean create);
    }

    public interface Batch {
        int eif$size();
        void eif$save(int[] commands, int count);
        boolean eif$restore(int[] commands, int count);
    }

    private final byte[] sections = new byte[256];
    private int length;
    private int x, y, z;
    private boolean culling;
    private int[] commands;
    private int size = COLD;
    private boolean capture;

    public void invalidate() {
        length = 0;
        size = COLD;
        capture = false;
    }

    // For a section starting at 16*k, the two face tests change at 16*k-2 and
    // 16*k+19. The adjacent sections therefore share the interval [-2, 2].
    private static int faceBand(int block) {
        int offset = block & 15;
        return ((block >> 4) << 1) + (offset < 3 ? -1 : offset >= 14 ? 1 : 0);
    }

    public boolean tryRestore(Batch batch, byte[] order, int count, boolean cull, int cx, int cy, int cz) {
        capture = false;
        if (count < MIN_SECTIONS || count > sections.length) {
            return false;
        }

        if (cull) {
            cx = faceBand(cx);
            cy = faceBand(cy);
            cz = faceBand(cz);
        }
        // Compare the complete ordered list. Embeddium mutates the same list in place.
        if (length != count || cull != culling || (cull && (x != cx || y != cy || z != cz))
                || !Arrays.equals(sections, 0, count, order, 0, count)) {
            System.arraycopy(order, 0, sections, 0, count);
            length = count;
            culling = cull;
            x = cx;
            y = cy;
            z = cz;
            size = COLD;
            return false;
        }

        if (size >= 0) {
            return batch.eif$restore(commands, size);
        }
        // Only copy commands after the key has repeated. Avoid rebuilding a snapshot every frame.
        capture = size == COLD;
        return false;
    }

    public void afterFill(Batch batch) {
        if (!capture) {
            return;
        }
        capture = false;
        int n = batch.eif$size();
        if (n < 0 || n > MAX_COMMANDS) {
            size = OVERSIZED;
            return;
        }
        if (n > 0) {
            if (commands == null || commands.length < n * 2) {
                commands = new int[Integer.highestOneBit(n * 2 - 1) << 1];
            }
            batch.eif$save(commands, n);
        }
        size = n;
    }
}
