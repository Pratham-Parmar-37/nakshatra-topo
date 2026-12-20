package com.nakshatra.wallpaper;

/** Offline sidereal (Lahiri) longitudes of the nine classical grahas plus Uranus, Neptune and Pluto,
 *  cast for Place (Mumbai), with the Lagna calculated separately. Moon: truncated Meeus ch.47.
 *  Planets: Paul Schlyter's orbital elements/Pluto series; Rahu/Ketu: mean lunar nodes. */
public final class Sky {
    // Preserve the original nine-graha order; append the three outer planets for display.
    public static final String[] GRAHA = {"Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu","Uranus","Neptune","Pluto"};
    public static final String[] NAKSHATRA = {"Ashwini","Bharani","Krittika","Rohini","Mrigashira","Ardra",
        "Punarvasu","Pushya","Ashlesha","Magha","Purva Phalguni","Uttara Phalguni","Hasta","Chitra","Swati",
        "Vishakha","Anuradha","Jyeshtha","Mula","Purva Ashadha","Uttara Ashadha","Shravana","Dhanishta",
        "Shatabhisha","Purva Bhadrapada","Uttara Bhadrapada","Revati"};
    public static final String[] RASHI = {"Mesha","Vrishabha","Mithuna","Karka","Simha","Kanya",
        "Tula","Vrischika","Dhanu","Makara","Kumbha","Meena"};
    static final double NAK = 360.0 / 27;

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
    // N,N1, i,i1, w,w1, a,a1, e,e1, M,M1 (angles in degrees; d = days from 2000 Jan 0 UT).
    static final double[] URANUS = {74.0005,1.3978e-5, 0.7733,1.9e-8, 96.6612,3.0565e-5, 19.18171,-1.55e-8, 0.047318,7.45e-9, 142.5905,0.011725806};
    static final double[] NEPTUNE = {131.7806,3.0173e-5, 1.7700,-2.55e-7, 272.8461,-6.027e-6, 30.05826,3.313e-8, 0.008606,2.15e-9, 260.2471,0.005995147};

