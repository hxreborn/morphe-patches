/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.statistics

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.MmkvDefaultFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekStatisticsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceStub

private const val STATISTICS_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/statistics/StatisticsRow;"

private const val ACCOUNT_NAMES_CLASS = "Lapp/hxreborn/extension/deepseek/statistics/AccountNames;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val showChatStatisticsPatch: Patch = patch(
    name = "Show chat statistics",
    description = "Adds a patches menu row that counts the chats, messages, characters in your messages, " +
        "replies and reasoning, and the oldest chat stored on this device. " +
        "Counts only chats that were opened on this device. " +
        "Names each account by its email or masked phone number when known.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekStatisticsExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("chatStatistics", showChatStatisticsPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addChatStatisticsRow", STATISTICS_ROW_CLASS)
        mutableClassDefBy(ACCOUNT_NAMES_CLASS).replaceStub(
            "store",
            1,
            """
                invoke-static { }, ${descriptor(MmkvDefaultFingerprint.originalMethod)}
                move-result-object v0
                return-object v0
            """,
        )
    }
}
