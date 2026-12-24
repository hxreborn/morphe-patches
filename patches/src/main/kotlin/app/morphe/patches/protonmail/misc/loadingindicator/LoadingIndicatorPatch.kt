/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.loadingindicator

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.protonmail.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonLoadingIndicatorExtensionPatch
import app.morphe.patches.shared.misc.proton.LOADING_INDICATOR_CLASS
import app.morphe.patches.shared.misc.proton.SHOW_LOADING_INDICATOR
import app.morphe.patches.shared.misc.proton.androidViewFingerprint
import app.morphe.patches.shared.misc.proton.bindLoadingIndicatorView
import app.morphe.patches.shared.misc.proton.drawProgressAsLoadingIndicator
import app.morphe.patches.shared.misc.proton.markLoadingIndicatorPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.resizeLoadingIndicatorContainer
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.indexOfFirstInstructionReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val IMAGE_MODIFIER_PARAMETER = 2
private const val IMAGE_COMPOSER_PARAMETER = 7
private const val ANDROID_VIEW_PARAMETERS = 6
private const val INDICATOR_BOX_MODIFIER_REGISTER = 3

@Suppress("unused")
val loadingIndicatorPatch: Patch = patch(
    name = "M3E loading indicator",
    description = "Shows pull to refresh and loading spinners as the Material 3 Expressive shape-morphing loading indicator.",
) {
    compatibleWith(AppCompatibilities.PROTON_MAIL)
    dependsOn(protonLoadingIndicatorExtensionPatch)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("loadingIndicator", loadingIndicatorPatch, withDescription = true)
        markLoadingIndicatorPatched()

        val pullingIconMatch = PullToRefreshPullingIconFingerprint.match()
        val pullingIconMethod = pullingIconMatch.method
        val (_, _, rotation, image) = pullingIconMatch.instructionMatches
        val rotateCall = rotation.getInstruction<FiveRegisterInstruction>()
        val imageIndex = image.index
        val imageCall = image.getInstruction<RegisterRangeInstruction>()
        val imageReference = imageCall.getReference<MethodReference>()!!
        val modifierType = imageReference.parameterTypes[IMAGE_MODIFIER_PARAMETER].toString()
        val composerType = imageReference.parameterTypes[IMAGE_COMPOSER_PARAMETER].toString()

        val androidView = androidViewFingerprint(modifierType, composerType, ANDROID_VIEW_PARAMETERS)
            .originalMethod
        bindLoadingIndicatorView(androidView, null, LOADING_INDICATOR_CLASS)

        mapOf(
            "loadingIndicatorProgress" to ProtonProgressFingerprint,
            "loadingIndicatorCenteredProgress" to ProtonCenteredProgressFingerprint,
        ).forEach { (wrapperName, fingerprint) ->
            val match = fingerprint.match()
            drawProgressAsLoadingIndicator(
                match.method,
                match.instructionMatches.last().index,
                wrapperName,
                composerType,
                LOADING_INDICATOR_CLASS,
            )
        }

        PullToRefreshSpinnerFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $LOADING_INDICATOR_CLASS->isEnabled()Z
                move-result t1
                if-eqz t1, :original
                const/4 t1, 0x1
                const/4 t2, 0x0
                invoke-static { p1, t1, t2 }, $SHOW_LOADING_INDICATOR
                return-void
            """,
            ExternalLabel("original", 0),
        )

        val composerRegister = imageCall.startRegister + IMAGE_COMPOSER_PARAMETER
        val rotationRegister = rotateCall.registerD
        pullingIconMethod.addInstructions(
            imageIndex,
            """
                invoke-static { }, $LOADING_INDICATOR_CLASS->isEnabled()Z
                move-result t0
                if-eqz t0, :image
                const/4 v${composerRegister + 1}, 0x0
                move/from16 v${composerRegister + 2}, v$rotationRegister
                invoke-static/range { v$composerRegister .. v${composerRegister + 2} }, $SHOW_LOADING_INDICATOR
                goto :drawn
            """,
            ExternalLabel("image", imageIndex),
            ExternalLabel("drawn", imageIndex + 1),
        )

        PullToRefreshIndicatorSizeFingerprint.match().let { match ->
            val method = match.method
            val (_, sizeCall, indicatorBox) = match.instructionMatches
            val boxModifier = indicatorBox.getInstruction<RegisterRangeInstruction>().startRegister + INDICATOR_BOX_MODIFIER_REGISTER
            if (method.indexOfObjectSource(indicatorBox.index, boxModifier) != sizeCall.index + 1) {
                throw PatchException(
                    "Pull to refresh indicator box modifier does not come from the size call at index ${sizeCall.index} in ${descriptor(method)}",
                )
            }
            resizeLoadingIndicatorContainer(method, sizeCall, LOADING_INDICATOR_CLASS)
        }
    }
}

private fun MutableMethod.indexOfLastWrite(beforeIndex: Int, register: Int) = indexOfFirstInstructionReversed(beforeIndex - 1) {
    opcode.setsRegister() && (this as? OneRegisterInstruction)?.registerA == register
}

private fun MutableMethod.indexOfObjectSource(useIndex: Int, register: Int): Int {
    val writeIndex = indexOfLastWrite(useIndex, register)
    if (writeIndex < 0) return writeIndex
    val write = getInstruction(writeIndex)
    return when (write.opcode) {
        Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 ->
            indexOfLastWrite(writeIndex, (write as TwoRegisterInstruction).registerB)
        else -> writeIndex
    }
}
