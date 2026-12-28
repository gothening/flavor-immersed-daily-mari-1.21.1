package com.flavor_immersed_daily_mari;

/** Horizontal coordinates are in biome quarts. No chunk access. */
public final class Shoreline {
    public enum Kind { OCEAN, COAST, OTHER }
    public interface Grid { Kind at(int x, int z); }
    public record Edge(int dx, int dz) {
        public int distanceSquared() { return dx * dx + dz * dz; }
    }

    private Shoreline() {}

    public static Edge find(Grid grid, int x, int z) {
        if (grid.at(x, z) != Kind.OCEAN) return null;
        Edge best = null;
        int nearest = 6;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int distance = dx * dx + dz * dz;
                if (distance == 0 || distance >= nearest || grid.at(x + dx, z + dz) != Kind.COAST) continue;
                if (distance >= 4 && grid.at(x + dx / 2, z + dz / 2) != Kind.OCEAN) continue;
                best = new Edge(dx, dz);
                nearest = distance;
            }
        }
        if (best == null) return null;
        // Keep a central channel when opposite shores compete.
        int sx = Integer.signum(best.dx());
        int sz = Integer.signum(best.dz());
        int reach = Math.max(Math.abs(best.dx()), Math.abs(best.dz()));
        for (int i = 1; i <= reach + 1; i++) {
            if (grid.at(x - sx * i, z - sz * i) != Kind.OCEAN) return null;
        }
        return best;
    }

    public static int patch(long seed, int x, int z) {
        int u = Math.floorDiv(x+(int)Math.round(2*Math.sin(z*.31)),4);
        int v = Math.floorDiv(z+(int)Math.round(2*Math.sin(x*.29)),4);
        long h = seed ^ u*341873128712L ^ v*132897987541L;
        h = (h ^ (h >>> 33))*0xff51afd7ed558ccdL;
        return Math.floorMod(h ^ (h >>> 33),100);
    }

    public static int floor(long seed, int x, int z, int sea) {
        long hash = seed ^ Math.floorDiv(x, 3) * 341873128712L ^ Math.floorDiv(z, 3) * 132897987541L;
        hash = (hash ^ (hash >>> 33)) * 0xff51afd7ed558ccdL;
        return sea - 1 - ((hash >>> 61) < 2 ? 1 : 0);
    }
}
