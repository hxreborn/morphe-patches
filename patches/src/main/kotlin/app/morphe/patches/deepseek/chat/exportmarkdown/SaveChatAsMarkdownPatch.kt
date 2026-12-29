/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.exportmarkdown

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val saveChatAsMarkdownFilePatch: Patch = patch(
    name = "Save chat as Markdown file",
    description = "Adds a Save chat row to the long-press menu of a message. " +
        "Saves the open chat as a Markdown file you choose, or copies it as Markdown. " +
        "Leaves out reasoning and attachments.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(chatSnapshotPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("saveChatAsMarkdown", saveChatAsMarkdownFilePatch)
    }
}
