/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.audible.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.audibleBluetoothAutoplayExtensionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.adoptChild

private const val RECEIVER_NAME = "app.hxreborn.extension.audible.playback.BluetoothConnectReceiver"
private const val RECEIVER_CLASS = "Lapp/hxreborn/extension/audible/playback/BluetoothConnectReceiver;"

@Suppress("unused")
val disableBluetoothAutoplayPatch = patch(
    name = "Disable autoplay on Bluetooth connect",
    description = "Keeps the book paused when a car or headphones connect over Bluetooth. " +
        "Needs the Nearby devices permission on Android 12 or newer.",
) {
    compatibleWith(AppCompatibilities.AUDIBLE)
    availability(requireStandardInstall)
    dependsOn(audibleBluetoothAutoplayExtensionPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.getElementsByTagName("application").item(0).adoptChild("receiver") {
                setAttribute("android:name", RECEIVER_NAME)
                setAttribute("android:exported", "true")
                adoptChild("intent-filter") {
                    adoptChild("action") {
                        setAttribute("android:name", "android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED")
                    }
                }
            }
        }

        MediaSessionPlayFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    if-eqz p2, :play
                    invoke-static { }, $RECEIVER_CLASS->consumeRecentConnection()Z
                    move-result v0
                    if-eqz v0, :play
                    return-void
                """,
                ExternalLabel("play", getInstruction(0)),
            )
        }

        MainNavigationCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $RECEIVER_CLASS->requestPermission(Landroid/app/Activity;)V",
        )
    }
}
