package com.nakshatra.wallpaper;

/** Offline sidereal longitudes of the nine grahas.
 *  Physical bodies are converted to Mumbai topocentric coordinates using an
 *  analytical Earth-observer vector. Planetary elements remain Schlyter-based;
 *  lunar longitude remains a truncated Meeus series. Rahu/Ketu are mean nodes.
 *  Tithi and retrograde calculations intentionally retain geocentric conventions. */
public final class Sky {
    public static final String[] GRAHA = {"Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu"};
    public static final String[] NAKSHATRA = {"Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra",
        "Punarvasu","Pushya","Ashlesha","Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati",
        "Vishakha","Anuradha","Jyeshtha","Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta",
        "Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"};
    public static final String[] RASHI = {"Mesha","Vrishabha","Mithuna","Karka","Simha","Kanya",
        "Tula","Vrischika","Dhanu","Makara","Kumbha","Meena"};
    static final double NAK = 360.0 / 27;

    // Fixed observer: Mumbai city centre. No GPS or network permission is required.
    public static final double OBSERVER_LAT_DEG = 19.0760;
    public static final double OBSERVER_LON_DEG = 72.8777; // east positive
    public static final double OBSERVER_ALT_METRES = 14.0;

    public static double norm(double a) { a %= 360; return a < 0 ? a + 360 : a; }
    static double sin(double d) { return Math.sin(Math.toRadians(d)); }
    static double cos(double d) { return Math.cos(Math.toRadians(d)); }
    static double atan2(double y, double x) { return Math.toDegrees(Math.atan2(y, x)); }

    static double julian(long ms) { return ms / 86400000.0 + 2440587.5; }
    /** Julian centuries from J2000, in Terrestrial Time (delta-T about 69 s). */
    static double centuries(long ms) { return (julian(ms) + 69.0 / 86400 - 2451545.0) / 36525; }

    public static double ayanamsa(long ms) {
        double t = centuries(ms);
        return 23.853056 + 1.396971 * t + 0.0003086 * t * t;
    }

    /** returns {true anomaly in degrees, radius} */
    static double[] kepler(double meanAnomaly, double e, double a) {
        double m = Math.toRadians(norm(meanAnomaly)), E = m + e * Math.sin(m) * (1 + e * Math.cos(m));
        for (int i = 0; i < 8; i++) E -= (E - e * Math.sin(E) - m) / (1 - e * Math.cos(E));
        double x = a * (Math.cos(E) - e), y = a * Math.sqrt(1 - e * e) * Math.sin(E);
        return new double[]{atan2(y, x), Math.hypot(x, y)};
    }

    /** tropical {longitude, distance} of the Sun */
    static double[] sun(double d) {
        double w = 282.9404 + 4.70935e-5 * d, e = 0.016709 - 1.151e-9 * d;
        double[] k = kepler(356.0470 + 0.9856002585 * d, e, 1);
        return new double[]{norm(k[0] + w), k[1]};
    }

    // N0,N1, i0,i1, w0,w1, a, e0,e1, M0,M1
    static final double[] MARS = {49.5574,2.11081e-5, 1.8497,-1.78e-8, 286.5016,2.92961e-5, 1.523688, 0.093405,2.516e-9, 18.6021,0.5240207766};
    static final double[] MERCURY = {48.3313,3.24587e-5, 7.0047,5.00e-8, 29.1241,1.01444e-5, 0.387098, 0.205635,5.59e-10, 168.6562,4.0923344368};
    static final double[] JUPITER = {100.4542,2.76854e-5, 1.3030,-1.557e-7, 273.8777,1.64505e-5, 5.20256, 0.048498,4.469e-9, 19.8950,0.0830853001};
    static final double[] VENUS = {76.6799,2.46590e-5, 3.3946,2.75e-8, 54.8910,1.38374e-5, 0.723330, 0.006773,-1.302e-9, 48.0052,1.6021302244};
    static final double[] SATURN = {113.6634,2.38980e-5, 2.4886,-1.081e-7, 339.3939,2.97661e-5, 9.55475, 0.055546,-9.499e-9, 316.9670,0.0334442282};

