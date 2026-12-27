package com.nakshatra.wallpaper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

public final class WheelRenderer {
    static final int BG = 0xFF080B1A, GOLD = 0xFFE8C36A, TEXT = 0xFFECEAF4, DIM = 0xFF9A9DBA, LINE = 0xFF2D325A;
    // Planet badge colours: original nine grahas retained; Uranus, Neptune and Pluto appended;
    // Lagna keeps its original teal colour.
    static final int[] COLOR = {0xFFFFB020,0xFFE9EEF7,0xFFFF6155,0xFF5BD68A,0xFFFFD84D,0xFFFFA8D8,0xFF7FA8FF,0xFFB39AEF,0xFFC4A585,
                                0xFF49D8D0,0xFF527CFF,0xFFB7A2C8,0xFF4FD1C5};
    static final String[] CODE = {"Su","Mo","Ma","Me","Ju","Ve","Sa","Ra","Ke","Ur","Ne","Pl","La"};
    // User-selected devotional associations for the classical Navagrahas and modern outer-planet extensions.
    // Lagna intentionally has no deity label.
    static final String[] DEITY = {"Rama","Parvati","Hanuman","Ganesha","Vishnu","Lakshmi","Hanuman",
                                   "Durga","Ganesha","Indra","Varuna","Yama",""};
    // Vimshottari Nakshatra lords in order: Ketu, Venus, Sun, Moon, Mars, Rahu, Jupiter, Saturn, Mercury.
    // The 9-lord sequence repeats three times across the 27 Nakshatras; values index the matching planet colour.
    static final int[] NAKSHATRA_LORD_COLOR = {8,5,0,1,2,7,4,6,3, 8,5,0,1,2,7,4,6,3, 8,5,0,1,2,7,4,6,3};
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

        double[] lon = java.util.Arrays.copyOf(Sky.positions(now), 13);   // twelve planets, then the lagna
        lon[12] = Sky.lagna(now);
        SolarGeometry.Relation[] sunRelations = SolarGeometry.nearSun(now);
        int moonNak = Sky.nakshatra(lon[1]);
        SimpleDateFormat stamp = new SimpleDateFormat("EEE d MMM yyyy  •  HH:mm z", Locale.ENGLISH);
        stamp.setTimeZone(zone);
        p.text(Place.NAME + "  •  " + stamp.format(new Date(now)), ox + 500 * u, oy + 455 * u, 30 * u, DIM, 0, 0, false);

