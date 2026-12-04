/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonauthenticator.misc.loadingindicator

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patches.protonauthenticator.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonLoadingIndicatorExtensionPatch
import app.morphe.patches.shared.misc.proton.LOADING_INDICATOR_CLASS
import app.morphe.patches.shared.misc.proton.drawPullRefreshAsLoadingIndicator
import app.morphe.patches.shared.misc.proton.markLoadingIndicatorPatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.resizeLoadingIndicatorContainer
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.protonM3ELoadingIndicatorExtensionPatch

private const val ANDROID_VIEW_PARAMETERS = 6
private const val COLOR_TYPE = "J"
private const val CONTAINER_AND_INDICATOR_COLOR_REGISTERS = 4
private const val TONE_WITH_MAX_CHROMA_REGISTERS = 5
private const val TONE_WITH_MAX_CHROMA_STUB_REGISTERS = 3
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
            indicatorClass = LOADING_INDICATOR_CLASS,
        ) { producerType, producer, progress, _ ->
            val produce = classDefBy(producerType).methods.single { it.returnType == "F" && it.parameterTypes.isEmpty() }
            """
                invoke-interface { $producer }, ${descriptor(produce)}
                move-result $progress
            """
        }
        PullToRefreshIndicatorSizeFingerprint.match().let { match ->
            val (_, _, sizeModifier) = match.instructionMatches
            resizeLoadingIndicatorContainer(match.method, sizeModifier, LOADING_INDICATOR_CLASS)
        }

        PullToRefreshIndicatorColorsFingerprint.match().let { match ->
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

        ColorRoleToneFingerprint.match().let { match ->
            val (fromArgbCall, _, _, toArgbCall) = match.instructionMatches
            val hctFromArgb = fromArgbCall.methodReference
            val hctToArgb = toArgbCall.methodReference
            val hctType = hctFromArgb.returnType
            val hctFromComponents = hctFromComponentsFingerprint(hctType).originalMethod
            val hctHue = hctComponentGetterFingerprint(hctType, "getHue").originalMethod
            val hctChroma = hctComponentGetterFingerprint(hctType, "getChroma").originalMethod
            val toneWithMaxChroma = mutableClassDefBy(match.classDef.type).addStaticMethod(
                "toneWithMaxChroma",
                listOf("I", "F", "F"),
                "I",
                TONE_WITH_MAX_CHROMA_REGISTERS,
                """
                    invoke-static { p0 }, ${descriptor(hctFromArgb)}
                    move-result-object v0
                    invoke-virtual { v0 }, ${descriptor(hctHue)}
                    move-result v1
                    invoke-virtual { v0 }, ${descriptor(hctChroma)}
                    move-result v0
                    invoke-static { v0, p1 }, Ljava/lang/Math;->min(FF)F
                    move-result v0
                    invoke-static { v1, v0, p2 }, ${descriptor(hctFromComponents)}
                    move-result-object v0
                    invoke-virtual { v0 }, ${descriptor(hctToArgb)}
                    move-result v0
                    return v0
                """,
            )
            mutableClassDefBy(LOADING_INDICATOR_CONTAINER_CLASS).replaceStub(
                "toneWithMaxChroma",
                TONE_WITH_MAX_CHROMA_STUB_REGISTERS,
                """
                    invoke-static { p0, p1, p2 }, $toneWithMaxChroma
                    move-result p0
                    return p0
                """,
            )
        }
    }
}
