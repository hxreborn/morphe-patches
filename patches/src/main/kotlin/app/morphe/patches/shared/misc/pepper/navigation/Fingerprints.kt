/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patches.shared.misc.pepper.icons.MAIN_ACTIVITY_TYPE
import com.android.tools.smali.dexlib2.Opcode

internal const val BOTTOM_ITEM = "Lcom/pepper/presentation/home/BottomItem;"
private const val HOME_BOTTOM_ITEM = "Lcom/pepper/presentation/home/BottomItem\$Home;"
internal const val ALERTS_BOTTOM_ITEM = "Lcom/pepper/presentation/home/BottomItem\$KeywordAlert;"
private const val ALERTS_TAB_POSITION = "Lcom/pepper/presentation/home/KeywordAlertPagerAdapter\$TabPosition;"

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_TYPE,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object InitialBottomItemFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_TYPE,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(definingClass = HOME_BOTTOM_ITEM, name = "<init>"),
        fieldAccess(definingClass = MAIN_ACTIVITY_TYPE, type = BOTTOM_ITEM, opcode = Opcode.IPUT_OBJECT),
    ),
)

internal object AlertsBottomItemDefaultsConstructorFingerprint : Fingerprint(
    definingClass = ALERTS_BOTTOM_ITEM,
    name = "<init>",
    parameters = listOf(ALERTS_TAB_POSITION, "Ljava/lang/String;", "I"),
)
