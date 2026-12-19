/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.behavior

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.deepseek.shared.redirectKeyValueRead
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekBehaviorExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub

private const val CHAT_BEHAVIOR_CLASS = "Lapp/hxreborn/extension/deepseek/behavior/ChatBehavior;"

private const val BEHAVIOR_ROWS_CLASS = "Lapp/hxreborn/extension/deepseek/behavior/BehaviorRows;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private class BehaviorSite(val fingerprint: Fingerprint, val containsName: String, val readName: String)

private val behaviorSites = listOf(
    BehaviorSite(SelectTextFingerprint, "containsSelectText", "readSelectText"),
    BehaviorSite(SelectionStyleIngestFingerprint, "containsSelectionStyle", "readSelectionStyle"),
    BehaviorSite(SelectionStyleFlowFingerprint, "containsSelectionStyle", "readSelectionStyle"),
    BehaviorSite(SingleDollarMathFingerprint, "containsSingleDollarMath", "readSingleDollarMath"),
    BehaviorSite(HtmlPreviewIngestFingerprint, "containsHtmlPreview", "readHtmlPreview"),
    BehaviorSite(HtmlPreviewFlowFingerprint, "containsHtmlPreview", "readHtmlPreview"),
    BehaviorSite(SearchAtLaunchFingerprint, "containsSearchAtLaunch", "readSearchAtLaunch"),
    BehaviorSite(SearchAtLoginFingerprint, "containsSearchAtLaunch", "readSearchAtLaunch"),
    BehaviorSite(SearchInAutomaticChatFingerprint, "containsSearchInNewChats", "readSearchInNewChats"),
    BehaviorSite(SearchInManualChatFingerprint, "containsSearchInNewChats", "readSearchInNewChats"),
)

@Suppress("unused")
val chatBehaviorOptionsPatch: Patch = patch(
    name = "Text, math and search defaults",
    description = "Adds rows in the Replies section to choose the selected text format, " +
        "inline or separate panel text selection, how single dollar math renders, whether HTML previews show, " +
        "and the web search state at launch and in new chats. " +
        "Every row follows the app's own value until you pick one.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekBehaviorExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("chatBehaviorOptions", chatBehaviorOptionsPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addChatBehaviorRows", BEHAVIOR_ROWS_CLASS)
        behaviorSites.forEach { site ->
            redirectKeyValueRead(site.fingerprint.match(), CHAT_BEHAVIOR_CLASS, site.containsName, site.readName)
        }
    }
}
