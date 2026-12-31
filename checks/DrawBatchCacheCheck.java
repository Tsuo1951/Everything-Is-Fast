import com.tsuo1951.everythingisfast.client.batch.DrawBatchCache;

import java.util.Arrays;

// Run with assertions enabled. Requires only the cache class and Java 17.
public final class DrawBatchCacheCheck implements DrawBatchCache.Batch {
    private final DrawBatchCache cache = new DrawBatchCache();
    private final byte[] order = new byte[64];
    private final int[] actual = new int[4096];
    private int size;

    @Override public int eif$size() { return size; }
    @Override public void eif$save(int[] dst, int n) {
        System.arraycopy(actual, 0, dst, 0, 2 * n);
    }
    @Override public boolean eif$restore(int[] src, int n) {
        if (n > 0) System.arraycopy(src, 0, actual, 0, 2 * n);
        size = n;
        return true;
    }

    private boolean draw(int x, boolean cull, int revision) {
        // Independent reference using the two X-facing inequalities for each section.
        int[] expected = new int[256];
        int n = 0;
        for (byte section : order) {
            int start = section * 16;
            if (!cull || x > start - 3) expected[n++] = 2 * section;
            if (!cull || x < start + 19) expected[n++] = 2 * section + 1;
        }
        Arrays.fill(expected, n, n * 2, revision);
        Arrays.fill(actual, -999);
        boolean hit = cache.tryRestore(this, order, order.length, cull, x, 0, 0);
        if (!hit) {
            size = n;
            System.arraycopy(expected, 0, actual, 0, 2 * n);
            cache.afterFill(this);
        }
        assert size == n && Arrays.equals(actual, 0, 2 * n, expected, 0, 2 * n);
        return hit;
    }

    public static void main(String[] args) {
        if (!DrawBatchCacheCheck.class.desiredAssertionStatus()) throw new IllegalStateException("Run with -ea");
        DrawBatchCacheCheck test = new DrawBatchCacheCheck();
        for (int i = 0; i < test.order.length; i++) test.order[i] = (byte) (i - 32);
        for (int x = -530; x <= 530; x++) {
            test.draw(x, true, 1);
            test.draw(x, true, 1);
            assert test.draw(x, true, 1);
        }
        assert !test.draw(530, false, 1);
        assert !test.draw(530, false, 1);
        assert test.draw(-42, false, 1);
        test.order[0] = 31;
        test.order[63] = -32;
        assert !test.draw(-42, false, 1);
        test.draw(-42, false, 1);
        assert test.draw(-42, false, 1);
        test.cache.invalidate();
        assert !test.draw(-42, false, 2);
        assert !test.cache.tryRestore(test, test.order, 8, false, 0, 0, 0);
        for (int count : new int[]{0, 1024, 1025}) {
            test.cache.invalidate();
            test.size = count;
            for (int i = 0; i < 2; i++) {
                assert !test.cache.tryRestore(test, test.order, 64, true, 0, 0, 0);
                test.cache.afterFill(test);
            }
            test.size = -1;
            boolean hit = test.cache.tryRestore(test, test.order, 64, true, 0, 0, 0);
            assert hit == (count <= 1024);
            if (hit) assert test.size == count;
        }
        System.out.println("DrawBatchCache checks passed");
    }
}
