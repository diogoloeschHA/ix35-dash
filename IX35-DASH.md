# IX35 Dash – v0.1.0

Independent GPL-3.0 fork of [LiteDash](https://github.com/IrvingGuerra/litedash) for the Hyundai ix35 GLS 2016 and NAVPRO Android head unit. Original authors and license are preserved. Not affiliated with NAVPRO or Hyundai.

- Application ID: `br.com.diogoloesch.ix35dash`. Coexists with OEM and LiteDash.
- Landscape template: GPS speed, illustrated white ix35, compact clock, native map, Android Auto/ZLink, music/radio.
- Preferences store last selected source; playback transitions are observed when supported by the underlying music repository.
- Original offline maps, radio integration and settings remain; external app selection and hardware controls must be tested on the device.
- No root, firmware replacement or OEM launcher modifications. The illustration is static, not a 3D vehicle. The five-button dock is fixed for the IX35 design in landscape.
- Default telemetry disabled. Existing LiteDash services supply map data, catalog and translations where applicable.

## Build and release

Use GitHub Actions **IX35 Dash - Build APK**. A regular run makes a debug-signed test APK in Actions artifacts, not a durable update channel. Signed releases require the private `IX35_SIGNING_BUNDLE` repository secret and the manual `publish` input. Keep the signing key backed up privately; do not push it to this repository. New APKs with the same package and certificate can update installed builds. Android may require confirmation to install a downloaded release.

## First parked test

1. Install alongside the existing home app; do not set default yet.
2. Verify GPS permission, km/h, time, map, and offline region download.
3. Open ZLink and confirm Android Auto reconnects.
4. Open radio, return to home, then music and return. Restart and verify the card remembers the last source.
5. Check physical keys, volume and reverse camera. Only set default if critical functions behave correctly.
