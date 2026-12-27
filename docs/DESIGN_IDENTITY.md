# DESIGN_IDENTITY.md — CantorPitch (`com.northfield.cantorpitch`)

## 1. Visual Archetype & Brand Philosophy
- **Archetype:** **Velvet Stage & Brass Tuner Conservatory**
- **Mood:** Intimate concert-hall warmth paired with precision acoustic metrology. Designed for classical, choral, musical theatre, and contemporary vocalists who want a calm, authoritative pitch lab—never a neon arcade game or twitchy needle meter.
- **Navigation Paradigm:** **Horizontal Scrolling Piano-Roll & Vibrato Telemetry HUD** — a live stage deck anchored by a continuous 60 FPS piano-roll ribbon and vibrato sinusoid envelope, with a slim bottom conservatory instrument switcher (`Pitch Lab`, `Fach & Range`, `Takes & AI`, `Studio`).

## 2. Color System (`ui/theme/Color.kt`)
All foreground/background pairs exceed WCAG AA `>= 4.5:1` contrast (large display numerals > `7:1`).

### Light Mode — Warm Conservatory Program Paper
- `Background / Surface`: `#FAF7F2` (Warm Ivory Program Paper)
- `SurfaceContainer`: `#F1ECE3` / `SurfaceContainerHigh`: `#E7DFD3`
- `OnSurface`: `#1C181C` (Stage Charcoal, contrast `15.4:1`)
- `OnSurfaceVariant`: `#564D53` (Warm Slate, contrast `7.4:1`)
- `Primary`: `#A63342` (`OnPrimary`: `#FFFFFF`, contrast `6.0:1`; `PrimaryContainer`: `#FCDCE0`, `OnPrimaryContainer`: `#5C101C`)
- `Secondary`: `#2F5CC9` (`OnSecondary`: `#FFFFFF`, contrast `5.9:1`; `SecondaryContainer`: `#DCE6FF`, `OnSecondaryContainer`: `#0F2766`)
- `Tertiary (Brass Gold)`: `#825D12` (`OnTertiary`: `#FFFFFF`, contrast `5.5:1`; `TertiaryContainer`: `#F7E5BE`, `OnTertiaryContainer`: `#382400`)
- `Canvas Accent Crimson`: `#C84B5A` · `Canvas Accent Cobalt`: `#4B7BEC`

### Dark Mode — Velvet Night Stage
- `Background / Surface`: `#121016` (Velvet Night Stage)
- `SurfaceContainer`: `#1B1821` / `SurfaceContainerHigh`: `#26222F`
- `OnSurface`: `#F5F0E8` (Warm Stage Ivory, contrast `14.8:1`)
- `OnSurfaceVariant`: `#C4B9C2` (contrast `8.6:1`)
- `Primary`: `#EE7D8A` (`OnPrimary`: `#4A0D18`, contrast `7.4:1`; `PrimaryContainer`: `#8C2534`, `OnPrimaryContainer`: `#FFE5E8`)
- `Secondary`: `#86AAFF` (`OnSecondary`: `#0A1F54`, contrast `7.8:1`; `SecondaryContainer`: `#254699`, `OnSecondaryContainer`: `#E5EEFF`)
- `Tertiary (Brass Gold)`: `#E3B857` (`OnTertiary`: `#3A2800`, contrast `9.1:1`; `TertiaryContainer`: `#5A4007`, `OnTertiaryContainer`: `#FCE8B6`)

### Material You Dynamic Color
- Optional toggle in **Studio** settings (`dynamicColorEnabled`, default `false`) so the signature Velvet Stage & Brass Conservatory palette defines first impressions while supporting Android 12+ dynamic theming on request.

## 3. Typography & Tabular Metrology (`ui/theme/Type.kt`)
- **Display / Editorial Headers:** `Fraunces` (`res/font/fraunces_regular.ttf`, `fraunces_semibold.ttf`) for vocal fach titles, note names, and conservatory headings.
- **Telemetry / Numeric Readouts:** `JetBrains Mono` (`res/font/jetbrains_mono_regular.ttf`, `jetbrains_mono_semibold.ttf`, `jetbrains_mono_bold.ttf`) with `fontFeatureSettings = "tnum"` on all Hz, cent deviations, vibrato rate (Hz), extent (+/-cents), range spans, and billing figures.
- **Font Scale Resilience:** Tested up to `150%` (`1.5x`) system font scale using scrollable containers, flexible `FlowRow` chips, and `maxLines`/`TextOverflow.Ellipsis` guards without clipped buttons.

## 4. Signature Interactive `Canvas` Control
- **`PianoRollVibratoCanvas`**:
  - Upper 70%: Continuous 60 FPS horizontal scrolling piano-roll lane grid (`C1–B7` window auto-centering on sung pitch or target note), translucent brass/cobalt human-ear tolerance band (`±10` to `±25` cents), and Savitzky-Golay smoothed cent-contour ribbon switching cleanly between Velvet Crimson (`#C84B5A`) when off-center and Cobalt/Brass (`#4B7BEC`) when locked inside tolerance.
  - Lower 30%: Synchronized **Vibrato Sinusoid & Extent Envelope** plotting extracted `4.5–7.5 Hz` Hilbert oscillation and `±cents` amplitude envelope against target conservatory benchmarks.

## 5. Native Android Superpowers & Tactile Motion
1. **Low-Latency Reference Drone Synthesizer (`LowLatencyDroneSynthesizer`)**: Built on `AudioTrack` (`PERFORMANCE_MODE_LOW_LATENCY`, 48 kHz float PCM) with warm additive partials (1st + 2nd + 3rd harmonic roll-off), zero-click fade-in/out envelope, A4 calibration (`432/440/442 Hz`), and temperament selector (Equal, Just, Pythagorean).
2. **Practice Streak & Accuracy Glance Widget (`CantorStreakWidget`)**: Resizable Material 3 Glance widget displaying consecutive practice days, latest pitch accuracy %, average vibrato rate, and direct launch into the Pitch Lab.
3. **Quick-Warmup App Shortcuts (`res/xml/shortcuts.xml`)**: Direct launcher shortcuts to **Live Pitch Lab**, **Calibrate Range**, and **AI Vocal Coach**.
4. **Tactile Haptics:** Subtle `HapticFeedbackType.TextHandleMove` when locking inside tolerance band or stepping drone semitones.
