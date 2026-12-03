# Nakshatra Sky — Mumbai observer build

An offline Android live wallpaper showing the Sun, Moon, visible planets, Rahu and Ketu
on a 27-Nakshatra wheel.

## What's changed in this revision

- The calculation site is fixed to Mumbai city-centre coordinates:
  - Latitude: 19.0760° N
  - Longitude: 72.8777° E
  - Elevation: approximately 14 m
- The Sun, Moon and planets are converted from geocentric position vectors to
  observer-centred (topocentric) longitudes by subtracting the observer's
  geocentric Earth-radius vector.
- The Moon's parallax correction uses an approximate geocentric lunar distance
  and ecliptic latitude, in addition to the existing truncated Meeus longitude
  series.
- Rahu and Ketu remain geocentric mean lunar nodes because they are mathematical
  points, not physical bodies at a finite distance.
- Tithi remains based on geocentric Sun–Moon elongation, which is the conventional
  Panchang calculation; it is intentionally not derived from the topocentric Moon.
- Retrograde status is evaluated from geocentric planetary motion.
- The Earth/India graphic and Mumbai marker are placed inside the centre of the Nakshatra wheel. A visible `MUMBAI • TOPOCENTRIC` label and coordinates identify the observer reference frame.
- The displayed clock uses India Standard Time (Asia/Kolkata).
- The previous separate globe above the wheel has been removed; the observer globe now sits inside the wheel centre, above the Moon Nakshatra and Pada labels.
- No GPS, network, or location permission is needed. The observer coordinates are
  fixed in `Sky.java`.

## Important accuracy note

This revision adds a Mumbai topocentric correction to the existing analytical
calculation engine. It **does not yet replace** the original Paul Schlyter planetary
elements and truncated Meeus lunar series with the full Swiss Ephemeris engine.
The Moon's latitude and distance are represented by leading periodic terms for
the parallax correction. Therefore, this is an observer-specific improvement,
not a certified high-precision Panchang or ephemeris implementation.

For muhurta-critical timings, verify against a trusted Panchang. A later full
Swiss Ephemeris integration is possible, but its AGPL/commercial dual-licensing
conditions must be reviewed before distributing a build.

## Build with GitHub Actions (no Android Studio required)

1. Extract this ZIP.
2. Create a GitHub repository and upload the **contents** of this folder,
   including the hidden `.github` directory.
3. Open **Actions** and run **Build APK**.
4. Download the `NakshatraSky-apk` artifact from the completed workflow.
5. Extract it and install `app-debug.apk` on the Android phone.
6. Open Nakshatra Sky and set it as the live wallpaper.

## Build with Android Studio

1. Open this folder as an existing Android project.
2. Allow Gradle to sync (internet is required for the initial dependency setup).
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Install the generated debug APK.

## Technical conventions

- Sidereal zodiac with the project's existing Lahiri ayanamsa approximation.
- Observer location is fixed at Mumbai city centre; it is not dynamically updated
  from the phone's GPS.
- Planetary longitude display: Mumbai topocentric approximation.
- Tithi and retrograde calculations: geocentric.
- Rahu/Ketu: geocentric mean lunar nodes.
- Wallpaper redraws every minute while visible.
