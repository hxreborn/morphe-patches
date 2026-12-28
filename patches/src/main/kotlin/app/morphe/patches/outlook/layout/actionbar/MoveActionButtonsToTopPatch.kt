/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.layout.actionbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.resource.PublicXmlManager
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.OUTLOOK_PATCH_SETTINGS_CLASS
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.extension.outlookTopActionBarExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceIntStub
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private const val TOP_ACTION_BAR_CLASS = "Lapp/hxreborn/extension/outlook/actionbar/TopActionBar;"
private const val TOP_ACTION_BAR_ID = "hx_outlook_top_action_bar"
private const val VIEW = "Landroid/view/View;"

@Suppress("unused")
val moveActionButtonsToTopPatch: Patch = patch(
    name = "Move action buttons to top",
    description = "Moves Delete, Archive and the other action buttons from the bottom to the top " +
        "when reading or selecting emails.",
    default = false,
) {
    compatibleWith(AppCompatibilities.OUTLOOK)

    dependsOn(
        outlookAppliedPatchesExtensionPatch,
        outlookTopActionBarExtensionPatch,
        fixSignInPatch,
        patchesSettingsPatch,
    )

    execute {
        markPatchApplied("moveActionButtonsToTop", moveActionButtonsToTopPatch)
        copyResources("outlook", ResourceGroup("drawable", "hx_outlook_ic_action_buttons.xml"))

        FeatureSnapshotCheckFingerprint.method.apply {
            addInstructions(
                0,
                """
                    sget-object t0, $FEATURE_CLASS->CENTRAL_DYNAMIC_ACTION_BAR:$FEATURE_CLASS
                    if-eq p0, t0, :bottom_action_bar
                    sget-object t0, $FEATURE_CLASS->MESSAGE_LIST_CONVERSATION_ACTION_BAR:$FEATURE_CLASS
                    if-ne p0, t0, :stock
                    :bottom_action_bar
                    invoke-static {}, $OUTLOOK_PATCH_SETTINGS_CLASS->moveActionButtonsToTop()Z
                    move-result t0
                    if-eqz t0, :stock
                    const/4 t0, 0x0
                    return t0
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }

        val topActionBarId = PublicXmlManager(resourceFile("res/values/public.xml")).use { publicIds ->
            publicIds.createPublicId("id", TOP_ACTION_BAR_ID)
            publicIds.getDefinedIds().getValue("id" to TOP_ACTION_BAR_ID)
        }
        mutableClassDefBy(TOP_ACTION_BAR_CLASS).apply {
            replaceIntStub("topBarId", topActionBarId)
            replaceStub(
                "newActionBar",
                3,
                """
                    new-instance v0, $COMPOSE_VIEW_CLASS
                    const/4 v1, 0x0
                    invoke-direct { v0, p0, v1 }, $COMPOSE_VIEW_CLASS-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
                    return-object v0
                """,
            )
        }
        ReadingPaneActionBarFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p2 }, $TOP_ACTION_BAR_CLASS->moveToTop($VIEW)$VIEW
                move-result-object p2
                check-cast p2, $COMPOSE_VIEW_CLASS
            """,
        )
    }
}
