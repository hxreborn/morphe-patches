/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object MineTabFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("me_tab_button_show"),
)

internal fun teraAiTabFingerprint(tabBar: String) = Fingerprint(
    definingClass = tabBar,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = emptyList(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        string("null cannot be cast to non-null type android.view.ViewGroup.MarginLayoutParams"),
    ),
)

internal fun discoverTabFingerprint(tabBar: String) = Fingerprint(
    definingClass = tabBar,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList(), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
        string("maintab/resourceGroup.json"),
    ),
)

internal fun homeTabFingerprint(tabBar: String) = Fingerprint(
    definingClass = tabBar,
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("maintab/home.json"),
)

internal fun tabChainFingerprint(tabBar: String) = Fingerprint(
    definingClass = tabBar,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = "Lkotlin/collections/CollectionsKt;", name = "listOf"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = tabBar, type = "Landroid/view/View;"),
        methodCall(definingClass = "Landroid/view/View;", name = "findViewById"),
    ),
)

internal fun selectTabFingerprint(tabBar: String) = Fingerprint(
    definingClass = tabBar,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("TAB_TERA_AI", "TAB_RESOURCE_ROUTER", "TAB_HOME_CARD"),
)
