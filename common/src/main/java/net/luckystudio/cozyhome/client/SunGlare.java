package net.luckystudio.cozyhome.client;

public final class SunGlare {
    private static final long HOLD_MILLIS = 150L;
    private static final long FADE_MILLIS = 4000L;
    private static final float BUILD_PER_TICK = 1.0F / 60.0F;

    private static float peak;
    private static long lastSeen;

    private SunGlare() {
    }

    public static void look() {
        peak = Math.min(1.0F, strength() + BUILD_PER_TICK);
        lastSeen = System.currentTimeMillis();
    }

    public static float strength() {
        long fading = Math.max(0L, System.currentTimeMillis() - lastSeen - HOLD_MILLIS);
        return fading >= FADE_MILLIS ? 0.0F : peak * (1.0F - (float) fading / FADE_MILLIS);
    }
}
