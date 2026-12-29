/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.weather24.forecast

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch
import app.morphe.patches.weather24.misc.settings.HIDE_FORECAST_VIDEOS
import app.morphe.patches.weather24.misc.settings.clearArgument
import app.morphe.patches.weather24.misc.settings.markPatchApplied
import app.morphe.patches.weather24.misc.settings.patchesSettingsPatch
import app.morphe.patches.weather24.misc.settings.skipWhenOff
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val INFO_ITEM_CLASS = "Lcom/wetter/data/uimodel/weather/ncast/NcastInfoItemsCollection;"
private const val INFO_ITEM_TYPE_CLASS = "Lcom/wetter/data/uimodel/InfoItemType;"

private fun removeVideoInfoItems() {
    val shownItems = InfoItemsFingerprint.instructionMatches.last()
    val items = shownItems.getInstruction<OneRegisterInstruction>().registerA
    InfoItemsFingerprint.method.addInstructionsWithLabels(
        shownItems.index + 1,
        """
            ${skipWhenOff(HIDE_FORECAST_VIDEOS, "stock")}
            new-instance t0, Ljava/util/ArrayList;
            invoke-direct { t0 }, Ljava/util/ArrayList;-><init>()V
            invoke-interface { v$items }, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;
            move-result-object t1
            :next
            invoke-interface { t1 }, Ljava/util/Iterator;->hasNext()Z
            move-result t2
            if-eqz t2, :done
            invoke-interface { t1 }, Ljava/util/Iterator;->next()Ljava/lang/Object;
            move-result-object t2
            check-cast t2, $INFO_ITEM_CLASS
            invoke-virtual { t2 }, $INFO_ITEM_CLASS->getType()$INFO_ITEM_TYPE_CLASS
            move-result-object t3
            sget-object t4, $INFO_ITEM_TYPE_CLASS->VIDEO:$INFO_ITEM_TYPE_CLASS
            if-eq t3, t4, :next
            invoke-virtual { t0, t2 }, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
            goto :next
            :done
            move-object v$items, t0
        """,
        ExternalLabel("stock", InfoItemsFingerprint.method.getInstruction(shownItems.index + 1)),
    )
}

private fun removeVideoButton() {
    val method = VideoButtonFingerprint.method
    val button = VideoButtonFingerprint.instructionMatches.last().index
    method.addInstructionsWithLabels(
        button,
        """
            ${skipWhenOff(HIDE_FORECAST_VIDEOS, "stock")}
            goto :hidden
        """,
        ExternalLabel("stock", method.getInstruction(button)),
        ExternalLabel("hidden", method.getInstruction(button + 1)),
    )
}

@Suppress("unused")
val hideForecastVideosPatch: Patch = patch(
    name = "Hide forecast videos",
    description = "Hides the video headline, the Video button and the pollen video on the forecast page.",
) {
    dependsOn(spoofCertificateHeaderPatch, patchesSettingsPatch)
    compatibleWith(AppCompatibilities.WEATHER24)

    execute {
        markPatchApplied("hideForecastVideos", hideForecastVideosPatch)
        removeVideoInfoItems()
        removeVideoButton()
        PollenCardFingerprint.method.clearArgument("p2", HIDE_FORECAST_VIDEOS)
    }
}