    static double planet(double[] p, double d) {
        double N = p[0] + p[1] * d, inc = p[2] + p[3] * d, w = p[4] + p[5] * d;
        // Classical Schlyter elements have 11 values. Uranus and Neptune also
        // include secular rates for semi-major axis, eccentricity and mean anomaly (12 values).
        double a, e, meanAnomaly;
        if (p.length >= 12) {
            a = p[6] + p[7] * d;
            e = p[8] + p[9] * d;
            meanAnomaly = p[10] + p[11] * d;
        } else {
            a = p[6];
            e = p[7] + p[8] * d;
            meanAnomaly = p[9] + p[10] * d;
        }
        double[] k = kepler(meanAnomaly, e, a);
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
        } else if (p == URANUS) {
            double mu = norm(URANUS[10] + URANUS[11] * d);
            lon += 0.040 * sin(ms - 2*mu + 6) + 0.035 * sin(ms - 3*mu + 33) - 0.015 * sin(mj - mu + 20);
        }
        double[] s = sun(d);
        double gx = r * cos(lat) * cos(lon) + s[1] * cos(s[0]);
        double gy = r * cos(lat) * sin(lon) + s[1] * sin(s[0]);
        return norm(atan2(gy, gx));
    }

    /**
     * Geocentric tropical longitude of Pluto. Uses Paul Schlyter's Fourier fit to
     * numerically integrated JPL positions; intended for dates approximately 1800–2100.
     */
    static double pluto(double d) {
        double S = 50.03 + 0.033459652 * d;
        double P = 238.95 + 0.003968789 * d;
        double lon = 238.9508 + 0.00400703 * d
            - 19.799 * sin(P) + 19.848 * cos(P)
            + 0.897 * sin(2*P) - 4.956 * cos(2*P)
            + 0.610 * sin(3*P) + 1.211 * cos(3*P)
            - 0.341 * sin(4*P) - 0.190 * cos(4*P)
            + 0.128 * sin(5*P) - 0.034 * cos(5*P)
            - 0.038 * sin(6*P) + 0.031 * cos(6*P)
            + 0.020 * sin(S-P) - 0.010 * cos(S-P);
        double lat = -3.9082
            - 5.453 * sin(P) - 14.975 * cos(P)
            + 3.527 * sin(2*P) + 1.673 * cos(2*P)
            - 1.051 * sin(3*P) + 0.328 * cos(3*P)
            + 0.179 * sin(4*P) - 0.292 * cos(4*P)
            + 0.019 * sin(5*P) + 0.100 * cos(5*P)
            - 0.031 * sin(6*P) - 0.026 * cos(6*P)
            + 0.011 * cos(S-P);
        double r = 40.72
            + 6.68 * sin(P) + 6.90 * cos(P)
            - 1.18 * sin(2*P) - 0.03 * cos(2*P)
            + 0.15 * sin(3*P) - 0.14 * cos(3*P);
        double[] sunPos = sun(d);
        double gx = r * cos(lat) * cos(lon) + sunPos[1] * cos(sunPos[0]);
        double gy = r * cos(lat) * sin(lon) + sunPos[1] * sin(sunPos[0]);
        return norm(atan2(gy, gx));
    }

    // D, M, M', F, longitude coefficient (1e-6 degree), distance coefficient (metres)
    static final int[][] MOON = {
        {0,0,1,0,6288774,-20905355},{2,0,-1,0,1274027,-3699111},{2,0,0,0,658314,-2955968},
        {0,0,2,0,213618,-569925},{0,1,0,0,-185116,48888},{0,0,0,2,-114332,-3149},
        {2,0,-2,0,58793,246158},{2,-1,-1,0,57066,-152138},{2,0,1,0,53322,-170733},
        {2,-1,0,0,45758,-204586},{0,1,-1,0,-40923,-129620},{1,0,0,0,-34720,108743},
        {0,1,1,0,-30383,104755},{2,0,0,-2,15327,10321},{0,0,1,2,-12528,0},
        {0,0,1,-2,10980,79661},{4,0,-1,0,10675,-34782},{0,0,3,0,10034,-23210},
        {4,0,-2,0,8548,-21636},{2,1,-1,0,-7888,24208},{2,1,0,0,-6766,30824},
        {1,0,-1,0,-5163,-8379},{1,1,0,0,4987,-16675},{2,-1,1,0,4036,-12831},
        {2,0,2,0,3994,-10445},{4,0,0,0,3861,-11650},{2,0,-3,0,3665,14403},
        {0,1,-2,0,-2689,-7003},{2,0,-1,2,-2602,0},{2,-1,-2,0,2390,10056},
        {1,0,1,0,-2348,6322},{2,-2,0,0,2236,-9884},{0,1,2,0,-2120,5751},
        {0,2,0,0,-2069,0},{2,-2,-1,0,2048,-4950}};

    // D, M, M', F, latitude coefficient (1e-6 degree)
    static final int[][] MOON_LAT = {
        {0,0,0,1,5128122},{0,0,1,1,280602},{0,0,1,-1,277693},{2,0,0,-1,173237},{2,0,-1,1,55413},
        {2,0,-1,-1,46271},{2,0,0,1,32573},{0,0,2,1,17198},{2,0,1,-1,9266},{0,0,2,-1,8822},
        {2,-1,0,-1,8216},{2,0,-2,-1,4324},{2,0,1,1,4200},{2,1,0,-1,-3359},{2,-1,-1,1,2463},
        {2,-1,0,1,2211},{2,-1,-1,-1,2065},{0,1,-1,-1,-1870},{4,0,-1,-1,1828},{0,1,0,1,-1794},
        {0,0,0,3,-1749},{0,1,-1,1,-1565},{1,0,0,1,-1491},{0,1,1,1,-1475},{0,1,1,-1,-1410},
        {0,1,0,-1,-1344},{1,0,0,-1,-1335},{0,0,3,1,1107},{4,0,0,-1,1021},{4,0,-1,1,833}};

    /** Geocentric tropical {longitude, latitude, distance in km} of the Moon (truncated Meeus ch. 47). */
    static double[] moonGeo(double t) {
        double L = 218.3164477 + 481267.88123421 * t - 0.0015786 * t * t;
        double D = 297.8501921 + 445267.1114034 * t - 0.0018819 * t * t;
        double M = 357.5291092 + 35999.0502909 * t - 0.0001536 * t * t;
        double Mp = 134.9633964 + 477198.8675055 * t + 0.0087414 * t * t;
        double F = 93.2720950 + 483202.0175233 * t - 0.0036539 * t * t;
        double E = 1 - 0.002516 * t - 0.0000074 * t * t, sl = 0, sr = 0, sb = 0;
        for (int[] c : MOON) {
            double f = c[1] == 0 ? 1 : Math.abs(c[1]) == 1 ? E : E * E;
            double arg = c[0] * D + c[1] * M + c[2] * Mp + c[3] * F;
            sl += c[4] * f * sin(arg);
            sr += c[5] * f * cos(arg);
        }
        for (int[] c : MOON_LAT) {
            double f = c[1] == 0 ? 1 : Math.abs(c[1]) == 1 ? E : E * E;
            sb += c[4] * f * sin(c[0] * D + c[1] * M + c[2] * Mp + c[3] * F);
        }
        double a1 = 119.75 + 131.849 * t, a2 = 53.09 + 479264.290 * t, a3 = 313.45 + 481266.484 * t;
        sl += 3958 * sin(a1) + 1962 * sin(L - F) + 318 * sin(a2);
        sb += -2235 * sin(L) + 382 * sin(a3) + 175 * sin(a1 - F) + 175 * sin(a1 + F)
              + 127 * sin(L - Mp) - 115 * sin(L + Mp);
        return new double[]{norm(L + sl / 1e6), sb / 1e6, 385000.56 + sr / 1000};
    }

    static double tan(double d) { return Math.tan(Math.toRadians(d)); }
    static double atan(double x) { return Math.toDegrees(Math.atan(x)); }

    static double obliquity(double t) { return 23.4392911 - 0.0130042 * t; }

    /** Greenwich mean sidereal time in degrees; jd is in UT. */
    static double gmst(double jd) {
        double t = (jd - 2451545.0) / 36525;
        return norm(280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * t * t - t * t * t / 38710000);
    }

    /** Tropical ecliptic longitude of the Moon as seen from Place (Meeus ch. 40 parallax). */
    static double moonTopocentric(double lon, double lat, double km, double jd, double t) {
        double eps = obliquity(t);
        double ra = atan2(sin(lon) * cos(eps) - tan(lat) * sin(eps), cos(lon));
        double dec = Math.toDegrees(Math.asin(sin(lat) * cos(eps) + cos(lat) * sin(eps) * sin(lon)));
        double sinPi = 6378.14 / km;
        double u = atan(0.99664719 * tan(Place.LAT));
        double rs = 0.99664719 * sin(u) + Place.ELEV / 6378140.0 * sin(Place.LAT);
        double rc = cos(u) + Place.ELEV / 6378140.0 * cos(Place.LAT);
        double h = gmst(jd) + Place.LON - ra;                      // local hour angle, east longitude
        double dra = atan2(-rc * sinPi * sin(h), cos(dec) - rc * sinPi * cos(h));
        double ra2 = ra + dra;
        double dec2 = atan2((sin(dec) - rs * sinPi) * cos(dra), cos(dec) - rc * sinPi * cos(h));
        return norm(atan2(sin(ra2) * cos(eps) + tan(dec2) * sin(eps), cos(ra2)));
    }

    /** Sidereal longitudes in the order of GRAHA. */
    public static double[] positions(long ms) {
        double d = julian(ms) + 69.0 / 86400 - 2451543.5, t = centuries(ms), ay = ayanamsa(ms);
        double rahu = 125.0445479 - 1934.1362891 * t + 0.0020754 * t * t;
        double[] moon = moonGeo(t);
        double moonLon = Place.TOPOCENTRIC ? moonTopocentric(moon[0], moon[1], moon[2], julian(ms), t) : moon[0];
        double[] trop = {sun(d)[0], moonLon, planet(MARS, d), planet(MERCURY, d), planet(JUPITER, d),
                         planet(VENUS, d), planet(SATURN, d), rahu, rahu + 180,
                         planet(URANUS, d), planet(NEPTUNE, d), pluto(d)};
        for (int i = 0; i < trop.length; i++) trop[i] = norm(trop[i] - ay);
        return trop;
    }

    /** Sidereal longitude of the ascendant (the ecliptic point rising on Place's eastern horizon). */
    public static double lagna(long ms) {
        double theta = gmst(julian(ms)) + Place.LON, eps = obliquity(centuries(ms));
        double asc = atan2(cos(theta), -(sin(theta) * cos(eps) + tan(Place.LAT) * sin(eps)));
        return norm(asc - ayanamsa(ms));
    }

    /** Sidereal ecliptic longitude directly overhead Place (zenith projected onto the ecliptic). */
    public static double zenith(long ms) {
        double theta = gmst(julian(ms)) + Place.LON, eps = obliquity(centuries(ms));
        double x = cos(Place.LAT) * cos(theta);
        double y = cos(Place.LAT) * sin(theta) * cos(eps) + sin(Place.LAT) * sin(eps);
        return norm(atan2(y, x) - ayanamsa(ms));
    }

    /** Solar declination in degrees, used to draw Earth's seasonal day/night terminator. */
    public static double sunDeclination(long ms) {
        double d = julian(ms) + 69.0 / 86400 - 2451543.5, eps = obliquity(centuries(ms));
        return Math.toDegrees(Math.asin(sin(eps) * sin(sun(d)[0])));
    }

    public static boolean retrograde(int g, long ms) {
        // Mean nodes are conventionally shown as retrograde; all physical planets are tested by motion.
        if (g == 7 || g == 8) return true;
        if (g < 0 || g >= 12) return false;
        double diff = norm(positions(ms + 21600000L)[g] - positions(ms - 21600000L)[g]);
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

    public static String tithi(double sunLon, double moonLon) {
        int n = (int) (norm(moonLon - sunLon) / 12);
        String[] names = {"Pratipada","Dwitiya","Tritiya","Chaturthi","Panchami","Shashthi","Saptami","Ashtami",
            "Navami","Dashami","Ekadashi","Dwadashi","Trayodashi","Chaturdashi"};
        if (n == 14) return "Purnima";
        if (n == 29) return "Amavasya";
        return (n < 15 ? "Shukla " : "Krishna ") + names[n % 15];
    }
}
