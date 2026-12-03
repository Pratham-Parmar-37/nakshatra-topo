package com.nakshatra.wallpaper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

public final class WheelRenderer {
    static final int BG = 0xFF080B1A, GOLD = 0xFFE8C36A, TEXT = 0xFFECEAF4, DIM = 0xFF9A9DBA, LINE = 0xFF2D325A;
    static final int[] COLOR = {0xFFFFB020,0xFFE9EEF7,0xFFFF6155,0xFF5BD68A,0xFFFFD84D,0xFFFFA8D8,0xFF7FA8FF,0xFFB39AEF,0xFFC4A585};
    static final String[] CODE = {"Su","Mo","Ma","Me","Ju","Ve","Sa","Ra","Ke"};
    static final String[] SHORT = {"Ashw","Bhar","Krit","Rohi","Mrig","Ardr","Puna","Push","Ashl","Magh","P.Phal",
        "U.Phal","Hast","Chit","Swat","Vish","Anur","Jyes","Mula","P.Asha","U.Asha","Shra","Dhan","Shat","P.Bhad","U.Bhad","Reva"};
    static final String[] RSHORT = {"Mesh","Vrish","Mith","Kark","Simh","Kany","Tula","Vrisc","Dhan","Maka","Kumb","Meen"};

    /** Designed on a 1000 x 2222 canvas and scaled to fit; the top is left clear for the lock-screen clock. */
    public static void draw(Painter p, int w, int h, long now, TimeZone zone) {
        float u = Math.min(w / 1000f, h / 2222f);
        float ox = (w - 1000 * u) / 2, oy = (h - 2222 * u) / 2;
        p.fill(BG);
        Random rnd = new Random(7);
        for (int i = 0; i < 220; i++)
            p.circle(rnd.nextFloat() * w, rnd.nextFloat() * h, (0.6f + rnd.nextFloat() * 1.6f) * u,
                     ((40 + rnd.nextInt(110)) << 24) | 0xFFFFFF);

        double[] lon = Sky.positions(now);
        int moonNak = Sky.nakshatra(lon[1]);
        SimpleDateFormat stamp = new SimpleDateFormat("EEE d MMM yyyy  •  HH:mm z", Locale.ENGLISH);
        stamp.setTimeZone(zone);
        p.text(stamp.format(new Date(now)), ox + 500 * u, oy + 455 * u, 30 * u, DIM, 0, 0, false);

        float cx = ox + 500 * u, cy = oy + 975 * u;
        p.circle(cx, cy, 478 * u, 0xE0111634);
        float step = 360f / 27;
        for (int i = 0; i < 27; i++) {
            if (i == moonNak) p.arc(cx, cy, 432 * u, -90 + i * step, step, 92 * u, 0xFF5A4A1E);
            spoke(p, cx, cy, i * step, 386 * u, 478 * u, 2 * u, LINE);
            float mid = (i + 0.5f) * step, turn = mid > 90 && mid < 270 ? mid + 180 : mid;
            float[] at = polar(cx, cy, 448 * u, mid);
            p.text(SHORT[i], at[0], at[1], 23 * u, i == moonNak ? GOLD : TEXT, 0, turn, i == moonNak);
            at = polar(cx, cy, 411 * u, mid);
            p.text(String.valueOf(i + 1), at[0], at[1], 19 * u, DIM, 0, turn, false);
        }
        for (int i = 0; i < 108; i++) spoke(p, cx, cy, i * step / 4, 386 * u, 394 * u, 1.5f * u, DIM);
        for (int i = 0; i < 12; i++) {
            spoke(p, cx, cy, i * 30, 332 * u, 386 * u, 2 * u, GOLD);
            float mid = i * 30 + 15, turn = mid > 90 && mid < 270 ? mid + 180 : mid;
            float[] at = polar(cx, cy, 359 * u, mid);
            p.text(RSHORT[i], at[0], at[1], 22 * u, DIM, 0, turn, false);
        }
        p.ring(cx, cy, 478 * u, 3 * u, GOLD);
        p.ring(cx, cy, 386 * u, 2 * u, LINE);
        p.ring(cx, cy, 332 * u, 2 * u, GOLD);

        // Grahas: exact longitude is the dot on the inner ring; badges step inward to avoid overlap.
        float[] lanes = {292, 232, 175};
        float[][] used = new float[9][];
        for (int g = 0; g < 9; g++) {
            float[] pos = null;
            search:
            for (float nudge : new float[]{0, 7, -7, 14, -14, 21, -21}) {
                for (float lane : lanes) {
                    float[] candidate = polar(cx, cy, lane * u, (float) lon[g] + nudge);
                    if (pos == null) pos = candidate;
                    boolean clear = true;
                    for (int k = 0; k < g; k++)
                        if (Math.hypot(candidate[0] - used[k][0], candidate[1] - used[k][1]) < 62 * u) clear = false;
                    if (clear) { pos = candidate; break search; }
                }
            }
            used[g] = pos;
        }
        for (int g = 0; g < 9; g++) {
            float[] dot = polar(cx, cy, 332 * u, (float) lon[g]);
            p.line(used[g][0], used[g][1], dot[0], dot[1], 1.5f * u, (COLOR[g] & 0xFFFFFF) | 0x80000000);
            p.circle(dot[0], dot[1], 6 * u, COLOR[g]);
        }
        for (int g = 0; g < 9; g++) {
            p.circle(used[g][0], used[g][1], 29 * u, COLOR[g]);
            p.text(CODE[g], used[g][0], used[g][1], 27 * u, BG, 0, 0, true);
        }

        // The observer is shown INSIDE the wheel so the reference frame is unmistakable.
        // The marker is a visual location cue; topocentric coordinates are calculated in Sky.
        drawMumbaiCenterGlobe(p, cx, cy - 66 * u, 48 * u, u);
        p.text("MUMBAI  •  TOPOCENTRIC", cx, cy - 3 * u, 18 * u, GOLD, 0, 0, true);
        p.text("19.0760 N  72.8777 E", cx, cy + 20 * u, 14 * u, DIM, 0, 0, false);
        String name = Sky.NAKSHATRA[moonNak];
        p.text(name, cx, cy + 59 * u, (name.length() > 12 ? 27 : 34) * u, GOLD, 0, 0, true);
        p.text("Pada " + Sky.pada(lon[1]), cx, cy + 91 * u, 24 * u, TEXT, 0, 0, false);

        SimpleDateFormat until = new SimpleDateFormat("d MMM, HH:mm", Locale.ENGLISH);
        until.setTimeZone(zone);
        p.text("Moon in " + name + " until " + until.format(new Date(Sky.moonNextChange(now))),
               cx, oy + 1500 * u, 32 * u, GOLD, 0, 0, true);
        p.text(Sky.tithiAt(now), cx, oy + 1545 * u, 28 * u, TEXT, 0, 0, false);

        float y = 1610;
        String[] head = {"Graha", "Nakshatra", "Pada", "Rashi degree"};
        float[] col = {105, 285, 660, 945};
        for (int c = 0; c < 4; c++)
            p.text(head[c], ox + col[c] * u, oy + y * u, 24 * u, DIM, c == 3 ? 1 : c == 2 ? 0 : -1, 0, false);
        for (int g = 0; g < 9; g++) {
            float ry = oy + (y + 52 + g * 48) * u;
            p.line(ox + 55 * u, ry - 24 * u, ox + 945 * u, ry - 24 * u, 1 * u, LINE);
            p.circle(ox + 72 * u, ry, 11 * u, COLOR[g]);
            boolean retro = g < 7 && Sky.retrograde(g, now);
            p.text(Sky.GRAHA[g] + (retro ? " (R)" : ""), ox + col[0] * u, ry, 29 * u, TEXT, -1, 0, false);
            p.text(Sky.NAKSHATRA[Sky.nakshatra(lon[g])], ox + col[1] * u, ry, 29 * u, TEXT, -1, 0, false);
            p.text(String.valueOf(Sky.pada(lon[g])), ox + col[2] * u, ry, 29 * u, TEXT, 0, 0, false);
            p.text(degree(lon[g]), ox + col[3] * u, ry, 29 * u, TEXT, 1, 0, false);
        }
    }


