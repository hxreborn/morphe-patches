/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.upselling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

internal const val SIDEBAR_UPSELLING_LABEL_PREFIX = "drawer_upgrade"

internal val SIDEBAR_UPSELLING_LABELS = listOf(
    "drawer_upgrade_plus",
    "drawer_upgrade_unlimited",
    "drawer_upgrade_plus_black_friday",
    "drawer_upgrade_plus_special_offer",
    "drawer_upgrade_plus_spring_sale",
    "drawer_upgrade_plus_summer_sale",
)

internal val sidebarUpsellingRowFingerprints = SIDEBAR_UPSELLING_LABELS.map { label ->
    Fingerprint(
        returnType = "V",
        filters = listOf(
            resourceLiteral(ResourceType.STRING, label, exceptionIfResourceNotFound = false),
        ),
    )
}

internal const val UPGRADE_BUTTON_COUNT = 7

internal object UpgradeUpsellingButtonFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.STRING, "upselling_button_item_content_description"),
    ),
)

internal const val PROMOTION_MODAL_COUNT = 4

internal object PromotionModalShowStateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Show(wave="),
)

internal object HomeInterstitialPriorityFingerprint : Fingerprint(
    strings = listOf("blackFridayState", "springSaleState", "summerCampaignState", "fallPromoState"),
)
