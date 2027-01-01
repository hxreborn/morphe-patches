/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.misc.exit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.candycrushsaga.shared.CandyCrushNativeEdit
import app.morphe.patches.candycrushsaga.shared.candyCrushNativeLibrary
import app.morphe.patches.candycrushsaga.shared.candyCrushNativePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArmStandardInstall
import app.morphe.patches.shared.misc.smali.addOverride
import app.morphe.patches.shared.misc.smali.addPublicField
import app.morphe.patches.shared.sha256Hex
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val ARM64_MAP_BACK = "60c240f9080040f9081140f9"
private const val THUMB_MAP_BACK = "d4f8d0000168096988470028a5d1012084f8"

private const val ACTIVITY_HELPER = "Lcom/king/core/activityhelper/ActivityHelper;"
private const val IN_APP_MESSAGE_MANAGER = "Lcom/braze/ui/inappmessage/BrazeInAppMessageManager;"

private val CALL_MAP_BACK_METHOD = mapOf(
    "f658c3ae188b11f10d5547590e1a0172cf95c3255f1e4f5576841acf68fb487e" to
        CandyCrushNativeEdit(0x2039de4, ARM64_MAP_BACK, "f44f41a9fe57c2a874199614"),
    "2363a46a82e7dddf7360f76d625b0b54b7453d4a7cbf68ae08a699e444438548" to
        CandyCrushNativeEdit(0x20cf4e4, ARM64_MAP_BACK, "f44f41a9fe57c2a8a5969714"),
    "659e3d7167c7308ec0e64a072e1d9605ed985c28a2b4a35899d25a9b57f84531" to
        CandyCrushNativeEdit(0x118c58a, THUMB_MAP_BACK, "02b0bde8704045f2213cc0f2c31cfc446047"),
    "bf139c4ac846fac220f1173612688006c9ca9450f6a77123b9a98cfaf63a49d5" to
        CandyCrushNativeEdit(0x11d370a, THUMB_MAP_BACK, "02b0bde870404bf6c97cc0f2c71cfc446047"),
)

@Suppress("unused")
val closeGameWithBackPatch = patch(
    name = "Close game with Back",
    description = "Pressing Back on the map or the title screen ends the game and removes it from recent apps.",
    default = false,
) {
    compatibleWith(AppCompatibilities.CANDY_CRUSH_SAGA)
    availability(requireArmStandardInstall)
    dependsOn(candyCrushNativePatch)

    execute {
        val library = resourceFile(candyCrushNativeLibrary().gameLibraryEntry)
        val sha256Hex = library.sha256Hex()
        val edit = CALL_MAP_BACK_METHOD[sha256Hex]
            ?: throw PatchException("Missing map Back edit for SHA-256 $sha256Hex")
        library.writeBytes(library.readBytes().also(edit::applyTo))

        val activityClass = DestroyGameFingerprint.classDef
        val backStartedOnPage = activityClass.addPublicField("backStartedOnPage", "Z")
        activityClass.addOverride(
            name = "dispatchKeyEvent",
            parameters = listOf("Landroid/view/KeyEvent;"),
            returnType = "Z",
            access = AccessFlags.PUBLIC,
            registers = 4,
            smali = """
                invoke-virtual { p1 }, Landroid/view/KeyEvent;->getKeyCode()I
                move-result v0
                const/4 v1, 0x4
                if-ne v0, v1, :dispatch
                invoke-virtual { p1 }, Landroid/view/KeyEvent;->getAction()I
                move-result v0
                if-nez v0, :dispatch
                invoke-virtual { p1 }, Landroid/view/KeyEvent;->getRepeatCount()I
                move-result v0
                if-nez v0, :dispatch
                invoke-static { }, $IN_APP_MESSAGE_MANAGER->getInstance()$IN_APP_MESSAGE_MANAGER
                move-result-object v0
                invoke-virtual { v0 }, $IN_APP_MESSAGE_MANAGER->isCurrentlyDisplayingInAppMessage()Z
                move-result v0
                iput-boolean v0, p0, $backStartedOnPage
                :dispatch
                invoke-super { p0, p1 }, ${activityClass.superclass}->dispatchKeyEvent(Landroid/view/KeyEvent;)Z
                move-result v0
                return v0
            """,
        )
        MapBackFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $ACTIVITY_HELPER->getInstance()$ACTIVITY_HELPER
                move-result-object v0
                invoke-virtual { v0 }, $ACTIVITY_HELPER->getActivity()Landroid/app/Activity;
                move-result-object v0
                check-cast v0, ${activityClass.type}
                iget-boolean v0, v0, $backStartedOnPage
                if-nez v0, :page
                invoke-static { }, Lcom/king/core/gameactivity/GameLib;->hideApplication()V
                :page
                return-void
            """,
        )
        HideGameFingerprint.method.addInstructionsWithLabels(
            HideGameFingerprint.instructionMatches.first().index,
            """
                move-object p0, v0
                check-cast p0, ${activityClass.type}
                iget-boolean v1, p0, $backStartedOnPage
                if-nez v1, :page
                invoke-virtual { p0 }, Landroid/app/Activity;->finishAndRemoveTask()V
                return-void
                :page
                const/4 v1, 0x1
            """,
        )
        DestroyGameFingerprint.method.apply {
            val returnIndex = indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID)
            addInstructionsWithLabels(
                returnIndex,
                """
                    invoke-virtual { p0 }, Landroid/app/Activity;->isFinishing()Z
                    move-result v0
                    if-eqz v0, :recreated
                    invoke-static {}, Landroid/os/Process;->myPid()I
                    move-result v0
                    invoke-static { v0 }, Landroid/os/Process;->killProcess(I)V
                """,
                ExternalLabel("recreated", getInstruction(returnIndex)),
            )
        }
    }
}
