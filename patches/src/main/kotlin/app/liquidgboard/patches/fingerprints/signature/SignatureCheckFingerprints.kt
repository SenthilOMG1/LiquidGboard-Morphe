package app.liquidgboard.patches.fingerprints.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** Gboard's signature utility class, found by its logger name. */
internal object SignatureUtilsClassFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("com/google/android/libraries/inputmethod/utils/SignatureUtils")),
)

/** The static `(Context, String packageName)` check that a package is signed by Google. */
internal object SignatureCheckFingerprint : Fingerprint(
    classFingerprint = SignatureUtilsClassFingerprint,
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)
