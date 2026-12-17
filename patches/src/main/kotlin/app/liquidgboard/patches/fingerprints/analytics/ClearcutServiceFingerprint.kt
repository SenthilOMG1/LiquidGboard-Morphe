package app.liquidgboard.patches.fingerprints.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** The service action of Play Services' analytics (Clearcut): where Gboard's usage logging leaves. */
internal const val CLEARCUT_SERVICE_ACTION = "com.google.android.gms.clearcut.service.START"

/** The Clearcut client method that returns the service action it binds to. */
internal object ClearcutServiceActionFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(string(CLEARCUT_SERVICE_ACTION)),
)