    /** Compact Earth marker placed at the centre of the Nakshatra wheel.
     * India is visible and Mumbai is marked on the west coast. */
    static void drawMumbaiCenterGlobe(Painter p, float cx, float cy, float r, float u) {
        p.circle(cx, cy, r, 0xFF102A46);
        p.circle(cx, cy, r * 0.94f, 0xFF173B58);
        p.ring(cx, cy, r * 0.68f, 1.0f * u, 0x665D91A8);
        p.ring(cx, cy, r * 0.34f, 0.9f * u, 0x555D91A8);
        for (int i = -2; i <= 2; i++) {
            float x = cx + i * r * 0.27f;
            float half = (float)Math.sqrt(Math.max(0, r*r - (x-cx)*(x-cx)));
            p.line(x, cy-half, x, cy+half, 0.65f*u, 0x555D91A8);
        }
        p.ring(cx, cy, r, 1.6f * u, 0xFF6C9BB4);

        // Simplified India silhouette in the same orthographic projection as the location globe.
        double[][] india = {
            {68.0,23.0},{70.0,22.0},{72.0,21.0},{73.0,19.0},{72.5,17.0},
            {73.5,15.0},{75.0,12.0},{77.0,8.5},{79.0,10.0},{80.5,13.0},
            {82.0,16.0},{84.0,18.0},{87.0,21.0},{89.0,23.0},{88.0,26.0},
            {85.0,28.0},{82.0,27.5},{79.0,29.0},{76.0,30.5},{74.0,28.5},
            {72.0,26.0},{70.0,25.0}
        };
        float[] xy = new float[india.length * 2];
        for (int i = 0; i < india.length; i++) {
            float[] q = globePoint(cx, cy, r * 0.88f, india[i][0], india[i][1]);
            xy[2*i] = q[0]; xy[2*i+1] = q[1];
        }
        p.polygon(xy, 0xFF477D68);
        float[] mumbai = globePoint(cx, cy, r * 0.88f, Sky.OBSERVER_LON_DEG, Sky.OBSERVER_LAT_DEG);
        p.circle(mumbai[0], mumbai[1], 3.7f*u, 0xFFFFD36B);
        p.circle(mumbai[0], mumbai[1], 7.2f*u, 0x66FFD36B);
        p.ring(cx, cy, r, 1.6f*u, 0xFF6C9BB4);
    }

