/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.loadingindicator

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.protonpass.misc.modifierCompanion
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonLoadingIndicatorExtensionPatch
import app.morphe.patches.shared.misc.proton.LOADING_INDICATOR_CLASS
import app.morphe.patches.shared.misc.proton.drawPullRefreshAsLoadingIndicator
import app.morphe.patches.shared.misc.proton.markLoadingIndicatorPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.resizeLoadingIndicatorContainer
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ANDROID_VIEW_PARAMETERS = 5

@Suppress("unused")
val loadingIndicatorPatch: Patch = patch(
    name = "M3E loading indicator",
    description = "Shows the pull to refresh indicator as the Material 3 Expressive shape-morphing loading indicator.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(protonLoadingIndicatorExtensionPatch)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("loadingIndicator", loadingIndicatorPatch, withDescription = true)
        markLoadingIndicatorPatched()
        val content = PullRefreshContentFingerprint.match()
        val (progressCall, pullCall) = content.instructionMatches
        val indicator = pullCall.getInstruction<ReferenceInstruction>().getReference<MethodReference>()!!
        val modifierType = progressCall.getInstruction<ReferenceInstruction>().getReference<MethodReference>()!!.parameterTypes.last().toString()
        val pullState = indicator.parameterTypes.first().toString()
        val progressReads = PullRefreshProgressFingerprint.matchAll(1..Int.MAX_VALUE).mapNotNull { match ->
            val instructions = match.instructionMatches.map { it.instruction }
            val distancePulled = instructions.first().getReference<MethodReference>()!!
            if (distancePulled.definingClass != pullState) return@mapNotNull null
            Triple(
                descriptor(distancePulled),
                descriptor(instructions[2].getReference<FieldReference>()!!),
                descriptor(instructions[3].getReference<MethodReference>()!!),
            )
        }.distinct()
        val (distancePulled, threshold, thresholdValue) = progressReads.singleOrNull()
            ?: throw PatchException("Expected one PullRefreshState progress computation, found $progressReads")

        drawPullRefreshAsLoadingIndicator(
            PullRefreshContentFingerprint,
            ANDROID_VIEW_PARAMETERS,
            AndroidViewFingerprint,
            progressCallIndex = { progressCall.index },
            pullCallIndex = { pullCall.index },
            modifierCompanionOf = { it.method.modifierCompanion(modifierType, progressCall.index) },
            indicatorClass = LOADING_INDICATOR_CLASS,
        ) { _, state, progress, scratch ->
            """
                invoke-virtual { $state }, $distancePulled
                move-result $progress
                iget-object $scratch, $state, $threshold
                invoke-virtual { $scratch }, $thresholdValue
                move-result $scratch
                div-float/2addr $progress, $scratch
            """
        }
        pullRefreshIndicatorSizeFingerprint(indicator.definingClass).matchOrNull()?.let { match ->
            val (_, sizeModifier) = match.instructionMatches
            resizeLoadingIndicatorContainer(match.method, sizeModifier, LOADING_INDICATOR_CLASS)
        }
    }
}
