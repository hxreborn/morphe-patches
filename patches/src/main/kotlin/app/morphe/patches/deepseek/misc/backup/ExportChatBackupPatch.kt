/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.backup

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekBackupExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub

private const val CHAT_BACKUP_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/backup/ChatBackupRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

@Suppress("unused")
val exportChatBackupPatch: Patch = patch(
    name = "Export chat database backup",
    description = "Adds an Export chat database backup row to the Storage section of the patches menu. " +
        "Saves the local chat databases to a zip file you choose. " +
        "Chats you have not opened on this device are not included.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekBackupExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("exportChatBackup", exportChatBackupPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addChatBackupRow", CHAT_BACKUP_ROW_CLASS)
    }
}
