/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.internetspeedmeter.statusbar

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patches.internetspeedmeter.misc.protection.removeAppProtectionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.internetspeedmeterStatusBarChannelExtensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/hxreborn/extension/internetspeedmeter/statusbar/StatusBarChannel;"
private const val STATUS_BAR_CHANNEL_SUFFIX = "_lockscreen_status_bar"

internal val showSpeedChannelsInStatusBarPatch = patch {
    execute {
        SpeedNotificationBuilderFingerprint.match().apply {
            val (_, createBuilder) = instructionMatches
            val builderRegister = createBuilder.getInstruction<FiveRegisterInstruction>().registerC
            method.addInstructions(
                createBuilder.index + 1,
                """
                    const/4 t0, 0x1
                    invoke-virtual { v$builderRegister, t0 }, Landroid/app/Notification${'$'}Builder;->setOnlyAlertOnce(Z)Landroid/app/Notification${'$'}Builder;
                """,
            )
        }

        SpeedChannelCreationFingerprint.matchAll(3..3).forEach { match ->
            val (_, createChannel) = match.instructionMatches
            val call = createChannel.getInstruction<FiveRegisterInstruction>()
            match.method.replaceInstruction(
                createChannel.index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, $EXTENSION_CLASS_DESCRIPTOR->" +
                    "replaceSilentChannels(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;)V",
            )
        }

        replaceStrings(string(SILENT_CHANNEL_SUFFIX, StringComparisonType.ENDS_WITH)) { method, _, silentId ->
            silentId.replace(SILENT_CHANNEL_SUFFIX, STATUS_BAR_CHANNEL_SUFFIX)
                .takeUnless { method.definingClass == EXTENSION_CLASS_DESCRIPTOR }
        }
    }
}

@Suppress("unused")
val fixStatusBarSpeedPatch = patch(
    name = "Fix speed missing from status bar",
    description = "Shows the speed in the status bar when Android hides silent notifications there, " +
        "without sound or vibration.",
) {
    compatibleWith(AppCompatibilities.INTERNET_SPEED_METER_LITE)

    dependsOn(
        removeAppProtectionPatch,
        internetspeedmeterStatusBarChannelExtensionPatch,
        showSpeedChannelsInStatusBarPatch,
    )
}