        float cx = ox + 500 * u, cy = oy + 975 * u;
        p.circle(cx, cy, 478 * u, 0xE0111634);
        float step = 360f / 27;
        for (int i = 0; i < 27; i++) {
            if (i == moonNak) p.arc(cx, cy, 432 * u, -90 + i * step, step, 92 * u, 0xFF5A4A1E);
            spoke(p, cx, cy, i * step, 386 * u, 478 * u, 2 * u, LINE);
            float mid = (i + 0.5f) * step, turn = mid > 90 && mid < 270 ? mid + 180 : mid;
            float[] at = polar(cx, cy, 448 * u, mid);
            p.text(SHORT[i], at[0], at[1], 23 * u, COLOR[NAKSHATRA_LORD_COLOR[i]], 0, turn, true);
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

        // Twelve subtle dotted guides link Mumbai's Earth globe to the twelve whole-sign house sectors.
        // Boundaries remain aligned with sidereal sign boundaries; only the house numbers depend on Lagna.
        float earthX = cx, earthY = cy - 52 * u, earthRadius = 44 * u;
        for (int i = 0; i < 12; i++) {
            float[] edge = polar(cx, cy, 332 * u, i * 30f);
            float dx = edge[0] - earthX, dy = edge[1] - earthY;
            float length = (float) Math.hypot(dx, dy);
            for (float distance = earthRadius + 5 * u; distance < length; distance += 10 * u) {
                float t = distance / length;
                p.circle(earthX + dx * t, earthY + dy * t, 1.6f * u, 0x557F8AAE);
            }
        }
        // Whole-sign Vedic houses: the Rashi containing the live Mumbai Lagna is House 1.
        // Houses 2–12 continue in zodiac order; the fixed wheel and all planet longitudes stay unchanged.
        int lagnaRashi = (int) (Sky.norm(lon[12]) / 30.0) % 12;
        for (int house = 0; house < 12; house++) {
            int rashiIndex = (lagnaRashi + house) % 12;
            float mid = rashiIndex * 30f + 15f;
            float turn = mid > 90 && mid < 270 ? mid + 180 : mid;
            float[] label = polar(cx, cy, 339 * u, mid);
            p.text(String.valueOf(house + 1), label[0], label[1], 23 * u, 0xC8D0DAEE, 0, turn, true);
        }

        // Grahas: exact longitude is the dot on the inner ring; badges step inward to avoid overlap.
        float[] lanes = {292, 232, 175};
        float[][] used = new float[13][];
        for (int g = 0; g < 13; g++) {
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
        for (int g = 0; g < 13; g++) {
            float[] dot = polar(cx, cy, 332 * u, (float) lon[g]);
            p.line(used[g][0], used[g][1], dot[0], dot[1], 1.5f * u, (COLOR[g] & 0xFFFFFF) | 0x80000000);
            p.circle(dot[0], dot[1], 6 * u, COLOR[g]);
        }
        for (int g = 0; g < 13; g++) {
            p.circle(used[g][0], used[g][1], 29 * u, COLOR[g]);
            p.text(CODE[g], used[g][0], used[g][1], 27 * u, BG, 0, 0, true);
        }

        moonDisc(p, ox + 92 * u, oy + 1415 * u, 34 * u, Sky.norm(lon[1] - lon[0]));
        p.ring(ox + 92 * u, oy + 1415 * u, 34 * u, 1.2f * u, 0x559A9DBA);

        earthDisc(p, cx, cy - 52 * u, 44 * u, u, now, lon[0], Sky.zenith(now));
        String name = Sky.NAKSHATRA[moonNak];
        p.text(name, cx, cy + 38 * u, (name.length() > 12 ? 27 : 36) * u, GOLD, 0, 0, true);
        p.text("Pada " + Sky.pada(lon[1]), cx, cy + 78 * u, 26 * u, TEXT, 0, 0, false);

        SimpleDateFormat until = new SimpleDateFormat("d MMM, HH:mm", Locale.ENGLISH);
        until.setTimeZone(zone);
        p.text("Moon in " + name + " until " + until.format(new Date(Sky.moonNextChange(now))),
               cx, oy + 1500 * u, 32 * u, GOLD, 0, 0, true);
        p.text(Sky.tithi(lon[0], lon[1]), cx, oy + 1545 * u, 28 * u, TEXT, 0, 0, false);

        float y = 1610;
        String[] head = {"Graha / Deity", "Nakshatra", "Pada", "Rashi degree"};
        float[] col = {105, 330, 660, 945};
        for (int c = 0; c < 4; c++)
            p.text(head[c], ox + col[c] * u, oy + y * u, 24 * u, DIM, c == 3 ? 1 : c == 2 ? 0 : -1, 0, false);
        for (int g = 0; g < 13; g++) {
            float ry = oy + (y + 52 + g * 44) * u;
            p.line(ox + 55 * u, ry - 22 * u, ox + 945 * u, ry - 22 * u, 1 * u, LINE);
            p.circle(ox + 72 * u, ry, 11 * u, COLOR[g]);
            boolean retro = (g < 7 || (g >= 9 && g < 12)) && Sky.retrograde(g, now);
            String planetName = (g == 12 ? "Lagna" : Sky.GRAHA[g]) + (retro ? " (R)" : "");
            // Two compact lines share the existing first-column row: planet first, devotional association second.
            // The other three columns and the original 44-unit row spacing are unchanged.
            p.text(planetName, ox + col[0] * u, ry - 10 * u, 25 * u, TEXT, -1, 0, true);
            if (!DEITY[g].isEmpty())
                p.text(DEITY[g], ox + col[0] * u, ry + 12 * u, 19 * u, 0xFFD6BC77, -1, 0, true);
            p.text(Sky.NAKSHATRA[Sky.nakshatra(lon[g])], ox + col[1] * u, ry - 7 * u, 29 * u, TEXT, -1, 0, false);
            p.text(String.valueOf(Sky.pada(lon[g])), ox + col[2] * u, ry - 7 * u, 29 * u, TEXT, 0, 0, false);
            p.text(degree(lon[g]), ox + col[3] * u, ry - 7 * u, 29 * u, TEXT, 1, 0, false);

            // Additional solar geometry appears only for physical bodies within 10 degrees
            // of the Sun's apparent direction. It occupies a compact second line in the row.
            SolarGeometry.Relation relation = sunRelations[g];
            if (relation != null) {
                String latitude;
                double absoluteLatitude = Math.abs(relation.latitudeDegrees);
                if (absoluteLatitude < SolarGeometry.ALIGNED_LATITUDE_LIMIT_DEGREES) {
                    latitude = String.format(Locale.ENGLISH, "ALIGNED %.2f°", absoluteLatitude);
                } else if (relation.latitudeDegrees > 0) {
                    latitude = String.format(Locale.ENGLISH, "N +%.2f°", relation.latitudeDegrees);
                } else {
                    latitude = String.format(Locale.ENGLISH, "S −%.2f°", absoluteLatitude);
                }
                p.text(String.format(Locale.ENGLISH, "ΔLon %.2f° · Sky %.2f°",
                                      relation.longitudeDifferenceDegrees, relation.separationDegrees),
                       ox + col[1] * u, ry + 15 * u, 17 * u, 0xFFFFD36B, -1, 0, true);
                p.text(relation.earthSide ? "EARTH-SIDE" : "FAR-SIDE",
                       ox + col[2] * u, ry + 15 * u, 17 * u, 0xFF4FD1C5, 0, 0, true);
                p.text(latitude, ox + col[3] * u, ry + 15 * u, 17 * u, 0xFFC6A8FF, 1, 0, true);
            }
        }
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

    // Simplified Northern Hemisphere landmasses {lonDeg, latDeg} for polar Earth projection.
    private static final double[][][] LAND = {
        { // Eurasia + India
            {-9,37},{-9,43},{-2,44},{-4,48},{2,51},{8,54},{6,61},{15,69},{28,71},{42,68},
            {60,70},{75,73},{104,77},{135,71},{170,66},{162,56},{142,54},{135,44},{128,36},
            {122,40},{121,31},{114,22},{108,16},{109,12},{104,2},{100,8},{98,16},{91,22},
            {89,22},{85,19},{80,13},{77.5,8.1},{75,12},{72.9,19.1},{72,21},{69,23},{62,25},
            {56,26},{50,29},{48,25},{59,22},{54,17},{44,13},{43,13},{39,21},{34,28},{32,31},
            {35,36},{27,37},{26,41},{22,37},{16,38},{13,44},{7,44},{2,41},{-5,36}
        },
        { // Northern Africa
            {-17,15},{-16,21},{-10,30},{-6,36},{3,37},{10,37},{12,33},{20,32},{32,31},
            {35,26},{43,12},{51,12},{46,4},{41,0},{10,0},{9,4},{2,6},{-8,4},{-14,10}
        },
        { // North America
            {-168,66},{-160,71},{-135,70},{-110,73},{-85,70},{-80,62},{-65,60},{-55,52},
            {-65,44},{-75,35},{-80,25},{-83,29},{-90,29},{-97,26},{-96,19},{-88,21},{-84,10},
            {-87,13},{-95,16},{-105,20},{-112,28},{-117,32},{-124,42},{-125,49},{-135,57},
            {-152,60},{-162,55},{-166,61}
        },
        { // Greenland
            {-52,60},{-43,60},{-32,68},{-20,76},{-28,82},{-52,82},{-68,77},{-55,70}
        }
    };

    /** Top-down polar Earth spinning with sidereal time; Mumbai on the surface points to its live zenith. */
    static void earthDisc(Painter p, float x, float y, float r, float u, long now, double sunLon, double mumbaiLon) {
        p.circle(x, y, r, 0xFF143B66);
        p.circle(x, y, r * 0.96f, 0xFF1D5285);

        // Latitude rings (30N, 60N) and rotating meridians aligned to Place.LON.
        p.ring(x, y, r * 0.866f, 0.8f * u, 0x387EC0E6);
        p.ring(x, y, r * 0.500f, 0.8f * u, 0x387EC0E6);
        for (int i = 0; i < 6; i++) {
            float[] a = polar(x, y, r * 0.98f, (float) (mumbaiLon - Place.LON + i * 30));
            float[] b = polar(x, y, r * 0.98f, (float) (mumbaiLon - Place.LON + i * 30 + 180));
            p.line(a[0], a[1], b[0], b[1], 0.7f * u, 0x2C7EC0E6);
        }

        // Continents rotated so Place sits on the surface at mumbaiLon.
        for (double[][] poly : LAND) {
            float[] xy = new float[poly.length * 2];
            for (int i = 0; i < poly.length; i++) {
                float rr = r * 0.96f * (float) Math.cos(Math.toRadians(poly[i][1]));
                float[] pt = polar(x, y, rr, (float) (mumbaiLon + poly[i][0] - Place.LON));
                xy[2 * i] = pt[0];
                xy[2 * i + 1] = pt[1];
            }
            p.polygon(xy, 0xFF4B9975);
        }

        // Seasonal day/night shadow facing away from the Sun.
        int n = 48;
        float[] night = new float[(n + 1) * 4];
        double sunAng = Math.toRadians(sunLon - 90), cosS = Math.cos(sunAng), sinS = Math.sin(sunAng);
        double sinDec = Math.sin(Math.toRadians(Sky.sunDeclination(now)));
        for (int i = 0; i <= n; i++) {
            double a = sunAng + Math.PI / 2 + Math.PI * i / n;
            night[2 * i] = x + r * (float) Math.cos(a);
            night[2 * i + 1] = y + r * (float) Math.sin(a);
            double b = -Math.PI / 2 + Math.PI * i / n;
            double us = -r * sinDec * Math.cos(b), vp = r * Math.sin(b);
            int j = 2 * (n + 1 + i);
            night[j] = x + (float) (us * cosS - vp * sinS);
            night[j + 1] = y + (float) (us * sinS + vp * cosS);
        }
        p.polygon(night, 0x66040714);
        p.ring(x, y, r, 1.6f * u, 0xFF72B0D4);

        // Mumbai surface marker, local horizon tangent (parallel to Lagna), and zenith pointer.
        float mr = r * 0.96f * (float) Math.cos(Math.toRadians(Place.LAT));
        float[] m = polar(x, y, mr, (float) mumbaiLon);
        double ang = Math.toRadians(mumbaiLon - 90);
        float ux = (float) Math.cos(ang), uy = (float) Math.sin(ang);
        float tx = -uy, ty = ux;
        p.line(m[0] - tx * 19 * u, m[1] - ty * 19 * u, m[0] + tx * 19 * u, m[1] + ty * 19 * u, 1.4f * u, 0xBB4FD1C5);
        p.line(m[0], m[1], x + ux * (r + 13 * u), y + uy * (r + 13 * u), 1.6f * u, 0xCCFFD36B);
        p.circle(m[0], m[1], 7.5f * u, 0x55FFD36B);
        p.circle(m[0], m[1], 3.8f * u, 0xFFFFD36B);
        p.circle(m[0], m[1], 1.5f * u, 0xFFFFF8DC);

        // Label kept clear of the Earth rim, horizon bar, and Nakshatra name below.
        float lx = x + ux * (r + 22 * u), ly = y + uy * (r + 22 * u);
        int align = ux > 0.25f ? -1 : ux < -0.25f ? 1 : 0;
        if (uy > 0.45f) {
            ly = Math.min(ly, y + r + 2 * u);
            align = ux >= 0 ? -1 : 1;
            lx = m[0] + (ux >= 0 ? 18 : -18) * u;
        }
        p.text(Place.NAME, lx, ly, 18 * u, 0xFFFFD36B, align, 0, true);
    }
}
