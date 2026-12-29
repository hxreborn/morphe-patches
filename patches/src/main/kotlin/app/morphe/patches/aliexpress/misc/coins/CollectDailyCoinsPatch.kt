/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.aliexpress.misc.coins

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.aliexpress.misc.rewards.rewardRequestsPatch
import app.morphe.patches.aliexpress.misc.rewards.runOnLaunch
import app.morphe.patches.aliexpress.misc.settings.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.aliexpressCollectDailyCoinsExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BROWSE_TASKS_CLASS = "Lapp/hxreborn/extension/aliexpress/coins/BrowseTasks;"

private fun Fingerprint.apiVersion() =
    matchOrNull()?.instructionMatches?.last()?.instruction?.getReference<StringReference>()?.string

@Suppress("unused")
val collectDailyCoinsPatch: Patch = patch(
    name = "Collect daily coins",
    description = "Checks in for Daily coins and completes browse tasks on launch " +
        "and periodically while the app is in the foreground. " +
        "Browse tasks pause when you leave the app and resume when you return. " +
        "Starts after you turn it on in the Patches menu.",
) {
    dependsOn(aliexpressCollectDailyCoinsExtensionPatch)
    compatibleWith(AppCompatibilities.ALIEXPRESS)
    dependsOn(rewardRequestsPatch)

    execute {
        markPatchApplied("collectDailyCoins", collectDailyCoinsPatch)
        runOnLaunch("collectDailyCoins", "Lapp/hxreborn/extension/aliexpress/coins/DailyCoins;->checkIn()V")
        val browseTasks = mutableClassDefBy(BROWSE_TASKS_CLASS)
        mapOf(
            "taskApiVersion" to TaskRequestFingerprint.apiVersion(),
            "completeApiVersion" to CompleteRequestFingerprint.apiVersion(),
        ).forEach { (stub, version) ->
            version ?: return@forEach
            browseTasks.replaceStub(
                stub,
                1,
                """
                    const-string v0, "$version"
                    return-object v0
                """.trimIndent(),
            )
        }
    }
}
