package com.nakshatra.wallpaper;

import java.util.TimeZone;

/** The one place this wallpaper is cast for. */
public final class Place {
    public static final String NAME = "Mumbai";
    /** Degrees north, degrees east, metres above sea level. */
    public static final double LAT = 19.0760, LON = 72.8777, ELEV = 14;
    public static final TimeZone ZONE = TimeZone.getTimeZone("Asia/Kolkata");

    /** true: the Moon as seen from Mumbai's surface (parallax shifts it by up to about 1 degree).
     *  false: the Moon as seen from Earth's centre, which is what printed panchangs use. */
    public static final boolean TOPOCENTRIC = true;

    private Place() {}
}