    /** Small stylised globe centred on India, with Mumbai marked on the west coast. */
    static void drawMumbaiGlobe(Painter p, float cx, float cy, float r, float u) {
        p.circle(cx, cy, r, 0xFF102A46);
        p.circle(cx, cy, r * 0.96f, 0xFF173B58);
        // Latitude and longitude graticule, clipped visually by the globe's circular edge.
        p.ring(cx, cy, r * 0.70f, 1.1f * u, 0x665D91A8);
        p.ring(cx, cy, r * 0.38f, 1.0f * u, 0x555D91A8);
        for (int i = -2; i <= 2; i++) {
            float x = cx + i * r * 0.27f;
            float half = (float)Math.sqrt(Math.max(0, r*r - (x-cx)*(x-cx)));
            p.line(x, cy-half, x, cy+half, 0.8f*u, 0x555D91A8);
        }
        p.ring(cx, cy, r, 2.0f * u, 0xFF6C9BB4);

        // Simplified India silhouette in an orthographic globe projection.
        double[][] india = {
            {68.0,23.0},{70.0,22.0},{72.0,21.0},{73.0,19.0},{72.5,17.0},
            {73.5,15.0},{75.0,12.0},{77.0,8.5},{79.0,10.0},{80.5,13.0},
            {82.0,16.0},{84.0,18.0},{87.0,21.0},{89.0,23.0},{88.0,26.0},
            {85.0,28.0},{82.0,27.5},{79.0,29.0},{76.0,30.5},{74.0,28.5},
            {72.0,26.0},{70.0,25.0}
        };
        float[] xy = new float[india.length * 2];
        for (int i = 0; i < india.length; i++) {
            float[] q = globePoint(cx, cy, r * 0.88f, india[i][0], india[i][1]);
            xy[2*i] = q[0]; xy[2*i+1] = q[1];
        }
        p.polygon(xy, 0xFF477D68);

        float[] mumbai = globePoint(cx, cy, r * 0.88f, Sky.OBSERVER_LON_DEG, Sky.OBSERVER_LAT_DEG);
        p.circle(mumbai[0], mumbai[1], 5.0f*u, 0xFFFFD36B);
        p.circle(mumbai[0], mumbai[1], 9.0f*u, 0x66FFD36B);
        p.text("MUMBAI", cx + 112*u, cy - 12*u, 22*u, GOLD, -1, 0, true);
        p.text("19.0760 N  72.8777 E", cx + 112*u, cy + 17*u, 16*u, DIM, -1, 0, false);
    }

