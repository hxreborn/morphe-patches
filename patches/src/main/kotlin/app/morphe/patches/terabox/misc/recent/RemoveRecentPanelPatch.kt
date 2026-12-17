/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.recent

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.extension.teraboxRemoveRecentPanelExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/terabox/home/RecentPanel;"

@Suppress("unused")
val removeRecentPanelPatch: Patch = patch(
    name = "Remove recent panel",
    description = "Removes Recent, Starred and Offline from Home.",
) {
    dependsOn(teraboxRemoveRecentPanelExtensionPatch)
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("removeRecentPanel", removeRecentPanelPatch)
        mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("panelTabsId" to "shortcut_tab", "panelContentId" to "shortcut_bottom_scroll"),
        )
        val fragment = HomeCardFragmentFingerprint.match().classDef
        homeViewCreatedFingerprint(fragment.type).method.apply {
            addInstruction(
                0,
                "invoke-static { p1 }, $EXTENSION_CLASS_DESCRIPTOR->updateRecentPanel(Landroid/view/View;)V",
            )
        }
        homeResumeFingerprint(fragment.type).method.apply {
            addInstructions(
                0,
                """
                    invoke-virtual { p0 }, Landroidx/fragment/app/Fragment;->getView()Landroid/view/View;
                    move-result-object t0
                    invoke-static { t0 }, $EXTENSION_CLASS_DESCRIPTOR->updateRecentPanel(Landroid/view/View;)V
                """,
            )
        }
    }
}
