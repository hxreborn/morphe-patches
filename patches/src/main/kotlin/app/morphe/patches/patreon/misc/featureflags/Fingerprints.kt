/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.patreon.misc.featureflags

import app.morphe.patcher.Fingerprint

private const val FEATURE_FLAG_REPOSITORY = "Lcom/patreon/android/featureflag/impl/FeatureFlagRepositoryImpl;"
private const val CAMPAIGN_ID = "Lcom/patreon/android/database/model/ids/CampaignId;"
private const val CURRENT_USER_ID = "Lcom/patreon/android/database/model/ids/CurrentUserId;"

internal object UserFlagCheckFingerprint : Fingerprint(
    definingClass = FEATURE_FLAG_REPOSITORY,
    isStatic = false,
    returnType = "Z",
    parameters = listOf("L", CURRENT_USER_ID),
)

internal object CampaignFlagCheckFingerprint : Fingerprint(
    definingClass = FEATURE_FLAG_REPOSITORY,
    isStatic = false,
    returnType = "Z",
    parameters = listOf("L", CAMPAIGN_ID),
)
