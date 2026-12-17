/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deshtelugu.misc.tracking

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private fun Match.removeRequestEnqueue(enqueues: Set<MethodReference>) {
    val enqueueIndex = method.indexOfFirstInstructionOrThrow(instructionMatches.last().index) {
        getReference<MethodReference>() in enqueues
    }
    method.removeInstruction(enqueueIndex)
}

@Suppress("unused")
val disableTrackingPatch = patch(
    name = "Disable tracking",
    description = "Stops the keyboard sending typed text, voice input, usage events, device details, " +
        "install attribution and crash reports to Desh Keyboard, Meta and Firebase.",
) {
    compatibleWith(AppCompatibilities.DESH_TELUGU_KEYBOARD)

    dependsOn(disableAnalyticsCollectionPatch, deactivateFirebaseAnalyticsPatch, disableCrashlyticsCollectionPatch)

    execute {
        val fullSentenceSender = FullSentenceSenderFingerprint.match()
        val (_, _, _, fullSentenceEnqueue) = fullSentenceSender.instructionMatches
        val enqueue = fullSentenceEnqueue.getInstruction<ReferenceInstruction>().reference as MethodReference
        fullSentenceSender.method.removeInstruction(fullSentenceEnqueue.index)
        val enqueues = setOfNotNull(enqueue, RequestQueuePostFingerprint.methodOrNull)

        EventBatchSenderFingerprint.matchAll(2..2).forEach { it.removeRequestEnqueue(enqueues) }
        listOf(
            InstallSenderFingerprint,
            KeyboardActiveSenderFingerprint,
            PerformanceSenderFingerprint,
            PlayStoreSearchInstallSenderFingerprint,
            ContentShareEventSenderFingerprint,
            DiagnosticsSenderFingerprint,
            RawEventSenderFingerprint,
            LearnedWordsSenderFingerprint,
            VoiceInputSenderFingerprint,
            StickerStatsSenderFingerprint,
            EmojiSearchSenderFingerprint,
            ReviewPromptSenderFingerprint,
            AppSizeSenderFingerprint,
            UserHistorySenderFingerprint,
            SetupDeviceInfoSenderFingerprint,
        ).forEach { it.match().removeRequestEnqueue(enqueues) }
        listOf(EmojiSuggestionSenderFingerprint, SettingsSearchSenderFingerprint).forEach {
            it.matchOrNull()?.removeRequestEnqueue(enqueues)
        }

        KeystrokeSuggestionSenderFingerprint.match().let { match ->
            val (_, _, requestPost) = match.instructionMatches
            match.method.addInstruction(requestPost.index, "return-void")
        }

        val (pingerConstructorCall, _) = HeartbeatPingerFingerprint.match().instructionMatches
        val pingerConstructor = pingerConstructorCall.getInstruction<ReferenceInstruction>().reference as MethodReference
        heartbeatPingFingerprint(pingerConstructor.definingClass).method.returnEarly()
        MetaRetentionPingFingerprint.method.returnEarly()
        QuickMessageEventSenderFingerprint.method.returnEarly()
        QuickMessageTrackingUrlSenderFingerprint.method.returnEarly()
    }
}
