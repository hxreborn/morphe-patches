/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.patreon.misc.featureflags

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.patreon.misc.settings.PATREON_EXTENSION_PACKAGE
import app.morphe.patches.shared.misc.extension.patreonFeatureFlagsExtensionPatch
import app.morphe.patches.shared.misc.extension.patreonSettingsExtensionPatch

private const val FEATURE_FLAGS_CLASS = "${PATREON_EXTENSION_PACKAGE}flags/FeatureFlags;"

internal val featureFlagsPatch = patch {
    dependsOn(patreonFeatureFlagsExtensionPatch, patreonSettingsExtensionPatch)
    execute {
        listOfNotNull(UserFlagCheckFingerprint.match(), CampaignFlagCheckFingerprint.matchOrNull()).forEach { match ->
            match.method.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { p1 }, $FEATURE_FLAGS_CLASS->isForcedOff(Ljava/lang/Enum;)Z
                        move-result v0
                        if-eqz v0, :keep_flag
                        const/4 v0, 0x0
                        return v0
                    """,
                    ExternalLabel("keep_flag", getInstruction(0)),
                )
            }
        }
    }
}
