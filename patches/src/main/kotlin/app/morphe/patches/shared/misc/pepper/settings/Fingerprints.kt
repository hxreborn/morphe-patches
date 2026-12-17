/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

private const val PREFERENCE = "Landroidx/preference/Preference;"
internal const val CONTEXT = "Landroid/content/Context;"

internal object PreferenceKeyFingerprint : Fingerprint(
    definingClass = PREFERENCE,
    parameters = emptyList(),
    returnType = "Z",
    filters = listOf(
        fieldAccess(definingClass = PREFERENCE, type = "Ljava/lang/String;", opcode = Opcode.IGET_OBJECT),
        methodCall(definingClass = "Landroid/text/TextUtils;", name = "isEmpty", location = MatchAfterImmediately()),
    ),
)

internal object PreferenceClickFingerprint : Fingerprint(
    definingClass = PREFERENCE,
    parameters = listOf("Landroid/view/View;"),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = PREFERENCE, parameters = emptyList(), returnType = "V", opcode = Opcode.INVOKE_VIRTUAL),
        methodCall(definingClass = CONTEXT, name = "startActivity", parameters = listOf("Landroid/content/Intent;")),
    ),
)
