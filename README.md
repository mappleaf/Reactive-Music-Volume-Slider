# Reactive Music Volume Slider

Reactive Music Volume Slider adds one percentage slider to Minecraft's Sound Options screen. It controls the additional linear volume multiplier applied only to audio decoded by Reactive Music.

## Settings

The client config is `config/rmvs-client.toml`:

- `volume`: additional PCM gain from `0.0` to `3.0`; default `1.0` (100%). The in-game slider changes and saves this value. Its physical midpoint is 100%; the right endpoint is 300%.
- `normalizationEnabled`: real-time average-loudness normalization; default `true`. When enabled, Reactive Music tracks are adjusted toward the same average level as vanilla music at the current vanilla Music and Master settings.

Normalization follows this signal path:

1. Measure decoded signed 16-bit PCM power and smooth it with a 2-second time-aware EWMA. Blocks below -60 dBFS do not update the loudness estimate.
2. Aim at -20 dBFS average RMS. Normalization gain is limited to 0.25–2.0 and changes slowly to avoid abrupt level changes.
3. Apply the configured gain, up to 300%.
4. Apply a continuous soft limiter above -3 dBFS, then a hard ceiling at -1 dBFS to contain peaks even when the configured gain is above 100%.

Reactive Music's player then applies the vanilla Music × Master levels once, by mapping their linear product to decibels. The mapping retains Reactive Music's own gain, quiet-volume and music-disc duck controls, while avoiding its prior nonlinear volume curve.

Processing happens in memory as Reactive Music decodes each track. It does not rewrite or re-encode song files.

## Compatibility

Built for NeoForge and Minecraft 1.21.1 with Reactive Music 1.3.5. RMVS and Reactive Music are required only on the client; vanilla clients and dedicated servers do not need either mod.

## Build and install

Run `gradlew build` from this project directory. Copy the resulting `build/libs/rmvs-*.jar` to the instance's `mods` directory alongside Reactive Music 1.3.5.
