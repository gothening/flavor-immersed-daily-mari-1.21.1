package com.flavor_immersed_daily_mari;

final class BurrowRules {
    static final int PREPARE = 20;
    static final int SINK = 10;
    static final int RADIUS = 4;

    static boolean initial(int roll) { return roll >= 0 && roll < 5; }
    static long retryAt(long now, boolean shovel) { return now + (shovel ? 200 : 10); }
    static boolean ready(long now, long due) { return now >= due; }
    static boolean collectible(boolean wild, boolean dug, long now, long due) {
        return !wild || dug && now < due;
    }

    static boolean maySeed(boolean generated, boolean creative) { return generated || creative; }
    static boolean full(int same, int total, int cap, int classCap) {
        return same >= cap || total >= classCap;
    }
}
