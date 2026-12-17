package app.liquidgboard.patches.shared

/**
 * Gboard classes that keep their real names in every build we have seen (they belong to Google's
 * input-method libraries, which are not obfuscated). Obfuscated classes are found by fingerprint.
 */
object GboardClasses {
    private const val LIB = "Lcom/google/android/libraries/inputmethod"

    const val INPUT_VIEW = "$LIB/inputview/InputView;"
    const val SOFT_KEY_VIEW = "$LIB/widgets/SoftKeyView;"
    const val SOFT_KEYBOARD_VIEW = "$LIB/widgets/SoftKeyboardView;"
    const val ACTION_DEF = "$LIB/metadata/ActionDef;"
    const val ACCESS_POINT_DRAG_POPUP = "$LIB/accesspoint/impl/AccessPointDragPopupView;"
    const val RAMBLER_WIDGET = "$LIB/companionwidget/widget/RamblerAlWidgetSoftKeyboardView;"
    const val LANGUAGE_SETTINGS_FRAGMENT =
        "Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;"

    const val INPUT_METHOD_SERVICE = "Landroid/inputmethodservice/InputMethodService;"
}
