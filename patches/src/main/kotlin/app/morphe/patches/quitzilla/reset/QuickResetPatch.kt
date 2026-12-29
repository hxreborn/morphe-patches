/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quitzilla.reset

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.addPatchInterface
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.quitzillaQuickResetExtensionPatch
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.argumentRegisters
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.makePublic
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.AccessFlags

private const val RESET = "Lapp/hxreborn/extension/quitzilla/reset"
private const val QUICK_RESET_CLASS = "$RESET/QuickReset;"
private const val DIARY_ENTRY_INTERFACE = "$RESET/DiaryEntry;"
private const val HABIT_INTERFACE = "$RESET/Habit;"
private const val UNDO_DURATION_MS = 10_000

@Suppress("unused")
val quickResetPatch = patch(
    name = "Quick reset",
    description = "Resets the timer when you hold Reset Timer, with Undo for 10 seconds. A tap still opens the form.",
) {
    compatibleWith(AppCompatibilities.QUITZILLA)
    dependsOn(quitzillaQuickResetExtensionPatch)

    execute {
        exposeEntryAndHabit()
        resetOnHold()
        offerUndo()
        fillStubs()
    }
}

private fun exposeEntryAndHabit() {
    val timestamp = ShowDiaryEntriesFingerprint.instructionMatches.last().methodReference
    val (_, readHabitId) = ResetTimerClickFingerprint.instructionMatches
    val habitId = readHabitId.methodReference
    mutableClassDefBy(timestamp.definingClass)
        .addPatchInterface(DIARY_ENTRY_INTERFACE, "patch_getTimestamp", timestamp)
    mutableClassDefBy(habitId.definingClass)
        .addPatchInterface(HABIT_INTERFACE, "patch_getId", habitId)
}

private fun resetOnHold() {
    val setClickListener = ResetTimerButtonFingerprint.instructionMatches.last()
    ResetTimerButtonFingerprint.method.addInstructions(
        setClickListener.index + 1,
        """
            invoke-static { v${setClickListener.instruction.argumentRegister(0)} }, $QUICK_RESET_CLASS->resetOnHold(Landroid/view/View;)V
        """,
    )

    val openForm = ResetTimerClickFingerprint.instructionMatches.last()
    val (_, context, entry, habit) = openForm.instruction.argumentRegisters()
    ResetTimerClickFingerprint.method.apply {
        addInstructions(
            openForm.index,
            """
                invoke-static { v$context, v$entry, v$habit }, $QUICK_RESET_CLASS->saveOnHold(Landroid/content/Context;$DIARY_ENTRY_INTERFACE$HABIT_INTERFACE)Z
                move-result t0
                if-eqz t0, :open_form
                return-void
            """,
            ExternalLabel("open_form", getInstruction(openForm.index)),
        )
    }
}

private fun offerUndo() = ShowDiaryEntriesFingerprint.method.addInstructions(
    0,
    """
        invoke-virtual { p0 }, Landroidx/fragment/app/Fragment;->requireView()Landroid/view/View;
        move-result-object t0
        invoke-static { t0, p1 }, $QUICK_RESET_CLASS->offerUndo(Landroid/view/View;Ljava/util/List;)V
    """,
)

private fun fillStubs() {
    val openForm = OpenDiaryFormFingerprint.originalMethod
    val (entry, habit, intention) = openForm.parameterTypes.map(CharSequence::toString)
    val deleteEntry = DeleteDiaryEntryFingerprint.originalMethod
    val (_, makeSnackbar, showSnackbar) = NotificationSnackbarFingerprint.instructionMatches
    val snackbarView = mutableClassDefBy("$SNACKBAR_BASE;").fields
        .single { AccessFlags.PROTECTED.isSet(it.accessFlags) && it.type.startsWith("$SNACKBAR_BASE$") }
    snackbarView.makePublic()

    mutableClassDefBy(QUICK_RESET_CLASS).apply {
        replaceStub(
            "save",
            4,
            """
                new-instance v0, ${openForm.definingClass}
                invoke-direct { v0 }, ${openForm.definingClass}-><init>()V
                const-string v1, "CREATE"
                invoke-static { v1 }, $intention->valueOf(Ljava/lang/String;)$intention
                move-result-object v1
                check-cast p0, $entry
                check-cast p1, $habit
                invoke-virtual { v0, p0, p1, v1 }, ${descriptor(openForm)}
                invoke-virtual { v0 }, ${descriptor(SaveDiaryFormFingerprint.originalMethod)}
                return-void
            """,
        )
        replaceStub(
            "delete",
            2,
            """
                new-instance v0, ${deleteEntry.definingClass}
                invoke-direct { v0 }, ${deleteEntry.definingClass}-><init>()V
                check-cast p0, $entry
                invoke-virtual { v0, p0 }, ${descriptor(deleteEntry)}
                return-void
            """,
        )
        replaceStub(
            "showUndoBar",
            5,
            """
                const v0, ${resourceId(ResourceType.STRING, "label_reset_timer_title")}
                const v1, $UNDO_DURATION_MS
                invoke-static { p0, v0, v1 }, ${makeSnackbar.methodReference}
                move-result-object v0
                invoke-virtual { v0, p1, p2 }, ${descriptor(SnackbarActionFingerprint.originalMethod)}
                iget-object v1, v0, ${descriptor(snackbarView)}
                invoke-static { v1, p0 }, $QUICK_RESET_CLASS->raiseAbovePageEnd(Landroid/view/View;Landroid/view/View;)V
                invoke-virtual { v0 }, ${showSnackbar.methodReference}
                return-void
            """,
        )
    }
}
