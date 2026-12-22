package app.liquidgboard.patches.shared

import app.liquidgboard.patches.shared.ExtensionClasses.GLASS
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags

/** True when the class already declares `onAttachedToWindow()`, so we must not add a second one. */
internal fun MutableClass.declaresOnAttachedToWindow(): Boolean =
    methods.any { it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() }

/**
 * Adds `onAttachedToWindow()` to a view class: it calls the superclass, then the given `Glass`
 * entry point with the view. Gboard's view classes do not declare it themselves.
 *
 * @return false when the class already declares the method and was left untouched.
 */
internal fun MutableClass.addGlassAttachHook(glassEntry: String): Boolean {
    if (declaresOnAttachedToWindow()) return false

    addMethod(
        name = "onAttachedToWindow",
        accessFlags = listOf(AccessFlags.PROTECTED),
        returnType = "V",
        parameters = emptyList(),
        smali = """
            invoke-super { p0 }, $superclass->onAttachedToWindow()V
            invoke-static/range { p0 .. p0 }, $GLASS->$glassEntry(Landroid/view/View;)V
            return-void
        """,
    )
    return true
}
