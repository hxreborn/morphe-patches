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
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal fun bottomTabToStringFingerprint(tabName: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string(tabName)),
)

internal object NavigationBarSpecToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("MemberModeNavigationBarSpec")),
)

internal object UnifiedNavigationBarSpecToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("UnifiedModeNavigationBarSpec")),
)

internal fun tabListFingerprint(feedTab: String) = Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = feedTab, type = feedTab),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("[Ljava/lang/Object;")),
    ),
)

internal fun startTabRouteFingerprint(navigationBarSpec: String, feedTab: String) = Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = navigationBarSpec, type = feedTab),
        methodCall(definingClass = "Ljava/lang/Object;", name = "getClass"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = feedTab, location = MatchAfterImmediately()),
    ),
)

internal fun legacyStartTabRouteFingerprint(navigationBarSpec: String, feedTab: String) = Fingerprint(
    filters = listOf(
        methodCall(definingClass = navigationBarSpec, returnType = feedTab),
        methodCall(definingClass = feedTab, opcode = Opcode.INVOKE_VIRTUAL),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)
