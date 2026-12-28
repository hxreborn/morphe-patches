/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.quitzilla.misc.nags

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.util.cloneMutable
import app.morphe.util.findElementByAttributeValueOrThrow

private val promotionalPreferenceKeys = listOf(
    "remove_ads",
    "key_stay_in_touch_category",
    "key_more_aps_category",
    "pref_send_feedback",
    "pref_other_apps",
)

private val hidePromotionalSettingsPatch = patch {
    execute {
        document("res/xml/preferences.xml").use { document ->
            document.documentElement.setAttribute("xmlns:app", "http://schemas.android.com/apk/res-auto")
            val preferences = document.getElementsByTagName("*")
            promotionalPreferenceKeys.forEach { key ->
                preferences.findElementByAttributeValueOrThrow("android:key", key)
                    .setAttribute("app:isPreferenceVisible", "false")
            }
        }
    }
}

private val skipOnboardingOffersPatch = patch {
    execute {
        val finishOnboarding = OnboardingNextStepFingerprint.method.cloneMutable(name = "finishOnboarding").apply {
            removeInstruction(OnboardingNextStepFingerprint.instructionMatches.first().index)
        }
        OnboardingNextStepFingerprint.classDef.methods.add(finishOnboarding)

        NotificationStepDoneFingerprint.method.replaceInstruction(
            NotificationStepDoneFingerprint.instructionMatches.last().index,
            "invoke-direct { p0 }, ${descriptor(finishOnboarding)}",
        )

        OnboardingFinishFingerprint.method.removeInstruction(
            OnboardingFinishFingerprint.instructionMatches.single().index,
        )
    }
}

@Suppress("unused")
val removeNagsPatch = patch(
    name = "Remove nags",
    description = "Removes the rating prompts, the trial and upgrade screens at the end of onboarding, and the " +
        "Go Premium, Follow us on Instagram, Recommended for You, Send Feedback and More apps entries in Settings.",
) {
    compatibleWith(AppCompatibilities.QUITZILLA)

    dependsOn(hidePromotionalSettingsPatch, skipOnboardingOffersPatch)

    execute {
        RatingCardDueFingerprint.method.returnEarly(false)
        StoreReviewDueFingerprint.method.returnEarly(false)
    }
}
