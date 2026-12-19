/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.voice

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.deepseek.shared.redirectKeyValueRead
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekVoiceExtensionPatch
import app.morphe.patches.shared.misc.smali.forwardStub
import java.util.logging.Logger

private val logger = Logger.getLogger("app.morphe.patches.deepseek.chat.voice")

private const val VOICE_TIMING_CLASS = "Lapp/hxreborn/extension/deepseek/voice/VoiceRecordingTiming;"

private const val VOICE_ROWS_CLASS = "Lapp/hxreborn/extension/deepseek/voice/VoiceRows;"

private const val PATCHES_SETTINGS_ACTIVITY_CLASS = "Lapp/hxreborn/extension/deepseek/settings/PatchesSettingsActivity;"

private class VoiceSite(val fingerprint: Fingerprint, val containsName: String, val readName: String)

private val voiceSites = listOf(
    VoiceSite(HoldToSpeakDelayFingerprint, "containsHoldDelay", "readHoldDelay"),
    VoiceSite(RecordingTailFingerprint, "containsRecordAfterRelease", "readRecordAfterRelease"),
    VoiceSite(SilentMicrophoneTimeoutFingerprint, "containsSilentMicrophoneTimeout", "readSilentMicrophoneTimeout"),
    VoiceSite(VoiceBitrateFingerprint, "containsUploadBitrate", "readUploadBitrate"),
)

@Suppress("unused")
val voiceRecordingTimingPatch: Patch = patch(
    name = "Voice input timing and bitrate",
    description = "Adds a Voice input section to the patches menu with rows for the press-and-hold time, " +
        "the recording time after release, the silent microphone timeout and the voice upload bitrate. " +
        "Every row follows the app's own value until you pick one. " +
        "A row for a setting the app version no longer has does nothing.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekVoiceExtensionPatch, patchesSettingsPatch)

    execute {
        markPatchApplied("voiceRecordingTiming", voiceRecordingTimingPatch)
        forwardStub(PATCHES_SETTINGS_ACTIVITY_CLASS, "addVoiceRows", VOICE_ROWS_CLASS)
        val redirected = voiceSites.count { site ->
            try {
                redirectKeyValueRead(site.fingerprint.match(), VOICE_TIMING_CLASS, site.containsName, site.readName)
                true
            } catch (exception: PatchException) {
                logger.warning("Voice site ${site.containsName} skipped: ${exception.message}")
                false
            }
        }
        if (redirected == 0) throw PatchException("No voice setting site matched")
    }
}
