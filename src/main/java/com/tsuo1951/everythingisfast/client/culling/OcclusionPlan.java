package com.tsuo1951.everythingisfast.client.culling;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.SectionPos;

/**
 * A conservative traversal for one camera section. Only the worker builds these
 * tables. All indices refer to the same frozen ordering as the render thread.
 */
final class OcclusionPlan {
    record Graph(long[] positions, long[] visibility, byte[] neighbors) {}

    private static final int[] DX = {0, 0, 0, 0, -1, 1};
    private static final int[] DY = {-1, 1, 0, 0, 0, 0};
    private static final int[] DZ = {0, 0, -1, 1, 0, 0};

    final int root;
    final int[] edges;
    private final byte[] possible;
    private final byte[] exits;
    private final long[] visibility;

    private OcclusionPlan(int root, long[] visibility) {
        this.root = root;
        this.visibility = visibility;
        edges = new int[visibility.length * 6];
        possible = new byte[visibility.length];
        exits = new byte[visibility.length];
    }

    static OcclusionPlan build(Graph graph, long origin) {
        long[] positions = graph.positions();
        Long2IntOpenHashMap index = new Long2IntOpenHashMap(positions.length);
        index.defaultReturnValue(-1);
        for (int i = 0; i < positions.length; i++) index.put(positions[i], i);

        int root = index.get(origin);
        if (root < 0) throw new IllegalStateException("Missing camera section");
        OcclusionPlan plan = new OcclusionPlan(root, graph.visibility());
        int[] queue = new int[positions.length];
        queue[0] = root;
        int end = 1;
        int cx = SectionPos.x(origin);
        int cy = SectionPos.y(origin);
        int cz = SectionPos.z(origin);

        // Every edge increases Manhattan distance by one. FIFO order guarantees
        // that all possible incoming faces are known before expanding a node.
        for (int cursor = 0; cursor < end; cursor++) {
            int node = queue[cursor];
            long pos = positions[node];
            int x = SectionPos.x(pos);
            int y = SectionPos.y(pos);
            int z = SectionPos.z(pos);
            int faces = node == root ? 63 : plan.possible[node];
            int mask = routes(graph.visibility()[node], faces) & graph.neighbors()[node];
            while (mask != 0) {
                int dir = Integer.numberOfTrailingZeros(mask);
                mask &= mask - 1;
                if ((x - cx) * DX[dir] + (y - cy) * DY[dir] + (z - cz) * DZ[dir] < 0) continue;

                int next = index.get(SectionPos.asLong(x + DX[dir], y + DY[dir], z + DZ[dir]));
                if (next < 0) throw new IllegalStateException("Missing adjacent section");
                plan.edges[node * 6 + dir] = next;
                plan.exits[node] |= 1 << dir;
                if (plan.possible[next] == 0) queue[end++] = next;
                plan.possible[next] |= 1 << (dir ^ 1);
            }
        }
        return plan;
    }

    int outgoing(int node, int incoming) {
        int mask = exits[node];
        // The current frustum can remove a path. Never allow a hidden parent
        // to open a route through a section with disconnected cavities.
        if (mask == 0 || incoming == possible[node]) return mask;
        return mask & routes(visibility[node], incoming);
    }

    private static int routes(long data, int faces) {
        int mask = 0;
        while (faces != 0) {
            int face = Integer.numberOfTrailingZeros(faces);
            mask |= (int) (data >>> (face * 8));
            faces &= faces - 1;
        }
        return mask & 63;
    }
}
