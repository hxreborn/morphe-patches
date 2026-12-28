/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal const val TAB_ID_CLASS = "Lcom/duolingo/data/home/TabId;"

internal object TabsStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("TabsState(backStack=")),
)

internal object TabsStateBuilderFingerprint : Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf(TAB_ID_CLASS, "Z"),
        ),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf(TAB_ID_CLASS),
        ),
        methodCall(
            definingClass = { TabsStateToStringFingerprint.originalClassDef.type },
            name = "<init>",
            opcode = Opcode.INVOKE_DIRECT_RANGE,
        ),
    ),
)

internal object TabBarConverterFingerprint : Fingerprint(
    filters = listOf(
        string("VisibleTabUiConverter.convert: selectedTab="),
        fieldAccess(
            definingClass = { TabsStateToStringFingerprint.originalClassDef.type },
            type = "Ljava/util/ArrayList;",
            opcode = Opcode.IGET_OBJECT,
        ),
    ),
)
