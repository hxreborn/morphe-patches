/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal fun bottomTabToStringFingerprint(tabName: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(tabName)),
)

internal fun tabListFingerprint(feedTab: String) = Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = feedTab, type = feedTab),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("[Ljava/lang/Object;")),
    ),
)

internal fun startTabRouteFingerprint(feedTab: String) = Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = feedTab),
        methodCall(definingClass = "Ljava/lang/Object;", name = "getClass", location = MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = feedTab, location = MatchAfterImmediately()),
    ),
)