    /** Orthographic projection with the globe centred at 80E, 20N. */
    static float[] globePoint(float cx, float cy, float r, double lonDeg, double latDeg) {
        double lon0 = Math.toRadians(80.0), lat0 = Math.toRadians(20.0);
        double lon = Math.toRadians(lonDeg), lat = Math.toRadians(latDeg);
        double dl = lon - lon0;
        double x = Math.cos(lat) * Math.sin(dl);
        double y = Math.sin(lat) * Math.cos(lat0) - Math.cos(lat) * Math.cos(dl) * Math.sin(lat0);
        return new float[]{cx + (float)(r*x), cy - (float)(r*y)};
    }

    static String degree(double lon) {
        int minutes = (int) (Sky.norm(lon) * 60);
        return String.format(Locale.ENGLISH, "%s %02d°%02d'", RSHORT[minutes / 1800 % 12], minutes % 1800 / 60, minutes % 60);
    }

    /** Position of a longitude: 0 degrees at 12 o'clock, increasing clockwise. */
    static float[] polar(float cx, float cy, float r, float lon) {
        double a = Math.toRadians(lon - 90);
        return new float[]{cx + (float) (r * Math.cos(a)), cy + (float) (r * Math.sin(a))};
    }

    static void spoke(Painter p, float cx, float cy, float lon, float r1, float r2, float width, int color) {
        float[] a = polar(cx, cy, r1, lon), b = polar(cx, cy, r2, lon);
        p.line(a[0], a[1], b[0], b[1], width, color);
    }

    /** Phase as seen from the northern hemisphere: waxing Moon is lit on the right. */
    static void moonDisc(Painter p, float x, float y, float r, double elongation) {
        p.circle(x, y, r, 0xFF2A2F4D);
        int n = 48;
        float[] xy = new float[(n + 1) * 4];
        int side = elongation < 180 ? 1 : -1;
        double k = Math.cos(Math.toRadians(elongation));
        for (int i = 0; i <= n; i++) {
            double a = -Math.PI / 2 + Math.PI * i / n;
            xy[2 * i] = x + side * (float) (r * Math.cos(a));
            xy[2 * i + 1] = y + (float) (r * Math.sin(a));
            int j = 2 * (2 * n + 1 - i);
            xy[j] = x + side * (float) (r * k * Math.cos(a));
            xy[j + 1] = xy[2 * i + 1];
        }
        p.polygon(xy, 0xFFE9EEF7);
    }
}
