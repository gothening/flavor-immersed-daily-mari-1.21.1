package com.flavor_immersed_daily_mari;

/** Absolute world time, never a sequence of queued triggers. */
record TidePhase(boolean rising, double progress, double strength) {
    static TidePhase at(long time, int duration, boolean enabled) {
        long day = Math.floorMod(time,24000L);
        double t = (day%12000)/(double)duration;
        return new TidePhase(day<12000, Math.min(t,1), enabled && t<1 ? Math.sin(Math.PI*t) : 0);
    }

    double front(double distance) {
        double center = 16*(rising ? 1-progress : progress);
        return strength*Math.max(0,1-Math.abs(distance-center)/4.5);
    }
}