    /** Geocentric tropical ecliptic vector (AU) for a planet, using the
     *  existing Schlyter orbital elements and perturbation terms. */
    static double[] planetVector(double[] p, double d) {
        double N = p[0] + p[1] * d, inc = p[2] + p[3] * d, w = p[4] + p[5] * d;
        double[] k = kepler(p[9] + p[10] * d, p[7] + p[8] * d, p[6]);
        double u = k[0] + w, r = k[1];
        double x = r * (cos(N) * cos(u) - sin(N) * sin(u) * cos(inc));
        double y = r * (sin(N) * cos(u) + cos(N) * sin(u) * cos(inc));
        double z = r * sin(u) * sin(inc);
        double lon = atan2(y, x), lat = atan2(z, Math.hypot(x, y));
        double mj = norm(JUPITER[9] + JUPITER[10] * d), ms = norm(SATURN[9] + SATURN[10] * d);
        if (p == JUPITER) {
            lon += -0.332 * sin(2*mj - 5*ms - 67.6) - 0.056 * sin(2*mj - 2*ms + 21) + 0.042 * sin(3*mj - 5*ms + 21)
                   - 0.036 * sin(mj - 2*ms) + 0.022 * cos(mj - ms) + 0.023 * sin(2*mj - 3*ms + 52) - 0.016 * sin(mj - 5*ms - 69);
        } else if (p == SATURN) {
            lon += 0.812 * sin(2*mj - 5*ms - 67.6) - 0.229 * cos(2*mj - 4*ms - 2) + 0.119 * sin(mj - 2*ms - 3)
                   + 0.046 * sin(2*mj - 6*ms - 69) + 0.014 * sin(mj - 3*ms + 32);
        }
        double[] s = sun(d);
        double px = r * cos(lat) * cos(lon) + s[1] * cos(s[0]);
        double py = r * cos(lat) * sin(lon) + s[1] * sin(s[0]);
        double pz = r * sin(lat);
        return new double[]{px, py, pz};
    }

    // D, M, M', F, coefficient (1e-6 degree)
    static final int[][] MOON = {
        {0,0,1,0,6288774},{2,0,-1,0,1274027},{2,0,0,0,658314},{0,0,2,0,213618},{0,1,0,0,-185116},
        {0,0,0,2,-114332},{2,0,-2,0,58793},{2,-1,-1,0,57066},{2,0,1,0,53322},{2,-1,0,0,45758},
        {0,1,-1,0,-40923},{1,0,0,0,-34720},{0,1,1,0,-30383},{2,0,0,-2,15327},{0,0,1,2,-12528},
        {0,0,1,-2,10980},{4,0,-1,0,10675},{0,0,3,0,10034},{4,0,-2,0,8548},{2,1,-1,0,-7888},
        {2,1,0,0,-6766},{1,0,-1,0,-5163},{1,1,0,0,4987},{2,-1,1,0,4036},{2,0,2,0,3994},
        {4,0,0,0,3861},{2,0,-3,0,3665},{0,1,-2,0,-2689},{2,0,-1,2,-2602},{2,-1,-2,0,2390},
        {1,0,1,0,-2348},{2,-2,0,0,2236},{0,1,2,0,-2120},{0,2,0,0,-2069},{2,-2,-1,0,2048}};

