/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.driveimport

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val ACTIVITY = "Landroid/app/Activity;"
private const val STRING = "Ljava/lang/String;"
private const val FUNCTION_2 = "Lkotlin/jvm/functions/Function2;"

internal const val PROVIDER_SWITCH_FILTER = 0
internal const val SERVER_PAGE_BRANCH_FILTER = 2
internal const val OPEN_SERVER_PAGE_FILTER = 1

internal object RequestImportSignInFingerprint : Fingerprint(
    definingClass = "Lcom/dubox/drive/business/widget/webview/CommonWebViewActivity;",
    name = "getMigrateDataToken",
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = STRING, name = "hashCode"),
        string("oneDrive"),
        opcode(Opcode.IF_NEZ, MatchAfterWithin(3)),
    ),
)

internal object StartImportSignInFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(ACTIVITY, STRING, FUNCTION_2),
    filters = listOf(
        methodCall(definingClass = STRING, name = "hashCode"),
        methodCall(parameters = listOf(ACTIVITY, STRING, STRING, FUNCTION_2), returnType = "V"),
        string("https://www.googleapis.com/auth/drive.readonly"),
    ),
)

internal object OpenSignInPageFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(ACTIVITY, "Landroid/net/Uri;", STRING),
    strings = listOf("custom_tabs_unavailable", "external_browser"),
)

internal object ImportRedirectFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf("redirect_uri_empty", "redirect_code_empty"),
)
