package app.liquidgboard.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Which Gboard builds the LiquidGboard patches are made for and have been tested on. */
object GboardCompatibility {
    const val PACKAGE_NAME = "com.google.android.inputmethod.latin"

    val GBOARD = Compatibility(
        name = "Gboard",
        packageName = PACKAGE_NAME,
        // Gboard ships as split APKs, so the user downloads an APKM bundle.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4285F4,
        targets = listOf(
            // Fingerprints find targets by strings and shapes, so newer builds are expected to work.
            AppTarget(version = null, isExperimental = true),
            // Morphe Manager compares the full version name, build suffix included: without it, it calls
            // these very versions "Unsupported".
            // Gboard beta: works, but Morphe must not recommend it over the stable build.
            AppTarget(
                version = "18.8.4.1022711984-release-arm64-v8a",
                isExperimental = true,
                description = "Gboard beta",
            ),
            AppTarget(version = "18.6.3.1002251336-release-arm64-v8a"),
            AppTarget(version = "18.4.1.985164140-release-arm64-v8a"),
        )
    )
}
