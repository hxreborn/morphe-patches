/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.snooze

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.VIBER_SETTINGS_CLASS
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied

@Suppress("unused")
val snoozeChatsForeverPatch: Patch = patch(
    name = "Snooze chats forever",
    description = "Keeps snoozed groups, communities and channels muted at the bottom of the chat list " +
        "until you unsnooze them.",
) {
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)

    execute {
        markPatchApplied("snoozeChatsForever", snoozeChatsForeverPatch)
        listOf(SnoozeConversationFingerprint, SyncedCommunitySnoozeFingerprint).forEach {
            it.match().apply {
                val (_, addDuration) = instructionMatches
                method.addFilterCallAfter(addDuration.index, "$VIBER_SETTINGS_CLASS->snoozeEndTime(J)J")
            }
        }
    }
}
