/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.mail.printing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal const val RENDERING_HELPER = "Lcom/microsoft/office/outlook/utils/OutlookRenderingHelper;"
internal const val EMAIL_THEME = "Lcom/microsoft/office/outlook/android/emailrenderer/bridge/generated/Theme;"

internal object EmailThemeFingerprint : Fingerprint(
    definingClass = RENDERING_HELPER,
    name = "buildBaseTheme",
    isStatic = false,
    returnType = EMAIL_THEME,
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        fieldAccess(definingClass = RENDERING_HELPER, name = "mIsPrintModeActive", opcode = Opcode.IGET_BOOLEAN),
    ),
)

internal object EmailWidthFingerprint : Fingerprint(
    definingClass = RENDERING_HELPER,
    name = "getMessageBodyScreenWidthFromView",
    isStatic = false,
    returnType = "I",
    parameters = listOf("Landroid/view/View;"),
)

internal object PrintedHeaderFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/office/outlook/utils/MessagePrintingHelper;",
    name = "getMessageHeader",
    isStatic = false,
    returnType = "Ljava/lang/String;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/microsoft/office/outlook/olmcore/model/interfaces/Message;",
    ),
)
