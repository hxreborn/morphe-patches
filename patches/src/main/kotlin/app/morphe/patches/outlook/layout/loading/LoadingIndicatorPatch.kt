/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.outlook.layout.loading

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.outlook.misc.fix.signin.fixSignInPatch
import app.morphe.patches.outlook.misc.settings.markPatchApplied
import app.morphe.patches.outlook.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.outlookAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.extension.outlookLoadingIndicatorExtensionPatch
import app.morphe.patches.shared.misc.proton.drawPullRefreshAsLoadingIndicator
import app.morphe.patches.shared.misc.proton.resizeLoadingIndicatorContainer
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val LOADING_INDICATOR = "Lapp/hxreborn/extension/outlook/loading/LoadingIndicator;"
private const val SHOW_SPINNER = "$LOADING_INDICATOR->showSpinner(Ljava/lang/Object;JFLjava/lang/Object;I)V"
private const val ANDROID_VIEW_PARAMETERS = 6
private const val SHOW_SPINNER_REGISTERS = 12
private const val COMPOSABLE_TRAILING_PARAMETERS = 3
private const val MODIFIER_PARAMETER = 0
private const val COLOR_PARAMETER = 1
private const val OUTLOOK_SPINNER_SIZE_PARAMETER = 2

@Suppress("unused")
val loadingIndicatorPatch: Patch = patch(
    name = "Material 3 loading indicator",
    description = "Shows morphing Material 3 Expressive shapes in place of loading spinners and the pull to refresh ring.",
) {
    compatibleWith(AppCompatibilities.OUTLOOK)
    dependsOn(
        outlookAppliedPatchesExtensionPatch,
        outlookLoadingIndicatorExtensionPatch,
        fixSignInPatch,
        patchesSettingsPatch,
    )

    execute {
        markPatchApplied("material3LoadingIndicator", loadingIndicatorPatch)

        val outlookSpinner = OutlookSpinnerFingerprint.match()
        val material2Spinner = Material2SpinnerFingerprint.match()
        val material3Spinner = Material3SpinnerFingerprint.match()

        val (semanticsCall, _, sizeCall) = material2Spinner.instructionMatches
        val parameters = outlookSpinner.originalMethod.parameterTypes.map(CharSequence::toString)
        val modifierType = parameters[MODIFIER_PARAMETER]
        val composerType = parameters[parameters.size - COMPOSABLE_TRAILING_PARAMETERS]
        val sizeModifier = sizeCall.methodReference
        if (semanticsCall.methodReference.returnType != modifierType || sizeModifier.returnType != modifierType) {
            throw PatchException(
                "Expected semantics and size modifiers returning $modifierType in ${descriptor(material2Spinner.method)}",
            )
        }
        val androidViewFingerprint = androidViewFingerprint(modifierType, composerType)
        val androidView = androidViewFingerprint.originalMethod
        val functionType = androidView.parameterTypes.first().toString()

        mutableClassDefBy(LOADING_INDICATOR).replaceStub(
            "showSpinner",
            SHOW_SPINNER_REGISTERS,
            """
                and-int/lit8 v0, p5, 0x1
                if-eqz v0, :modifier
                sget-object p0, ${descriptor(outlookSpinner.originalMethod.modifierCompanion(modifierType))}
                :modifier
                check-cast p0, $modifierType
                invoke-static { p0, p3 }, ${descriptor(sizeModifier)}
                move-result-object v1
                const-class v3, $functionType
                invoke-static { v3 }, $LOADING_INDICATOR->factory(Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $functionType
                invoke-static { v3, p1, p2, p5 }, $LOADING_INDICATOR->spinnerUpdate(Ljava/lang/Class;JI)Ljava/lang/Object;
                move-result-object v2
                check-cast v2, $functionType
                move-object v3, p4
                check-cast v3, $composerType
                const/4 v4, 0x0
                const/4 v5, 0x0
                invoke-static/range { v0 .. v5 }, ${descriptor(androidView)}
                return-void
            """,
        )

        val (defaultsRead, diameterCall) = outlookSpinner.instructionMatches
        val sizeParameter = outlookSpinner.method.parameterRegister(OUTLOOK_SPINNER_SIZE_PARAMETER)
        outlookSpinner.method.showSpinnerInstead(
            """
                move/from16 t0, $sizeParameter
                and-int/lit8 t1, ${outlookSpinner.method.defaultsRegister()}, ${1 shl OUTLOOK_SPINNER_SIZE_PARAMETER}
                if-eqz t1, :sized
                sget-object t1, ${descriptor(defaultsRead.fieldReference)}
                invoke-virtual { t1 }, ${descriptor(diameterCall.methodReference)}
                move-result t0
                :sized
            """,
        )
        listOf(material2Spinner, material3Spinner).forEach { spinner ->
            val (_, diameterRead) = spinner.instructionMatches
            spinner.method.showSpinnerInstead("sget t0, ${descriptor(diameterRead.fieldReference)}")
        }

        val pullContent = pullRefreshContentFingerprint(material2Spinner.originalMethod)
        val pullCall = pullContent.match().instructionMatches.last()
        val pullIndicator = pullCall.methodReference
        val pullState = pullIndicator.parameterTypes.first().toString()
        val progressReads = pullProgressFingerprint(pullState).matchAll(1..Int.MAX_VALUE).map { match ->
            val (distanceCall, _, thresholdCall) = match.instructionMatches
            descriptor(distanceCall.methodReference) to descriptor(thresholdCall.methodReference)
        }.distinct()
        val (distance, threshold) = progressReads.singleOrNull()
            ?: throw PatchException("Expected one pull progress computation, found $progressReads")
        drawPullRefreshAsLoadingIndicator(
            pullContent,
            ANDROID_VIEW_PARAMETERS,
            androidViewFingerprint,
            progressCallIndex = { it.instructionMatches.first().index },
            modifierCompanionOf = { null },
            indicatorClass = LOADING_INDICATOR,
        ) { _, state, progress, scratch ->
            """
                invoke-virtual { $state }, $distance
                move-result $progress
                invoke-virtual { $state }, $threshold
                move-result $scratch
                div-float/2addr $progress, $scratch
            """
        }
        pullRefreshIndicatorSizeFingerprint(pullIndicator.definingClass, pullState).match().let { match ->
            val (_, containerSize) = match.instructionMatches
            resizeLoadingIndicatorContainer(match.method, containerSize, LOADING_INDICATOR)
        }
    }
}

