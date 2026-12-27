package com.nakshatra.wallpaper;

/**
 * Geocentric ecliptic geometry for bodies close to the Sun.
 * Vectors are tropical ecliptic coordinates in astronomical units.
 * Eligibility is determined only by the wrapped horizontal ecliptic-longitude difference.
 * The true spherical sky angle is retained as an informational value, not as the cutoff.
 */
public final class SolarGeometry {
    public static final double SUN_PROXIMITY_LIMIT_DEGREES = 10.0;
    public static final double ALIGNED_LATITUDE_LIMIT_DEGREES = 0.05;
    private static final double AU_KM = 149597870.7;

    // Schlyter elements: N,N1, i,i1, w,w1, a,a1, e,e1, M,M1.
    private static final double[] URANUS = {
        74.0005,1.3978e-5, 0.7733,1.9e-8, 96.6612,3.0565e-5,
        19.18171,-1.55e-8, 0.047318,7.45e-9, 142.5905,0.011725806
    };
    private static final double[] NEPTUNE = {
        131.7806,3.0173e-5, 1.7700,-2.55e-7, 272.8461,-6.027e-6,
        30.05826,3.313e-8, 0.008606,2.15e-9, 260.2471,0.005995147
    };

    public static final class Relation {
        public final double longitudeDifferenceDegrees;
        public final double separationDegrees;
        public final double latitudeDegrees;
        public final boolean earthSide;

        private Relation(double longitudeDifferenceDegrees, double separationDegrees,
                         double latitudeDegrees, boolean earthSide) {
            this.longitudeDifferenceDegrees = longitudeDifferenceDegrees;
            this.separationDegrees = separationDegrees;
            this.latitudeDegrees = latitudeDegrees;
            this.earthSide = earthSide;
        }
    }

    private SolarGeometry() {}

    private static double[] planetVector(double[] p, double d, int kind) {
        double n = p[0] + p[1] * d;
        double inc = p[2] + p[3] * d;
        double w = p[4] + p[5] * d;
        double a, e, m;
        if (p.length >= 12) {
            a = p[6] + p[7] * d;
            e = p[8] + p[9] * d;
            m = p[10] + p[11] * d;
        } else {
            a = p[6];
            e = p[7] + p[8] * d;
            m = p[9] + p[10] * d;
        }

        double[] k = Sky.kepler(m, e, a);
        double u = k[0] + w;
        double r = k[1];
        double x = r * (Sky.cos(n) * Sky.cos(u) - Sky.sin(n) * Sky.sin(u) * Sky.cos(inc));
        double y = r * (Sky.sin(n) * Sky.cos(u) + Sky.cos(n) * Sky.sin(u) * Sky.cos(inc));
        double z = r * Sky.sin(u) * Sky.sin(inc);
        double longitude = Sky.atan2(y, x);
        double latitude = Sky.atan2(z, Math.hypot(x, y));

        double mj = Sky.norm(Sky.JUPITER[9] + Sky.JUPITER[10] * d);
        double ms = Sky.norm(Sky.SATURN[9] + Sky.SATURN[10] * d);
        if (kind == 1) {
            longitude += -0.332 * Sky.sin(2*mj - 5*ms - 67.6) - 0.056 * Sky.sin(2*mj - 2*ms + 21)
                + 0.042 * Sky.sin(3*mj - 5*ms + 21) - 0.036 * Sky.sin(mj - 2*ms)
                + 0.022 * Sky.cos(mj - ms) + 0.023 * Sky.sin(2*mj - 3*ms + 52)
                - 0.016 * Sky.sin(mj - 5*ms - 69);
        } else if (kind == 2) {
            longitude += 0.812 * Sky.sin(2*mj - 5*ms - 67.6) - 0.229 * Sky.cos(2*mj - 4*ms - 2)
                + 0.119 * Sky.sin(mj - 2*ms - 3) + 0.046 * Sky.sin(2*mj - 6*ms - 69)
                + 0.014 * Sky.sin(mj - 3*ms + 32);
        } else if (kind == 3) {
            double mu = Sky.norm(URANUS[10] + URANUS[11] * d);
            longitude += 0.040 * Sky.sin(ms - 2*mu + 6) + 0.035 * Sky.sin(ms - 3*mu + 33)
                - 0.015 * Sky.sin(mj - mu + 20);
        }

        double[] sun = Sky.sun(d);
        return new double[]{
            r * Sky.cos(latitude) * Sky.cos(longitude) + sun[1] * Sky.cos(sun[0]),
            r * Sky.cos(latitude) * Sky.sin(longitude) + sun[1] * Sky.sin(sun[0]),
            r * Sky.sin(latitude)
        };
    }

