package com.tsuo1951.everythingisfast.client.culling;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceMaps;
import org.slf4j.Logger;

import java.lang.invoke.MethodHandles;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public final class AsyncCulling {
    public interface Section {
        long eif$visibility();
        int eif$neighbors();
        void eif$mark(int frame, int incoming);
    }

    private static final Logger LOG = LogUtils.getLogger();
    private static final AtomicLong REVISION = new AtomicLong();
    private static final int STABLE_UPDATES = 4;
    private static final int MAX_SECTIONS = 32768;
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(
            0, 1, 15, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1), action -> {
                Thread thread = new Thread(action, "EIF Occlusion");
                thread.setDaemon(true);
                thread.setPriority(Thread.NORM_PRIORITY - 1);
                return thread;
            });

    private EmbeddiumCalls calls;
    private long revision = -1;
    private long origin;
    private boolean announced;
    private int stable;
    private int size;
    private Section[] sections;
    private OcclusionPlan.Graph graph;
    private CompletableFuture<OcclusionPlan> pending;
    private OcclusionPlan active;
    private byte[] incoming;
    private int[] queue;

    public AsyncCulling(MethodHandles.Lookup lookup) {
        try {
            calls = new EmbeddiumCalls(lookup);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            disable(failure);
        }
    }

    public static void invalidate() {
        REVISION.incrementAndGet();
    }

    public void reset() {
        discardPlan();
        stable = 0;
        graph = null;
        sections = null;
    }

    public boolean collect(Long2ReferenceMap<?> loaded, Object visitor, Object viewport,
                           float distance, int frame) {
        if (calls == null) return false;
        try {
            long current = REVISION.get();
            int count = loaded.size();
            if (revision != current || size != count) {
                revision = current;
                size = count;
                reset();
            }
            if (count < 256 || count > MAX_SECTIONS) return false;

            long camera = calls.origin(viewport);
            if (origin != camera) {
                origin = camera;
                stable = 0;
                discardPlan();
            }
            // Skip churn during terrain generation, teleports and outside-world views.
            if (stable < STABLE_UPDATES) {
                stable++;
                return false;
            }
            if (active == null) {
                if (pending == null) {
                    if (!(loaded.get(camera) instanceof Section)) return false;
                    if (graph == null) snapshot(loaded);
                    pending = submit(graph, camera);
                    return false;
                }
                active = pending.getNow(null);
                if (active == null) return false;
                pending = null;
            }
            if (REVISION.get() != revision || loaded.get(camera) != sections[active.root]) return false;
        } catch (RejectedExecutionException busy) {
            return false;
        } catch (CompletionException failure) {
            disable(failure.getCause());
            return false;
        } catch (Throwable failure) {
            if (failure instanceof Error error) throw error;
            disable(failure);
            return false;
        }

        // A visitor mutates render lists. Never retry a partially applied traversal.
        try {
            apply(active, visitor, viewport, distance, frame);
            if (!announced) {
                announced = true;
                LOG.info("EIF async occlusion plan active ({} loaded sections)", size);
            }
            return true;
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException("Embeddium traversal failed", failure);
        }
    }

    private void snapshot(Long2ReferenceMap<?> loaded) {
        long[] positions = new long[size];
        long[] visibility = new long[size];
        byte[] neighbors = new byte[size];
        sections = new Section[size];
        var entries = Long2ReferenceMaps.fastIterator(loaded);
        for (int i = 0; i < size; i++) {
            var entry = entries.next();
            Section section = (Section) entry.getValue();
            sections[i] = section;
            positions[i] = entry.getLongKey();
            visibility[i] = section.eif$visibility();
            neighbors[i] = (byte) section.eif$neighbors();
        }
        graph = new OcclusionPlan.Graph(positions, visibility, neighbors);
        if (queue == null || queue.length < size) {
            queue = new int[size];
            incoming = new byte[size];
        }
    }

    // Static so a queued job cannot retain the culler, its world or live sections.
    private static CompletableFuture<OcclusionPlan> submit(OcclusionPlan.Graph graph, long camera) {
        return CompletableFuture.supplyAsync(() -> OcclusionPlan.build(graph, camera), WORKER);
    }

    private void apply(OcclusionPlan plan, Object visitor, Object viewport, float distance, int frame)
            throws Throwable {
        int end = 1;
        queue[0] = plan.root;
        for (int cursor = 0; cursor < end; cursor++) {
            int node = queue[cursor];
            int faces = incoming[node];
            incoming[node] = 0;
            Section section = sections[node];
            section.eif$mark(frame, faces);
            boolean visible = cursor == 0 || calls.visible(section, viewport, distance);
            calls.visit(visitor, section, visible);
            if (!visible) continue;

            int mask = plan.outgoing(node, faces);
            while (mask != 0) {
                int dir = Integer.numberOfTrailingZeros(mask);
                mask &= mask - 1;
                int next = plan.edges[node * 6 + dir];
                if (incoming[next] == 0) queue[end++] = next;
                incoming[next] |= 1 << (dir ^ 1);
            }
        }
    }

    private void discardPlan() {
        active = null;
        if (pending != null) {
            pending.cancel(false);
            pending = null;
        }
    }

    private void disable(Throwable failure) {
        calls = null;
        reset();
        LOG.warn("EIF async culling unavailable, keeping Embeddium's traversal", failure);
    }
}