    /** Approximate geocentric lunar ecliptic vector (AU). Longitude uses the
     *  existing truncated Meeus series; latitude and distance use the leading
     *  Meeus periodic terms. This supports topocentric parallax correction,
     *  but is not a substitute for a full high-precision ephemeris. */
    static double[] moonVector(double t) {
        double L = 218.3164477 + 481267.88123421 * t - 0.0015786 * t * t;
        double D = 297.8501921 + 445267.1114034 * t - 0.0018819 * t * t;
        double M = 357.5291092 + 35999.0502909 * t - 0.0001536 * t * t;
        double Mp = 134.9633964 + 477198.8675055 * t + 0.0087414 * t * t;
        double F = 93.2720950 + 483202.0175233 * t - 0.0036539 * t * t;
        double E = 1 - 0.002516 * t - 0.0000074 * t * t, sum = 0;
        for (int[] c : MOON) {
            double f = c[1] == 0 ? 1 : Math.abs(c[1]) == 1 ? E : E * E;
            sum += c[4] * f * sin(c[0]*D + c[1]*M + c[2]*Mp + c[3]*F);
        }
        sum += 3958 * sin(119.75 + 131.849 * t) + 1962 * sin(L - F) + 318 * sin(53.09 + 479264.290 * t);
        double lon = norm(L + sum / 1e6);

        // Leading periodic terms for ecliptic latitude (degrees).
        double lat = 5.128189 * sin(F)
                + 0.280606 * sin(Mp + F) + 0.277693 * sin(Mp - F)
                + 0.173238 * sin(2 * D - F) + 0.055413 * sin(2 * D + F - Mp)
                + 0.046272 * sin(2 * D - F - Mp) + 0.032573 * sin(2 * D + F)
                + 0.017198 * sin(2 * Mp + F) + 0.009267 * sin(2 * D + Mp - F)
                + 0.008823 * sin(2 * Mp - F) + 0.008247 * sin(2 * D - M - F)
                + 0.004323 * sin(2 * D - F - 2 * Mp);

        // Leading periodic terms for geocentric distance (kilometres).
        double km = 385000.56 - 20905.4 * cos(Mp) - 3699.1 * cos(2 * D - Mp)
                - 2955.9 * cos(2 * D) - 569.9 * cos(2 * Mp)
                + 246.2 * cos(2 * Mp - 2 * D) - 204.6 * cos(2 * D + Mp)
                - 170.6 * cos(2 * D - M) - 152.1 * cos(2 * D - Mp - M);
        double distAu = km / 149597870.7;
        double cb = cos(lat);
        return new double[]{distAu * cb * cos(lon), distAu * cb * sin(lon), distAu * sin(lat)};
    }

    static double obliquity(long ms) {
        double T = (julian(ms) - 2451545.0) / 36525.0;
        return 23.43929111 - 0.013004167 * T - 1.6389e-7 * T*T + 5.0361e-7 * T*T*T;
    }

    /** Greenwich mean sidereal time, degrees, adequate for the observer-vector rotation. */
    static double gmst(long ms) {
        double jd = julian(ms);
        double T = (jd - 2451545.0) / 36525.0;
        return norm(280.46061837 + 360.98564736629 * (jd - 2451545.0)
                + 0.000387933 * T*T - T*T*T / 38710000.0);
    }

    /** Earth's geocentric observer vector in ecliptic coordinates (AU). */
    static double[] observerVectorEcliptic(long ms) {
        final double a = 6378.137;
        final double f = 1.0 / 298.257223563;
        final double auKm = 149597870.7;
        double lat = Math.toRadians(OBSERVER_LAT_DEG);
        double lon = Math.toRadians(OBSERVER_LON_DEG);
        double h = OBSERVER_ALT_METRES / 1000.0;
        double u = Math.atan((1.0 - f) * Math.tan(lat));
        double rhoSin = (1.0 - f) * Math.sin(u) + (h / a) * Math.sin(lat);
        double rhoCos = Math.cos(u) + (h / a) * Math.cos(lat);
        double theta = Math.toRadians(gmst(ms)) + lon;
        double xEq = (a / auKm) * rhoCos * Math.cos(theta);
        double yEq = (a / auKm) * rhoCos * Math.sin(theta);
        double zEq = (a / auKm) * rhoSin;
        double eps = Math.toRadians(obliquity(ms));
        return new double[]{xEq, yEq * Math.cos(eps) + zEq * Math.sin(eps),
                -yEq * Math.sin(eps) + zEq * Math.cos(eps)};
    }

    static double longitude(double[] v) { return norm(atan2(v[1], v[0])); }

