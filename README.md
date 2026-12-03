# Nakshatra Sky - Android live wallpaper

Shows Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu and Ketu on a 27-nakshatra wheel,
and the Lagna (ascendant), with pada, rashi degree, retrograde mark, tithi and the time the Moon
leaves its nakshatra. Cast for Mumbai (19.0760 N, 72.8777 E) and shown in IST, whatever the phone's
time zone is. Works offline; redraws every minute while visible, using the phone's clock.

## Build, option A: Android Studio (computer)
1. Unzip. Open the folder in Android Studio and let it sync (needs internet the first time).
2. Connect the phone with USB debugging on, then press Run.
3. On the phone choose "Set wallpaper".

## Build, option B: GitHub (no Android Studio)
1. Create a repository and upload the unzipped contents, including the hidden `.github` folder.
2. Open Actions > Build APK, wait for it to finish, download `NakshatraSky-apk`.
3. Unzip, copy app-debug.apk to the phone, install it (allow installs from that source).
4. Open "Nakshatra Sky" and set it as wallpaper.

## Calculation notes
- Sidereal zodiac, Lahiri ayanamsa; mean lunar nodes.
- Place and time zone live in `Place.java` (Mumbai, Asia/Kolkata). Change them there to cast for another city.
- Moon is topocentric: corrected for parallax as seen from Mumbai. Sun and planets stay geocentric,
  because their parallax (under 35 arcseconds) is below this app's precision. Rahu and Ketu are
  mathematical points and have none.
- **Panchang caveat:** printed panchangs (Drik, Mumbai editions) use the geocentric Moon. Topocentric
  parallax moves the Moon by up to about 1 degree, so the nakshatra, pada and tithi change times here
  can differ from a panchang by an hour or two. For panchang-matching times, set
  `Place.TOPOCENTRIC = false`; the Lagna and IST display stay Mumbai-specific either way.
- Lagna is the ecliptic point rising on Mumbai's eastern horizon (mean obliquity, mean sidereal time).
- Sun and planets: Paul Schlyter's orbital elements. Moon: truncated Meeus ch. 47 (longitude, latitude
  and distance series). Checked against Meeus's worked example and against PyEphem at Mumbai: Moon
  within about 0.005 degrees (nutation and aberration are not modelled), ascendant on the horizon.
- Expect arcminute-level accuracy, so near a nakshatra or pada boundary the change may be off by
  several minutes (longer for slow planets). Confirm muhurta-critical timings with a panchang.
