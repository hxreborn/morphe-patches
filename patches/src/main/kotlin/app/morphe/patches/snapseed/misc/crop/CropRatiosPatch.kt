/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.crop

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.hostedcomponents.declarePublicResources
import app.morphe.patches.snapseed.misc.settings.CROP_RATIOS
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import app.morphe.patches.snapseed.misc.settings.skipWhenOff
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val addedRatios = listOf(65 to 24, 24 to 65, 20 to 9, 9 to 20, 8 to 7, 7 to 8)
private val ratioCount = HOST_RATIO_COUNT + addedRatios.size

private fun Pair<Int, Int>.resourceName() = "hx_snapseed_crop_${first}_$second"

private fun addRatioResources(): Map<Pair<Int, Int>, Pair<Long, Long>> {
    val names = addedRatios.map { it.resourceName() }
    copyResources("snapseed", ResourceGroup("drawable", *names.map { "$it.xml" }.toTypedArray()))
    document("res/values/strings.xml").use { strings ->
        addedRatios.forEach { ratio ->
            strings.documentElement.appendChild(
                strings.createElement("string").apply {
                    setAttribute("name", ratio.resourceName())
                    textContent = "${ratio.first}:${ratio.second}"
                },
            )
        }
    }
    val icons = declarePublicResources("drawable", names)
    val labels = declarePublicResources("string", names)
    return addedRatios.associateWith { icons.getValue(it.resourceName()) to labels.getValue(it.resourceName()) }
}

private fun extendRatioList() {
    val method = CropRatioListFingerprint.method
    val (length, _, construct, save) = CropRatioListFingerprint.instructionMatches
    val constructor = construct.instruction.getReference<MethodReference>()!!
    val ratios = save.getInstruction<OneRegisterInstruction>().registerA
    val (entry, icon, label, value) = (0..4).filter { it != ratios }
    val entries = addRatioResources().entries.withIndex().joinToString("\n") { (index, resources) ->
        val (ratio, ids) = resources
        """
            new-instance v$entry, ${constructor.definingClass}
            const v$icon, ${ids.first}
            const v$label, ${ids.second}
            const v$value, ${(ratio.first.toFloat() / ratio.second).toRawBits()}
            invoke-direct { v$entry, v$icon, v$label, v$value }, $constructor
            const/16 v$icon, ${HOST_RATIO_COUNT + index}
            aput-object v$entry, v$ratios, v$icon
        """
    }
    method.addInstructions(save.index, entries)
    method.replaceInstruction(length.index, "const/16 v$ratios, $ratioCount")
}

private fun showAddedButtons() {
    val method = CropRatioButtonsFingerprint.method
    val length = CropRatioButtonsFingerprint.instructionMatches.single()
    val register = "v${length.getInstruction<OneRegisterInstruction>().registerA}"
    method.addInstructionsWithLabels(
        length.index,
        """
            ${skipWhenOff(CROP_RATIOS, register, "host")}
            const/16 $register, $ratioCount
            goto :build
        """,
        ExternalLabel("host", method.getInstruction(length.index)),
        ExternalLabel("build", method.getInstruction(length.index + 1)),
    )
}

@Suppress("unused")
val cropRatiosPatch: Patch = patch(
    name = "More crop ratios",
    description = "Adds the crop ratios 65:24 (XPan), 20:9 and 8:7, each in landscape and portrait.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("cropRatios", cropRatiosPatch)
        showAddedButtons()
        extendRatioList()
        val length = CropRatioNamesFingerprint.instructionMatches[1]
        CropRatioNamesFingerprint.method.replaceInstruction(
            length.index,
            "const/16 v${length.getInstruction<OneRegisterInstruction>().registerA}, $ratioCount",
        )
    }
}