private fun MutableMethod.showSpinnerInstead(loadSizeIntoT0: String) {
    addInstructions(
        0,
        """
            invoke-static { }, $LOADING_INDICATOR->isEnabled()Z
            move-result t0
            if-eqz t0, :stock
            $loadSizeIntoT0
            move-object/from16 t1, ${parameterRegister(MODIFIER_PARAMETER)}
            move-wide/from16 t2, ${parameterRegister(COLOR_PARAMETER)}
            move/from16 t4, t0
            move-object/from16 t5, ${parameterRegister(parameterTypes.size - COMPOSABLE_TRAILING_PARAMETERS)}
            move/from16 t6, ${defaultsRegister()}
            invoke-static/range { t1 .. t6 }, $SHOW_SPINNER
            return-void
        """,
        ExternalLabel("stock", getInstruction(0)),
    )
}

private fun Method.defaultsRegister() = parameterRegister(parameterTypes.lastIndex)

private fun Method.modifierCompanion(modifierType: String): FieldReference {
    val companionPrefix = modifierType.removeSuffix(";") + "$"
    return (implementation?.instructions ?: emptyList()).firstNotNullOfOrNull { instruction ->
        instruction.takeIf { it.opcode == Opcode.SGET_OBJECT }?.getReference<FieldReference>()
            ?.takeIf { it.definingClass.startsWith(companionPrefix) && it.type == it.definingClass }
    } ?: throw PatchException("No $modifierType companion read in ${descriptor(this)}")
}