    /** Apply the fixed Mumbai observer's parallax correction to a geocentric vector. */
    static double topocentricLongitude(double[] geo, long ms) {
        double[] obs = observerVectorEcliptic(ms);
        return longitude(new double[]{geo[0] - obs[0], geo[1] - obs[1], geo[2] - obs[2]});
    }

    static double[] geocentricTropicalPositions(long ms) {
        double d = julian(ms) + 69.0 / 86400 - 2451543.5, t = centuries(ms);
        double[] s = sun(d);
        double[] m = moonVector(t);
        double[] mars = planetVector(MARS, d), mercury = planetVector(MERCURY, d);
        double[] jupiter = planetVector(JUPITER, d), venus = planetVector(VENUS, d);
        double[] saturn = planetVector(SATURN, d);
        double rahu = 125.0445479 - 1934.1362891 * t + 0.0020754 * t * t;
        return new double[]{s[0], longitude(m), longitude(mars), longitude(mercury),
                longitude(jupiter), longitude(venus), longitude(saturn), norm(rahu), norm(rahu + 180)};
    }

    /** Geocentric sidereal longitudes in the order of GRAHA (traditional reference). */
    public static double[] geocentricPositions(long ms) {
        double[] trop = geocentricTropicalPositions(ms);
        double ay = ayanamsa(ms);
        for (int i = 0; i < trop.length; i++) trop[i] = norm(trop[i] - ay);
        return trop;
    }

    /** Mumbai topocentric sidereal longitudes in the order of GRAHA.
     *  Rahu/Ketu remain geocentric mathematical nodes (they have no physical distance). */
    public static double[] positions(long ms) {
        double d = julian(ms) + 69.0 / 86400 - 2451543.5, t = centuries(ms);
        double[] s = sun(d), m = moonVector(t);
        double[][] geo = {
                {s[1]*cos(s[0]), s[1]*sin(s[0]), 0},
                m, planetVector(MARS,d), planetVector(MERCURY,d), planetVector(JUPITER,d),
                planetVector(VENUS,d), planetVector(SATURN,d)
        };
        double ay = ayanamsa(ms);
        double[] out = new double[9];
        for (int i = 0; i < 7; i++) out[i] = norm(topocentricLongitude(geo[i], ms) - ay);
        double rahu = 125.0445479 - 1934.1362891 * t + 0.0020754 * t * t;
        out[7] = norm(rahu - ay);
        out[8] = norm(rahu + 180 - ay);
        return out;
    }

    public static boolean retrograde(int g, long ms) {
        if (g >= 7) return true;
        double diff = norm(geocentricPositions(ms + 21600000L)[g] - geocentricPositions(ms - 21600000L)[g]);
        return diff > 180;
    }

    public static int nakshatra(double lon) { return (int) (norm(lon) / NAK) % 27; }
    public static int pada(double lon) { return (int) ((norm(lon) % NAK) / (NAK / 4)) % 4 + 1; }

    /** First moment after ms at which the Moon enters the next nakshatra. */
    public static long moonNextChange(long ms) {
        int now = nakshatra(positions(ms)[1]);
        long lo = ms, hi = ms;
        do { lo = hi; hi += 3600000L; } while (nakshatra(positions(hi)[1]) == now);
        while (hi - lo > 1000) {
            long mid = (lo + hi) / 2;
            if (nakshatra(positions(mid)[1]) == now) lo = mid; else hi = mid;
        }
        return hi;
    }

    /** Traditional tithi uses geocentric Sun-Moon elongation. */
    public static String tithiAt(long ms) {
        double[] geo = geocentricPositions(ms);
        return tithi(geo[0], geo[1]);
    }

    public static String tithi(double sunLon, double moonLon) {
        int n = (int) (norm(moonLon - sunLon) / 12);
        String[] names = {"Pratipada","Dwitiya","Tritiya","Chaturthi","Panchami","Shashthi","Saptami","Ashtami",
            "Navami","Dashami","Ekadashi","Dwadashi","Trayodashi","Chaturdashi"};
        if (n == 14) return "Purnima";
        if (n == 29) return "Amavasya";
        return (n < 15 ? "Shukla " : "Krishna ") + names[n % 15];
    }
}
