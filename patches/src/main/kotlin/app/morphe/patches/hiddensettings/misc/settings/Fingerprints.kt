/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchFirst
import app.morphe.patcher.checkCast
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object OpenUrlInAppFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Boolean;", "L", "L"),
    strings = listOf("com.android.browser.headers", "android.support.customtabs.extra.TITLE_VISIBILITY"),
    filters = listOf(
        opcode(Opcode.IGET_OBJECT, MatchFirst()),
        checkCast("Landroid/app/Activity;", MatchAfterImmediately()),
    ),
)
