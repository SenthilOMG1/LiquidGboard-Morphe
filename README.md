# LiquidGboard patches for Morphe

Morphe patches that turn **your own** Gboard into [LiquidGboard](https://github.com/SenthilOMG1/LiquidGboard):
liquid-glass keys and toolbar, Honor MagicOS haptics, the Mods settings screen, and Gboard features Google
has not switched on for you. No APK is hosted here: Morphe patches the Gboard you already have.

<p align="center"><img src="https://raw.githubusercontent.com/SenthilOMG1/LiquidGboard/main/media/demo.gif" width="320" alt="LiquidGboard: liquid glass keys, emoji panel and accent picker"></p>

## Install

<a href="https://morphe.software/add-source?github=SenthilOMG1/LiquidGboard-Morphe">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

1. Tap the button above, or in Morphe Manager open **Sources**, tap **+** and add `https://github.com/SenthilOMG1/LiquidGboard-Morphe`.
2. Open **Apps > Gboard** and pick a version listed under *LiquidGboard patches*. If your phone already has that
   version, **Use installed app** saves you a download.
3. Tap **Patch**, then **Install**. Turn LiquidGboard on in Android's keyboard settings and switch to it.

It installs beside Gboard as a separate keyboard with its own settings and learned words.

Prefer one app that does everything? The
[LiquidGboard Installer](https://github.com/SenthilOMG1/LiquidGboard/releases/latest) makes the same keyboard without
Morphe. The two install as separate keyboards.

**Not in the Morphe version:** Rambler voice typing. It needs a voice module from Google that these patches cannot
include; the installer can add it from a file you download yourself.

**Phones other than Honor** get LiquidGboard's own drawn glass instead of Honor's system glass. The Morphe version has
only been tested on an Honor Magic 8 Pro so far, so reports from other phones are welcome.

**Optional real refraction** (off by default) lets that drawn glass bend the app behind the keys. It needs
[Shizuku](https://github.com/RikkaApps/Shizuku), so the patched keyboard declares Shizuku's permission. While the keyboard
is open it looks at the app under it; the pictures stay in memory and are never saved or sent.

## Patches

| Patch | Default | What it does |
|---|---|---|
| LiquidGboard | on | Glass on the keyboard, keys, popups and toolbar; Honor haptics; Mods settings with Pure mode (letters, space and return only); hidden Gboard features |
| Install beside Gboard | on | Installs under its own package (`packageName` option, default `com.liquidgboard.keyboard`) so your Gboard keeps its settings and words |
| Disable Gboard analytics | on | Points Gboard's Clearcut logging at a dead service action |
| Disable Gboard telemetry components | on | Turns off Gboard's debug, bug-report and federated-training components |
| Unlimited multilingual typing | on | Removes the three-language limit |
| LiquidGboard launcher icon | on | Adaptive glass icon (background, foreground, monochrome); drops the round icon |

Gboard versions (arm64, Google-signed builds):

| Version | Result |
|---|---|
| 18.4.1.985164140 | patches, typed on an Honor Magic 8 Pro: glass (docked and floating), haptics, typing |
| 18.6.3.1002251336 (recommended) | patches, typed on an Honor Magic 8 Pro: glass, haptics, Mods screen, Pure mode |
| 18.8.4.1022711984 (Gboard beta, shown as experimental) | patches, typed on an Honor Magic 8 Pro: glass, haptics, typing, suggestions |
| 17.0.9 (older system build) | not supported: fails loudly, nothing is patched half-way |

Fingerprints use strings and shapes, not obfuscated names. Gboard 18.4 and later is the target; anything that does not
match fails loudly instead of patching wrongly.

## Build

The keyboard code (the extension) is the `helper/` folder of
[LiquidGboard](https://github.com/SenthilOMG1/LiquidGboard), included as the git submodule `liquidgboard/` and pinned
to a release, so Morphe and the installer ship the same keyboard:

```
git clone --recurse-submodules https://github.com/SenthilOMG1/LiquidGboard-Morphe
ANDROID_HOME=<sdk> ./gradlew buildAndroid
```

To develop against your own checkout, add `-Plgb.helperDir=<path to LiquidGboard>/helper`.

The `.mpp` is written to `patches/build/libs/`. Apply it with Morphe Desktop or open it in Morphe Manager. Gboard can be a single APK or a split bundle.

## Reading the log

"Disable Gboard analytics" stops the patching if it cannot block analytics in your Gboard version: turn it off to
patch without it.

Optional steps (multilingual limit, dark theme on service start, download guard, Rambler glow) skip instead of
failing when Gboard changed that code. Skips are printed in the Morphe log as `WARNING: Skipped "<step>": ...`
(the Rambler glow and download guard only log at info level, since some builds legitimately lack them).

## Layout

```
patches/src/main/kotlin/app/liquidgboard/patches/
  fingerprints/   one file per feature: how each Gboard method is found
  hooks/          what is inserted into Gboard's key, view, popup and keyboard-service code
  unlocks/        feature flags, signature trust, language limit, download guard
  privacy/        analytics off
  resources/      package rename, Mods activity, settings entry, telemetry components, launcher icon
  shared/         Gboard class and resource names, extension class names
extensions/extension/   builds the helper code and the Honor stubs (stubs are compile-only)
```

License: GPLv3 (see LICENSE). Not affiliated with Google, Honor or the Morphe project.
