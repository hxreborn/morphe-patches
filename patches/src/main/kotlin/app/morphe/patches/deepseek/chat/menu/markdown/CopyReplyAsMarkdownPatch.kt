/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.menu.markdown

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.chat.menu.messageMenuHookPatch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val copyReplyAsMarkdownPatch: Patch = patch(
    name = "Copy reply as Markdown",
    description = "Adds a Copy as Markdown row to the long-press menu of a reply. " +
        "Copies the reply with its Markdown formatting and removes citation markers. " +
        "Shows a Copied toast below Android 13.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(messageMenuHookPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("copyReplyAsMarkdown", copyReplyAsMarkdownPatch)
    }
}
