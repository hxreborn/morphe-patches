/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.patreon.layout.launcher

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object MembershipsTabToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("Memberships")),
    custom = { _, classDef -> classDef.sourceFile == "LauncherV3Contract.kt" },
)

internal fun launcherTabsFingerprint(membershipsTab: String) = Fingerprint(
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = membershipsTab),
        opcode(Opcode.NEW_ARRAY),
        opcode(Opcode.SGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("[Ljava/lang/Object;")),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(definingClass = "Ljava/util/List;", name = "contains"),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
    custom = { _, classDef -> classDef.sourceFile == "LauncherV3ViewModel.kt" },
)

internal object HomeTabToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("Home")),
    custom = { _, classDef -> classDef.sourceFile == "LauncherV3Contract.kt" },
)

internal fun launcherStateFingerprint(membershipsTab: String, homeTab: String) = Fingerprint(
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = membershipsTab, type = membershipsTab),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = homeTab, type = homeTab),
        methodCall(name = "contains", parameters = listOf("Ljava/lang/Object;")),
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = homeTab),
    ),
    custom = { _, classDef -> classDef.sourceFile == "LauncherV3ViewModel.kt" },
)
