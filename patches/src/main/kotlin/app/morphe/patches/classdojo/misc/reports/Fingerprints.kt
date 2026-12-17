/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.classdojo.misc.reports

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val COMPATIBLE_BUNDLE_LOG_WINDOW = 4

internal object DownloadedBundleFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/codepush/react/CodePush;",
    name = "getJSBundleFileInternal",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        string("assets://"),
        methodCall(name = "isPackageBundleLatest", returnType = "Z"),
        methodCall(
            definingClass = "Lcom/microsoft/codepush/react/CodePushUtils;",
            name = "logBundleUrl",
            location = MatchAfterWithin(COMPATIBLE_BUNDLE_LOG_WINDOW),
        ),
    ),
)
