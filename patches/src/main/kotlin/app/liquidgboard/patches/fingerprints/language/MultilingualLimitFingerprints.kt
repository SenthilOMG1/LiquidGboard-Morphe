package app.liquidgboard.patches.fingerprints.language

import app.liquidgboard.patches.shared.GboardClasses
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

/**
 * In the language settings screen Gboard asks how many extra languages a language supports
 * (`x.d()I`, result 2 = three in total). The instruction right after the call is the result.
 */
internal object ExtraLanguageLimitFingerprint : Fingerprint(
    definingClass = GboardClasses.LANGUAGE_SETTINGS_FRAGMENT,
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_INTERFACE, name = "d", parameters = emptyList(), returnType = "I"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)
