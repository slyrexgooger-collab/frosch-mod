package de.slyrex.frosch.art;

/**
 * How the frames of an animated texture play: step i shows frame order[i]
 * for ticks[i] game ticks (20 ticks = 1 second), then the loop starts again.
 */
public record Anim(int[] order, int[] ticks) {
    public int total() {
        int sum = 0;
        for (int t : ticks) sum += t;
        return Math.max(1, sum);
    }

    /** The frame shown at the given tick. */
    public int frameAt(long tick) {
        long k = Math.floorMod(tick, (long) total());
        for (int i = 0; i < order.length; i++) {
            if (k < ticks[i]) return order[i];
            k -= ticks[i];
        }
        return order[0];
    }

    /** The .mcmeta text Minecraft reads next to the texture. */
    public String json(int w, int h) {
        StringBuilder sb = new StringBuilder("{\"animation\":{\"width\":").append(w).append(",\"height\":").append(h).append(",\"frames\":[");
        for (int i = 0; i < order.length; i++) {
            if (i > 0) sb.append(',');
            sb.append("{\"index\":").append(order[i]).append(",\"time\":").append(ticks[i]).append('}');
        }
        return sb.append("]}}").toString();
    }
}
