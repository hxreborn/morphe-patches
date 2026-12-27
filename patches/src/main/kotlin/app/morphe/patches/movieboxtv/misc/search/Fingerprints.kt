/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.movieboxtv.misc.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val SEARCH_ACTIVITY = "Lcom/transsion/tvui/activity/SearchActivity;"
private const val SEARCH_FRAGMENT = "Lcom/transsion/tvui/fragment/SearchFragment;"
private const val ADAPTER_PACKAGE = "Lcom/transsion/tvui/adapter/"
private const val SEARCH_BOX = "Landroidx/appcompat/widget/AppCompatEditText;"
private const val FLAG_ALT_FOCUSABLE_IM = 0x20000L
private const val KEYCODE_DPAD_UP = 19L
private const val KEYS_PER_ROW = 6L

internal object SearchWindowFingerprint : Fingerprint(
    definingClass = SEARCH_ACTIVITY,
    name = "initView",
    filters = listOf(
        literal(FLAG_ALT_FOCUSABLE_IM),
        methodCall(definingClass = "Landroid/view/Window;", name = "addFlags"),
    ),
)

internal object SearchBoxSetupFingerprint : Fingerprint(
    definingClass = SEARCH_FRAGMENT,
    returnType = "V",
    filters = listOf(
        methodCall(name = "setShowSoftInputOnFocus"),
        methodCall(name = "setClickable"),
        methodCall(name = "setCursorVisible"),
    ),
)

internal object SearchPanelFocusFingerprint : Fingerprint(
    definingClass = SEARCH_FRAGMENT,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(name = "setDescendantFocusability"),
        fieldAccess(type = SEARCH_BOX),
        methodCall(name = "setFocusable"),
        fieldAccess(type = SEARCH_BOX),
        methodCall(name = "setFocusableInTouchMode"),
    ),
)

internal object SearchBoxClickFingerprint : Fingerprint(
    definingClass = SEARCH_FRAGMENT,
    isStatic = true,
    returnType = "V",
    parameters = listOf(SEARCH_FRAGMENT, "Landroid/view/View;"),
    filters = listOf(
        fieldAccess(definingClass = SEARCH_FRAGMENT, type = "Z", opcode = Opcode.IPUT_BOOLEAN),
        methodCall(definingClass = SEARCH_FRAGMENT, returnType = "V", parameters = listOf("I")),
    ),
)

internal object SearchSubmitFingerprint : Fingerprint(
    definingClass = SEARCH_FRAGMENT,
    isStatic = true,
    returnType = "Z",
    parameters = listOf(SEARCH_FRAGMENT, "Landroid/widget/TextView;", "I", "Landroid/view/KeyEvent;"),
    filters = listOf(methodCall(definingClass = SEARCH_FRAGMENT, returnType = "V", parameters = listOf())),
)

internal object HideKeyboardFingerprint : Fingerprint(
    definingClass = SEARCH_FRAGMENT,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(methodCall(name = "hideSoftInputFromWindow")),
)

internal object LetterKeyFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I", "L", "Landroid/view/View;", "I", "Landroid/view/KeyEvent;"),
    filters = listOf(
        literal(KEYCODE_DPAD_UP),
        literal(KEYS_PER_ROW),
    ),
    custom = { _, classDef -> classDef.type.startsWith(ADAPTER_PACKAGE) },
)
