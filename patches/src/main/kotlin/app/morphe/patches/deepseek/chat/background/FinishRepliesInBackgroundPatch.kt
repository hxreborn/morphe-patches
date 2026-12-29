/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.background

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.deepseek.misc.settings.ApplicationAttachFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekBackgroundExtensionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.util.adoptChild
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

private const val BACKGROUND_REPLIES_CLASS = "Lapp/hxreborn/extension/deepseek/background/BackgroundReplies;"

private const val BACKGROUND_REPLIES_ROW_CLASS = "Lapp/hxreborn/extension/deepseek/background/BackgroundRepliesRow;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private const val REPLY_SERVICE = "app.hxreborn.extension.deepseek.background.ReplyService"

private const val NOTIFICATION_ICON = "@drawable/hx_deepseek_ic_notifications"

private fun MutableMethod.eventTypeCheckedBefore(index: Int) =
    getInstruction(indexOfFirstInstructionReversedOrThrow(index) { opcode == Opcode.INSTANCE_OF })
        .getReference<TypeReference>()!!.type

@Suppress("unused")
val finishRepliesInBackgroundPatch: Patch = patch(
    name = "Finish replies in the background",
    description = "Keeps a reply streaming for up to 20 minutes after you leave DeepSeek, with a Writing a reply " +
        "notification while it runs and a Reply ready notification when it finishes. Asks once for notification " +
        "access with your first reply. With the screen off, Android can still pause the reply. " +
        "Turn it on in the patches menu.",
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    availability(requireStandardInstall)
    dependsOn(deepseekBackgroundExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("backgroundReplies", finishRepliesInBackgroundPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addBackgroundRepliesRow", BACKGROUND_REPLIES_ROW_CLASS)

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            application.adoptChild("service") {
                setAttribute("android:name", REPLY_SERVICE)
                setAttribute("android:exported", "false")
                setAttribute("android:foregroundServiceType", "dataSync")
                setAttribute("android:icon", NOTIFICATION_ICON)
            }
        }

        val (superCall) = ApplicationAttachFingerprint.instructionMatches
        ApplicationAttachFingerprint.method.addInstruction(
            superCall.index + 1,
            "invoke-static { p0 }, $BACKGROUND_REPLIES_CLASS->install(Landroid/app/Application;)V",
        )

        val events = StreamEventsFingerprint.method
        val (requestLog, finishedLog) = StreamEventsFingerprint.instructionMatches
        val startType = events.eventTypeCheckedBefore(requestLog.index)
        val endType = events.eventTypeCheckedBefore(finishedLog.index)
        events.addInstruction(
            finishedLog.index,
            "invoke-static { }, $BACKGROUND_REPLIES_CLASS->streamFinished()V",
        )
        events.addInstructions(
            0,
            """
                instance-of t0, p1, $startType
                if-eqz t0, :not_started
                invoke-static { p0 }, $BACKGROUND_REPLIES_CLASS->streamStarted(Ljava/lang/Object;)V
                :not_started
                instance-of t0, p1, $endType
                if-eqz t0, :not_ended
                invoke-static { p0 }, $BACKGROUND_REPLIES_CLASS->streamEnded(Ljava/lang/Object;)V
                :not_ended
                nop
            """,
        )
    }
}
