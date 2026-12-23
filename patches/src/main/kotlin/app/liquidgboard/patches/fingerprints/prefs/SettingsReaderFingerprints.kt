package app.liquidgboard.patches.fingerprints.prefs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** The type check inside Gboard's settings reader: `(String key, Class, Object, Object)Object`. */
internal object SettingsTypeCheckFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Class;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    filters = listOf(string("Preference %s is not %s")),
)

/** The one method every on/off setting is read through: `(String key, boolean, boolean)boolean`. */
internal object BooleanSettingReaderFingerprint : Fingerprint(
    classFingerprint = SettingsTypeCheckFingerprint,
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z", "Z"),
)
