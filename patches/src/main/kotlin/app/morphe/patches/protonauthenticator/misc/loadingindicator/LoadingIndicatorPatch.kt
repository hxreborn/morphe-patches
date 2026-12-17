/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonauthenticator.misc.loadingindicator

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.protonauthenticator.misc.settings.patchesSettingsPatch
import app.morphe.patches.protonauthenticator.shared.AndroidViewFingerprint
import app.morphe.patches.protonauthenticator.shared.themeColorsType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonLoadingIndicatorExtensionPatch
import app.morphe.patches.shared.misc.proton.LOADING_INDICATOR_CLASS
import app.morphe.patches.shared.misc.proton.drawPullRefreshAsLoadingIndicator
import app.morphe.patches.shared.misc.proton.markLoadingIndicatorPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.resizeLoadingIndicatorContainer
import app.morphe.patches.shared.misc.smali.descriptor
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.protonM3ELoadingIndicatorExtensionPatch

private const val ANDROID_VIEW_PARAMETERS = 6
private const val COLOR_TYPE = "J"
private const val CONTAINER_AND_INDICATOR_COLOR_REGISTERS = 4
private const val MODIFIER_COMPANION_MATCH = 1
private const val PROGRESS_CALL_MATCH = 2
private const val LOADING_INDICATOR_CONTAINER_CLASS =
    "Lapp/hxreborn/extension/protonauthenticator/loading/LoadingIndicatorContainer;"

@Suppress("unused")
val loadingIndicatorPatch: Patch = patch(
    name = "M3E loading indicator",
    description = "Shows the pull to refresh indicator as the Material 3 Expressive shape-morphing loading indicator.",
) {
    dependsOn(protonLoadingIndicatorExtensionPatch)
    dependsOn(protonM3ELoadingIndicatorExtensionPatch)
    compatibleWith(AppCompatibilities.PROTON_AUTHENTICATOR)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchMetadata("loadingIndicator", loadingIndicatorPatch, withDescription = true)
        markLoadingIndicatorPatched()
        drawPullRefreshAsLoadingIndicator(
            PullToRefreshContentFingerprint,
            ANDROID_VIEW_PARAMETERS,
            androidViewFingerprint = AndroidViewFingerprint,
            progressCallIndex = { it.instructionMatches[PROGRESS_CALL_MATCH].index },
            modifierCompanionOf = { it.instructionMatches[MODIFIER_COMPANION_MATCH].instruction.getReference<FieldReference>() },
            indicatorClass = LOADING_INDICATOR_CLASS,
        ) { producerType, producer, progress, _ ->
            val produce = classDefBy(producerType).methods.single { it.returnType == "F" && it.parameterTypes.isEmpty() }
            """
                invoke-interface { $producer }, ${descriptor(produce)}
                move-result $progress
            """
        }
        PullToRefreshIndicatorSizeFingerprint.match().let { match ->
            val (_, sizeModifier) = match.instructionMatches
            resizeLoadingIndicatorContainer(match.method, sizeModifier, LOADING_INDICATOR_CLASS)
        }

        pullToRefreshIndicatorColorsFingerprint(themeColorsType()).match().let { match ->
            val (_, indicatorCall) = match.instructionMatches
            val indicatorInvoke = indicatorCall.instruction as? RegisterRangeInstruction
                ?: throw PatchException("Expected a range invoke of the pull to refresh indicator in ${descriptor(match.method)}")
            val parameters = indicatorInvoke.getReference<MethodReference>()!!.parameterTypes.map(CharSequence::toString)
            val containerParameter = parameters.indexOf(COLOR_TYPE)
            if (containerParameter < 0 || parameters.getOrNull(containerParameter + 1) != COLOR_TYPE) {
                throw PatchException("Expected container and indicator colors in the pull to refresh indicator call")
            }
            val containerColorRegister = indicatorInvoke.startRegister + 1 + containerParameter
            val lastColorRegister = containerColorRegister + CONTAINER_AND_INDICATOR_COLOR_REGISTERS - 1
            match.method.addInstructions(
                indicatorCall.index,
                """
                    invoke-static/range { v$containerColorRegister .. v$lastColorRegister }, $LOADING_INDICATOR_CONTAINER_CLASS->containerColor(JJ)J
                    move-result-wide v$containerColorRegister
                """,
            )
        }
    }
}
