/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.patreon.layout.promotions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.instanceOf
import app.morphe.patcher.string

internal object FeedBannerCardFingerprint : Fingerprint(
    definingClass = "Lcom/patreon/android/data/api/network/requestobject/FeedItemSchemaKt;",
    name = "feedBannerCard",
    returnType = "Lcom/patreon/android/data/api/network/requestobject/FeedBannerSchema;",
)

internal object UpsellSheetStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("ShowFreeMembershipUpsellBottomSheet(campaignId=")),
)

internal fun upsellStateDispatcherFingerprint(upsellSheetType: String) = Fingerprint(
    filters = listOf(instanceOf(upsellSheetType)),
    custom = { _, classDef -> classDef.type != upsellSheetType },
)
