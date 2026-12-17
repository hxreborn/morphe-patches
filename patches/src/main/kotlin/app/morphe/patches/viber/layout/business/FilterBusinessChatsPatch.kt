/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.business

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.viber.misc.fix.signature.spoofSignaturePatch
import app.morphe.patches.viber.misc.settings.patchesSettingsPatch
import app.morphe.patches.viber.shared.addFilterCallAfter
import app.morphe.patches.viber.shared.markPatchApplied
import app.morphe.patches.viber.shared.redirectPreferences
import app.morphe.patches.shared.misc.extension.viberFilterBusinessChatsExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/viber/chats/BusinessChats;"

@Suppress("unused")
val filterBusinessChatsPatch: Patch = patch(
    name = "Filter business chats",
    description = "Filters selected business chats after reading and removes inbox discovery prompts. Shows unread chats and verification-code chats.",
) {
    dependsOn(viberFilterBusinessChatsExtensionPatch)
    compatibleWith(AppCompatibilities.VIBER)
    dependsOn(spoofSignaturePatch, patchesSettingsPatch)
    execute {
        markPatchApplied("filterBusinessChats", filterBusinessChatsPatch)
        ChatSelectionFingerprint.clearMatch()
        ChatSelectionFingerprint.match().apply {
            val (selectionPrefix, _) = instructionMatches
            method.addFilterCallAfter(selectionPrefix.index, "$EXTENSION_CLASS_DESCRIPTOR->filterSelection(Ljava/lang/String;)Ljava/lang/String;")
        }
        listOf(BusinessInboxIntroPreferenceFingerprint, BusinessInboxTooltipPreferenceFingerprint)
            .map { it.match() }
            .redirectPreferences(
                "$EXTENSION_CLASS_DESCRIPTOR->preferenceKey(Ljava/lang/String;)Ljava/lang/String;",
                "$EXTENSION_CLASS_DESCRIPTOR->showPrompt(Z)Z",
            )
    }
}
