/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.misc.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.addAppliedPatchMetadata
import app.morphe.patches.shared.misc.expo.disableOtaUpdatesPatch
import app.morphe.patches.shared.misc.extension.kickSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.hermes.editHermesBundle
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private const val SETTINGS_PACKAGE = "Lapp/hxreborn/extension/kick/settings/"
private const val APPLIED_PATCHES_CLASS = "${SETTINGS_PACKAGE}AppliedPatches;"
private const val PATCHES_MENU_CLASS = "${SETTINGS_PACKAGE}PatchesMenu;"

internal fun markPatchApplied(key: String, patch: Patch) =
    addAppliedPatchMetadata(APPLIED_PATCHES_CLASS, key, patch, withDescription = false)

internal val patchesSettingsPatch = patch {
    dependsOn(kickSettingsExtensionPatch, sharedPatchesAboutExtensionPatch, disableOtaUpdatesPatch)

    execute {
        addAboutRow(AppCompatibilities.KICK)
        copyResources(
            "kick",
            ResourceGroup(
                "drawable",
                "hx_kick_ic_amoled.xml",
                "hx_kick_ic_back.xml",
                "hx_kick_ic_keep_playing.xml",
                "hx_kick_ic_video_quality.xml",
            ),
        )
        editHermesBundle(::addPatchesRow)

        OpenUrlFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-virtual { p0 }, $INTENT_MODULE_CLASS->getCurrentActivity()Landroid/app/Activity;
                    move-result-object t0
                    invoke-static { t0, p1 }, $PATCHES_MENU_CLASS->open(Landroid/app/Activity;Ljava/lang/String;)Z
                    move-result t0
                    if-eqz t0, :stock
                    sget-object t0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    invoke-interface { p2, t0 }, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                    return-void
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }
    }
}
