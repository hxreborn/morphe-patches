/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.sleeptimer

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.readera.shared.disableSignatureChecksPatch
import app.morphe.patches.readera.shared.patchesSettingsPatch
import app.morphe.patches.readera.shared.registerReadEraPatch
import app.morphe.patches.readera.shared.stringNameByEnglishText
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.readeraMoreSleepTimerChoicesExtensionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceMethod
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val CUSTOM_SLEEP_TIMER = "Lapp/hxreborn/extension/readera/sleeptimer/CustomSleepTimer;"
private const val CUSTOM_CHOICE = -1
private const val CUSTOM_CHOICE_LABEL = "Own value"
private const val MINUTES_PICKER_TITLE = "Select minutes"

private var customChoiceLabelName = ""
private var minutesPickerTitleName = ""
private val sleepTimerStringsPatch = patch {
    execute {
        customChoiceLabelName = stringNameByEnglishText(CUSTOM_CHOICE_LABEL)
        minutesPickerTitleName = stringNameByEnglishText(MINUTES_PICKER_TITLE)
    }
}

@Suppress("unused")
val moreSleepTimerChoicesPatch = patch(
    name = "More sleep timer choices",
    description = "Adds 5 and 10 minute options to the Read aloud sleep timer, " +
        "plus Own value for any time from 1 to 60 minutes.",
) {
    compatibleWith(AppCompatibilities.READERA)

    availability(requireArm64)

    dependsOn(
        patchesSettingsPatch,
        disableSignatureChecksPatch,
        readeraMoreSleepTimerChoicesExtensionPatch,
        sleepTimerStringsPatch,
    )

    execute {
        registerReadEraPatch(
            "More sleep timer choices",
            "Adds 5 and 10 minute timers, plus Own value for 1 to 60 minutes",
        )
        val timer = SleepTimerChoicesFingerprint.matchAll(1..1).single()
        val (_, _, _, _, choicesWrite) = timer.instructionMatches
        val choices = choicesWrite.instruction.getReference<FieldReference>()!!
        timer.classDef.replaceMethod(
            timer.method.name,
            1,
            """
                const/16 v0, 0x8
                new-array v0, v0, [I
                fill-array-data v0, :choices
                sput-object v0, $choices
                return-void
                :choices
                .array-data 4
                    5
                    10
                    15
                    30
                    45
                    60
                    $CUSTOM_CHOICE
                    0
                .end array-data
            """,
        )

        val click = SleepTimerChoiceClickFingerprint.matchAll(1..1).single()
        val setter = click.instructionMatches.first().getMethodCalled()
        click.method.addInstructions(
            0,
            """
                if-gez p1, :host_choice
                invoke-static { p2 }, $CUSTOM_SLEEP_TIMER->showMinutesPicker(Landroid/view/View;)V
                return-void
            """,
            ExternalLabel("host_choice", click.method.getInstruction(0)),
        )

        val adapter = click.method.parameterTypes.first().toString()
        val row = sleepTimerRowFingerprint(adapter).matchAll(1..1).single()
        val (choiceRead, offCheck, _, firstViewLookup, setText) = row.instructionMatches
        val labelTarget = row.method.getInstruction(firstViewLookup.index - 1)
        check(labelTarget.opcode == Opcode.CONST) { "No row id constant before the first findViewById in $adapter" }
        val choiceRegister = choiceRead.getInstruction<OneRegisterInstruction>().registerA
        val labelRegister = setText.getInstruction<FiveRegisterInstruction>().registerD
        val rowRegister = firstViewLookup.getInstruction<FiveRegisterInstruction>().registerC
        row.method.addInstructions(
            offCheck.index,
            """
                if-gez v$choiceRegister, :host_label
                invoke-static { v$rowRegister }, $CUSTOM_SLEEP_TIMER->customChoiceLabel(Landroid/view/View;)Ljava/lang/String;
                move-result-object v$labelRegister
                goto :custom_label
            """,
            ExternalLabel("host_label", row.method.getInstruction(offCheck.index)),
            ExternalLabel("custom_label", labelTarget),
        )

        val (_, minutesRead) = sleepTimerMinutesFingerprint(setter).matchAll(1..1).single().instructionMatches
        val minutes = minutesRead.instruction.getReference<FieldReference>()!!
        val settings = settingsGetterFingerprint(setter.definingClass).matchAll(1..1).single().method
        mutableClassDefBy(CUSTOM_SLEEP_TIMER).apply {
            replaceResourceIdStubs(
                ResourceType.STRING,
                mapOf(
                    "customChoiceLabelId" to customChoiceLabelName,
                    "minutesPickerTitleId" to minutesPickerTitleName,
                ),
            )
            replaceStub(
                "timerMinutes",
                1,
                """
                    invoke-static { }, ${descriptor(settings)}
                    move-result-object v0
                    iget v0, v0, $minutes
                    return v0
                """,
            )
            replaceStub(
                "setTimerMinutes",
                1,
                """
                    invoke-static { p0 }, ${descriptor(setter)}
                    return-void
                """,
            )
        }
    }
}
