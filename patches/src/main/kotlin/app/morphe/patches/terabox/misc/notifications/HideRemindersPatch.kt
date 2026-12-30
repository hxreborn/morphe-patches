/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.notifications

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.terabox.misc.settings.REMINDERS_HIDDEN
import app.morphe.patches.terabox.misc.settings.markPatchApplied
import app.morphe.patches.terabox.misc.settings.overrideWhenEnabled
import app.morphe.patches.terabox.misc.settings.patchesSettingsPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/terabox/notifications/NotificationToolbar;"

@Suppress("unused")
val hideRemindersPatch: Patch = patch(
    name = "Hide reminders and toolbar",
    description = "Removes the permanent toolbar and the photo, video, storage and widget reminders from notifications. " +
        "Android 11 and older keep a plain silent notification.",
) {
    compatibleWith(AppCompatibilities.TERABOX)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hideReminders", hideRemindersPatch)
        ReminderMessageFingerprint.method.overrideWhenEnabled(REMINDERS_HIDDEN) { returnEarly() }
        ToolbarSupportedFingerprint.method.overrideWhenEnabled("$EXTENSION_CLASS->isRemoved()Z") { returnEarly(false) }
        ToolbarImagesLoadedFingerprint.method.overrideWhenEnabled(REMINDERS_HIDDEN) { returnEarly() }
        ToolbarNotificationFingerprint.method.apply {
            val toolbarIndex = ToolbarNotificationFingerprint.instructionMatches.first().index
            addInstructionsAtControlFlowLabel(
                toolbarIndex,
                """
                    invoke-static { p0 }, $EXTENSION_CLASS->plainNotification(Landroid/content/Context;)Landroid/app/Notification;
                    move-result-object v0
                    if-eqz v0, :toolbar
                    return-object v0
                """,
                ExternalLabel("toolbar", getInstruction(toolbarIndex)),
            )
        }
        val refreshToolbar = RefreshToolbarFingerprint.method
        mutableClassDefBy(EXTENSION_CLASS).apply {
            forwardStub("refresh", refreshToolbar.definingClass, refreshToolbar.name)
            replaceResourceIdStubs(ResourceType.DRAWABLE, mapOf("smallIcon" to "ic_element_appicon_netdisk_new"))
        }
    }
}
