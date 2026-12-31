/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.ads

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.misc.extension.sharedAdmobExtensionPatch

private const val REPORT_LOAD_FAILURE =
    "Lapp/hxreborn/extension/shared/ads/AdMobLoadFailure;->report(Ljava/lang/Object;)V"

val failAdMobLoadsPatch = patch {
    dependsOn(sharedAdmobExtensionPatch)
    execute { failAdMobLoads() }
}

internal fun failAdMobLoads() {
    (AppOpenAdLoadFingerprint.matchAll() + InterstitialAdLoadFingerprint.matchAll()).reportLoadFailures()

    AdLoaderWithAdListenerFingerprint.method.addInstruction(
        0,
        "invoke-static { p1 }, $REPORT_LOAD_FAILURE",
    )
    AdLoaderLoadFingerprint.matchAll().forEach { it.method.returnEarly() }
}

internal fun Iterable<Match>.reportLoadFailures() = forEach { match ->
    match.method.addInstructions(
        0,
        "invoke-static { p${match.method.parameters.size - 1} }, $REPORT_LOAD_FAILURE\n" +
            "return-void",
    )
}
