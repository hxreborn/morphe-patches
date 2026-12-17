/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.menu.reasoning

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.chat.menu.MessageTextFingerprint
import app.morphe.patches.deepseek.chat.menu.fillReasoningStubs
import app.morphe.patches.deepseek.chat.menu.messageMenuHookPatch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val copyReplyReasoningPatch: Patch = patch(
    name = "Copy reply reasoning",
    description = "Adds a Copy reasoning row to the long-press menu of a reply that has a thinking block. " +
        "Copies the reasoning text. Shows a Copied toast below Android 13.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(messageMenuHookPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("copyReplyReasoning", copyReplyReasoningPatch)
        fillReasoningStubs(MessageTextFingerprint.classDef.type)
    }
}
