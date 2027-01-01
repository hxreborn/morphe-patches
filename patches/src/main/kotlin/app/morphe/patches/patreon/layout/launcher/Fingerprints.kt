/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.launcher

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object LauncherStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("State(selectedTab="),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = "this"),
        string(", orderedAppbarActions="),
    ),
)

internal fun launcherTabToStringFingerprint(tabInterface: String, tabName: String) = Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    interfaces = listOf(tabInterface),
    filters = listOf(string(tabName)),
)

internal fun launcherStateFingerprint(membershipsTab: String, homeTab: String) = Fingerprint(
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = membershipsTab, type = membershipsTab),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = homeTab, type = homeTab),
        methodCall(name = "contains", parameters = listOf("Ljava/lang/Object;")),
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = homeTab),
    ),
)