    private static double[] plutoVector(double d) {
        double s = 50.03 + 0.033459652 * d;
        double p = 238.95 + 0.003968789 * d;
        double longitude = 238.9508 + 0.00400703 * d
            - 19.799 * Sky.sin(p) + 19.848 * Sky.cos(p)
            + 0.897 * Sky.sin(2*p) - 4.956 * Sky.cos(2*p)
            + 0.610 * Sky.sin(3*p) + 1.211 * Sky.cos(3*p)
            - 0.341 * Sky.sin(4*p) - 0.190 * Sky.cos(4*p)
            + 0.128 * Sky.sin(5*p) - 0.034 * Sky.cos(5*p)
            - 0.038 * Sky.sin(6*p) + 0.031 * Sky.cos(6*p)
            + 0.020 * Sky.sin(s-p) - 0.010 * Sky.cos(s-p);
        double latitude = -3.9082
            - 5.453 * Sky.sin(p) - 14.975 * Sky.cos(p)
            + 3.527 * Sky.sin(2*p) + 1.673 * Sky.cos(2*p)
            - 1.051 * Sky.sin(3*p) + 0.328 * Sky.cos(3*p)
            + 0.179 * Sky.sin(4*p) - 0.292 * Sky.cos(4*p)
            + 0.019 * Sky.sin(5*p) + 0.100 * Sky.cos(5*p)
            - 0.031 * Sky.sin(6*p) - 0.026 * Sky.cos(6*p)
            + 0.011 * Sky.cos(s-p);
        double r = 40.72
            + 6.68 * Sky.sin(p) + 6.90 * Sky.cos(p)
            - 1.18 * Sky.sin(2*p) - 0.03 * Sky.cos(2*p)
            + 0.15 * Sky.sin(3*p) - 0.14 * Sky.cos(3*p);
        double[] sun = Sky.sun(d);
        return new double[]{
            r * Sky.cos(latitude) * Sky.cos(longitude) + sun[1] * Sky.cos(sun[0]),
            r * Sky.cos(latitude) * Sky.sin(longitude) + sun[1] * Sky.sin(sun[0]),
            r * Sky.sin(latitude)
        };
    }

    /**
     * Relations indexed by Sky.GRAHA; array length is 13 so the extra Lagna display row
     * can safely use the same index. Eligibility uses only shortest ecliptic-longitude
     * difference. Sun and Rahu/Ketu are null because the nodes are not physical bodies.
     */
    public static Relation[] nearSun(long ms) {
        double d = Sky.julian(ms) + 69.0 / 86400.0 - 2451543.5;
        double t = Sky.centuries(ms);
        double[] sun = Sky.sun(d);
        double sunX = sun[1] * Sky.cos(sun[0]);
        double sunY = sun[1] * Sky.sin(sun[0]);
        double sunDistance = sun[1];
        double sunDx = sunX / sunDistance;
        double sunDy = sunY / sunDistance;

        double[][] vectors = new double[12][];
        double[] moon = Sky.moonGeo(t);
        double moonRadius = moon[2] / AU_KM;
        vectors[1] = new double[]{
            moonRadius * Sky.cos(moon[1]) * Sky.cos(moon[0]),
            moonRadius * Sky.cos(moon[1]) * Sky.sin(moon[0]),
            moonRadius * Sky.sin(moon[1])
        };
        vectors[2] = planetVector(Sky.MARS, d, 0);
        vectors[3] = planetVector(Sky.MERCURY, d, 0);
        vectors[4] = planetVector(Sky.JUPITER, d, 1);
        vectors[5] = planetVector(Sky.VENUS, d, 0);
        vectors[6] = planetVector(Sky.SATURN, d, 2);
        vectors[9] = planetVector(URANUS, d, 3);
        vectors[10] = planetVector(NEPTUNE, d, 0);
        vectors[11] = plutoVector(d);

        double sunLongitude = Sky.atan2(sunY, sunX);
        Relation[] result = new Relation[13];
        for (int i = 1; i < vectors.length; i++) {
            double[] v = vectors[i];
            if (v == null) continue;
            double radius = Math.sqrt(v[0]*v[0] + v[1]*v[1] + v[2]*v[2]);
            if (radius == 0.0) continue;
            // Horizontal threshold: shortest wrapped difference in ecliptic longitude.
            // Latitude does not affect eligibility.
            double planetLongitude = Sky.atan2(v[1], v[0]);
            double longitudeDifference = Math.abs(Sky.norm(planetLongitude - sunLongitude + 180.0) - 180.0);
            if (longitudeDifference > SUN_PROXIMITY_LIMIT_DEGREES + 1e-9) continue;

            double dot = v[0]*sunDx + v[1]*sunDy;
            double crossX = -v[2] * sunDy;
            double crossY =  v[2] * sunDx;
            double crossZ =  v[0] * sunDy - v[1] * sunDx;
            double cross = Math.sqrt(crossX*crossX + crossY*crossY + crossZ*crossZ);
            // True spherical separation remains informational and may exceed 10 degrees
            // when a qualifying body's ecliptic latitude is large.
            double separation = Math.toDegrees(Math.atan2(cross, dot));
            double latitude = Math.toDegrees(Math.atan2(v[2], Math.hypot(v[0], v[1])));
            // Projection on the Earth-to-Sun axis distinguishes the Earthward side
            // from the far side. It does not imply exact pixel-level occultation.
            boolean earthSide = dot >= 0.0 && dot < sunDistance;
            result[i] = new Relation(longitudeDifference, separation, latitude, earthSide);
        }
        return result;
    }
}
