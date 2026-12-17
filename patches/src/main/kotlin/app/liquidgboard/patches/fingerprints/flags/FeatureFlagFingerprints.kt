package app.liquidgboard.patches.fingerprints.flags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * The value getter of Gboard's feature-flag class: the `()Object` method that throws
 * "Invalid flag: " for an unknown flag type. Its class and method names change every build.
 */
internal object FeatureFlagValueGetterFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(string("Invalid flag: ")),
)

/** The Play Services download queue for dictation languages (found by its logger name). */
internal object LanguageDownloadQueueClassFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string(
            "com/google/android/libraries/inputmethod/voice/smartdictation/service/" +
                "languagedownload/LanguageDownloadQueue"
        )
    ),
)

/** The queue method `(String language, <request>, Consumer)`: starts one language download. */
internal object LanguageDownloadRequestFingerprint : Fingerprint(
    classFingerprint = LanguageDownloadQueueClassFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "L", "Ljava/util/function/Consumer;"),
)
