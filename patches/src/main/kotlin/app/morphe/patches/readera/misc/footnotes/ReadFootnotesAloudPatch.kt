/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.footnotes

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.readera.shared.TTS_FOOTNOTE_ROW
import app.morphe.patches.readera.shared.TTS_UPSELL_ROW
import app.morphe.patches.readera.shared.bindTtsPreference
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.readera.shared.hideTtsPreferenceRow
import app.morphe.patches.readera.shared.showTtsPreferenceRow
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val readFootnotesAloudPatch = patch(
    name = "Read footnotes aloud",
    description = "Reads each footnote aloud where the book refers to it, in place of its number. " +
        "Works in EPUB, FB2 and MOBI books.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(patchesSettingsPatch, disableSignatureChecksPatch)

    execute {
        registerReadEraPatch("Read footnotes aloud", "Reads each footnote where the book refers to it, in EPUB, FB2 and MOBI")
        val speakFootnotes = bindTtsPreference(TTS_FOOTNOTE_ROW)
        showTtsPreferenceRow(TTS_FOOTNOTE_ROW)
        hideTtsPreferenceRow(TTS_UPSELL_ROW)

        val isFootnote = FootnoteUtteranceFingerprint.method
        skipFootnoteFingerprint(isFootnote.definingClass, isFootnote.name).method.apply {
            removeInstructions(0, implementation!!.instructions.count())
            addInstructions(
                0,
                """
                    invoke-direct { p0, p1 }, $isFootnote
                    move-result p1
                    if-eqz p1, :skip
                    invoke-static { }, ${speakFootnotes.settingsGetter}
                    move-result-object p1
                    iget-boolean p1, p1, ${speakFootnotes.flag}
                    xor-int/lit8 p1, p1, 0x1
                    :skip
                    return p1
                """,
            )
        }

        SpeakFootnoteFingerprint.match().let { speak ->
            val (_, numberResult, _, textCall, _) = speak.instructionMatches
            val numberRegister = speak.method.getInstruction<OneRegisterInstruction>(numberResult.index).registerA
            val textIndex = textCall.index + 1
            speak.method.addInstructions(
                textIndex,
                """
                    move-result-object t0
                    invoke-static { }, ${speakFootnotes.settingsGetter}
                    move-result-object t1
                    iget-boolean t1, t1, ${speakFootnotes.flag}
                    if-eqz t1, :number
                    move-object v$numberRegister, t0
                    :number
                    nop
                """,
            )
        }
    }
}
