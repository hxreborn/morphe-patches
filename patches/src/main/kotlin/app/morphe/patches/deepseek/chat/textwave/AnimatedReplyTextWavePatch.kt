/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.textwave

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekTextWaveExtensionPatch
import app.morphe.patches.shared.misc.smali.addMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.parameterRegister
import app.morphe.util.findInstructionIndicesReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val TEXT_WAVE_CLASS = "Lapp/hxreborn/extension/deepseek/textwave/TextWave;"

private const val WAVE_ROWS_CLASS = "Lapp/hxreborn/extension/deepseek/textwave/WaveRows;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val PAINT = "Landroid/graphics/Paint;"

private const val RUNNABLE = "Ljava/lang/Runnable;"

private const val TEXT_DRAW_METHOD_COUNT = 8

private val TEXT_DRAW_NAMES = setOf("drawText", "drawTextRun", "drawGlyphs")

@Suppress("unused")
val animatedReplyTextWavePatch: Patch = patch(
    name = "Animated reply text wave",
    description = "Sweeps a moving light band across neutral-colored chat text such as replies. " +
        "Adds a Wave speed row with Slow, Normal and Fast. Stops in battery saver and when animations are off. " +
        "Turn it on in the patches menu.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekTextWaveExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("animatedReplyTextWave", animatedReplyTextWavePatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addWaveSpeedRow", WAVE_ROWS_CLASS)
        hookTextCanvas()
        hookTextNode()
    }
}

private fun hookTextCanvas() {
    val canvas = TextCanvasFingerprint.match().classDef
    val drawMethods = canvas.methods.filter {
        it.name in TEXT_DRAW_NAMES && it.parameterTypes.lastOrNull()?.toString() == PAINT
    }
    if (drawMethods.size != TEXT_DRAW_METHOD_COUNT) {
        throw PatchException(
            "Text canvas ${canvas.type} has ${drawMethods.size} text draw methods ending in a Paint, " +
                "expected $TEXT_DRAW_METHOD_COUNT",
        )
    }
    drawMethods.forEach { method ->
        method.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
            method.addInstructions(index, "invoke-static { }, $TEXT_WAVE_CLASS->endText()V")
        }
        val paint = method.parameterRegister(method.parameterTypes.lastIndex)
        method.addInstructions(0, "invoke-static { $paint }, $TEXT_WAVE_CLASS->beginText($PAINT)V")
    }
}

private fun hookTextNode() {
    val match = AnnotatedTextDrawFingerprint.match()
    val draw = match.method
    val node = match.classDef
    val drawParameters = draw.parameterTypes.map(CharSequence::toString)
    val drawInterface = node.interfaces.mapNotNull { classDefByOrNull(it) }.singleOrNull { type ->
        type.methods.any { it.name == draw.name && it.parameterTypes.map(CharSequence::toString) == drawParameters }
    } ?: throw PatchException("${node.type} has no single interface that declares ${draw.name}")
    val invalidateDraws = InvalidateDrawFingerprint.matchAllOrNull().orEmpty().map { it.originalMethod }.filter {
        it.parameterTypes.single().toString() == drawInterface.type
    }
    val invalidateDraw = invalidateDraws.singleOrNull() ?: throw PatchException(
        "Found ${invalidateDraws.size} invalidate draw methods taking ${drawInterface.type}, expected 1",
    )
    if (node.methods.any { it.name == "run" && it.parameterTypes.isEmpty() }) {
        throw PatchException("${node.type} already declares run(), so it cannot be a Runnable")
    }

    draw.findInstructionIndicesReversedOrThrow(Opcode.RETURN_VOID).forEach { index ->
        draw.addInstructionsAtControlFlowLabel(index, "invoke-static { }, $TEXT_WAVE_CLASS->endNode()V")
    }
    draw.addInstructions(0, "invoke-static { p0 }, $TEXT_WAVE_CLASS->beginNode($RUNNABLE)V")

    node.interfaces.add(RUNNABLE)
    node.addMethod(
        "run",
        emptyList(),
        "V",
        AccessFlags.PUBLIC.value,
        1,
        """
            invoke-static { p0 }, ${descriptor(invalidateDraw)}
            return-void
        """,
    )
}
