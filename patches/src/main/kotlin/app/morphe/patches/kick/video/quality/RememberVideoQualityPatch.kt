/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.video.quality

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.kick.misc.settings.markPatchApplied
import app.morphe.patches.kick.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.kickRememberVideoQualityExtensionPatch
import app.morphe.patches.shared.misc.hermes.editHermesBundle
import app.morphe.patches.shared.misc.smali.replaceStub

private const val VIDEO_QUALITY_CLASS = "Lapp/hxreborn/extension/kick/quality/VideoQuality;"

@Suppress("unused")
val rememberVideoQualityPatch: Patch = patch(
    name = "Remember video quality",
    description = "Keeps the chosen video quality in new streams and after a restart. " +
        "Disables over-the-air updates that would remove the change.",
) {
    compatibleWith(AppCompatibilities.KICK)
    dependsOn(patchesSettingsPatch, kickRememberVideoQualityExtensionPatch)

    execute {
        markPatchApplied("rememberVideoQuality", rememberVideoQualityPatch)
        editHermesBundle(::restoreQualityOnSourceLoad)

        GetMaxResolutionFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getContext()Landroid/content/Context;
                move-result-object t0
                invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getAvailableVideoTracks()Ljava/util/List;
                move-result-object t1
                iget-object t2, p0, $VIDEO_PLAYER_CLASS->maxResolution:$VIDEO_SIZE_CLASS
                invoke-static { t0, t1, t2 }, $VIDEO_QUALITY_CLASS->restoreSize(Landroid/content/Context;Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object t0
                check-cast t0, $VIDEO_SIZE_CLASS
                return-object t0
            """,
        )

        SetMaxResolutionFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0, p1 }, $VIDEO_QUALITY_CLASS->saveSize(Landroid/content/Context;Ljava/lang/Object;)V
            """,
        )

        mutableClassDefBy(VIDEO_QUALITY_CLASS).apply {
            replaceStub(
                "trackSize",
                1,
                """
                    check-cast p0, $VIDEO_TRACK_CLASS
                    invoke-virtual { p0 }, $VIDEO_TRACK_CLASS->getSize()$VIDEO_SIZE_CLASS
                    move-result-object p0
                    return-object p0
                """,
            )
            listOf("width" to "getWidth", "height" to "getHeight").forEach { (stub, getter) ->
                replaceStub(
                    stub,
                    1,
                    """
                        check-cast p0, $VIDEO_SIZE_CLASS
                        invoke-virtual { p0 }, $VIDEO_SIZE_CLASS->$getter()I
                        move-result p0
                        return p0
                    """,
                )
            }
        }
    }
}
