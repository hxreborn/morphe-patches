/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.utorrent.layout.insets

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.fillPatchNameIfPresent
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.torrent.removeProtectionPatch
import app.morphe.patches.shared.misc.extension.utorrentFixScreenInsetsExtensionPatch
import app.morphe.patches.shared.misc.extension.utorrentSettingsExtensionPatch

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/hxreborn/extension/utorrent/insets/ScreenInsets;"
private const val SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/utorrent/settings/PatchesSettingsActivity;"

@Suppress("unused")
val fixScreenInsetsPatch: Patch = patch(
    name = "Fix screen insets",
    description = "Keeps main screens and settings clear of system bars and display cutouts on Android 17.",
) {
    dependsOn(utorrentFixScreenInsetsExtensionPatch, utorrentSettingsExtensionPatch)
    compatibleWith(AppCompatibilities.UTORRENT)
    dependsOn(removeProtectionPatch)

    execute {
        mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("mainContentId" to "ll_bottom", "pageContentId" to "ll_body", "drawerContentId" to "navigation_list_layout"),
        )
        val match = ActivityContentFingerprint.match()
        val (contentView) = match.instructionMatches
        match.method.addInstruction(
            contentView.index + 1,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->attach(Landroid/app/Activity;)V",
        )
        val audio = AudioActivityFingerprint.match()
        val (_, audioContentView) = audio.instructionMatches
        audio.method.addInstruction(
            audioContentView.index + 1,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->attachAudio(Landroid/app/Activity;)V",
        )
        val queueOwner = QueueLayoutFingerprint.match().classDef.type
        val queue = queueWindowFingerprint(queueOwner).match()
        val (queueLayout) = queue.instructionMatches
        queue.method.addInstruction(
            queueLayout.index + 1,
            "invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->attachQueue(Landroid/app/Dialog;)V",
        )
    }

    finalize {
        fillPatchNameIfPresent(SETTINGS_ACTIVITY_CLASS, "fixScreenInsetsName", fixScreenInsetsPatch)
    }
}
