# LiquidGboard patches for Morphe

Work in progress (private testing branch). Morphe patches that turn **your own** Gboard into LiquidGboard:
liquid-glass keys and toolbar, Honor MagicOS haptics, the Mods settings screen, and Gboard features Google
has not switched on for you. No APK is hosted here: Morphe patches the Gboard you download yourself.

## Patches

| Patch | Default | What it does |
|---|---|---|
| LiquidGboard | on | Glass on the keyboard, keys, popups and toolbar; Honor haptics; Mods settings; hidden Gboard features |
| Install beside Gboard | on | Installs under its own package (`packageName` option, default `com.liquidgboard.keyboard`) so your Gboard keeps its settings and words |
| Disable Gboard analytics | on | Points Gboard's Clearcut logging at a dead service action |
| Disable Gboard telemetry components | on | Turns off Gboard's debug, bug-report and federated-training components |
| Unlimited multilingual typing | on | Removes the three-language limit |
| LiquidGboard launcher icon | on | Adaptive glass icon (background, foreground, monochrome); drops the round icon |

Gboard versions (arm64, Google-signed builds):

| Version | Result |
|---|---|
| 18.4.1.985164140 | patches, typed on an Honor Magic 8 Pro: glass (docked and floating), haptics, typing |
| 18.6.3.1002251336 | patches, typed on an Honor Magic 8 Pro: glass, haptics, Mods screen |
| 18.8.4.1022711984 (beta line) | patches, typed on an Honor Magic 8 Pro: glass, haptics, typing, suggestions |
| 17.0.9 (older system build) | not supported: fails loudly, nothing is patched half-way |

Fingerprints use strings and shapes, not obfuscated names. Gboard 18.4 and later is the target; anything that does not
match fails loudly instead of patching wrongly.

## Build

The keyboard code (the extension) is the `helper/` folder of
[LiquidGboard](https://github.com/SenthilOMG1/LiquidGboard), included as the git submodule `liquidgboard/` and pinned
to a release, so Morphe and the installer ship the same keyboard:

```
git clone --recurse-submodules <this repo>
ANDROID_HOME=<sdk> ./gradlew buildAndroid
```

To develop against your own checkout, add `-Plgb.helperDir=<path to LiquidGboard>/helper`.

The `.mpp` is written to `patches/build/libs/`. Apply it with Morphe Desktop or add the repo as a source in
Morphe Manager. Gboard must be the merged (single) APK or an APKM bundle.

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

## Status

Press haptics, key and popup glass, keyboard service hooks, flags, signature trust, analytics, multilingual,
package rename, the Mods entry and the launcher icon are done and run on a real phone. Still open: Rambler
dictation library option, non-Honor phone check.

License: GPLv3 (see LICENSE). Not affiliated with Google, Honor or the Morphe project.
