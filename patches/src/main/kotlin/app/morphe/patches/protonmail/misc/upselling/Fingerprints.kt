/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.upselling

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal const val SIDEBAR_LABEL_PREFIX = "drawer_"

internal val SIDEBAR_NAVIGATION_LABEL_PREFIXES = listOf("drawer_item_", "drawer_title_")

internal val SIDEBAR_UPSELLING_LABELS = listOf(
    "drawer_upgrade_plus",
    "drawer_upgrade_unlimited",
    "drawer_upgrade_plus_black_friday",
    "drawer_upgrade_plus_special_offer",
    "drawer_upgrade_plus_spring_sale",
    "drawer_upgrade_plus_summer_sale",
)

private const val GMAIL_CARD_TITLE = "drawer_byoe_title"

internal val GMAIL_CARD_LABELS = listOf(
    "drawer_byoe_dismiss",
    "drawer_byoe_get_started",
    "drawer_byoe_subtitle",
    GMAIL_CARD_TITLE,
)

internal object GmailCardFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(resourceLiteral(ResourceType.STRING, GMAIL_CARD_TITLE)),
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

internal object GmailSpotlightFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("ByoeSpotlight(treatment="),
)

internal object AnnouncementLoadedFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("AnnouncementLoaded(userId="),
)

internal object AnnouncementShownFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("Shown(announcement="),
)

internal fun updateAnnouncementStateFingerprint(loadedType: String, announcementType: String) = Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        fieldAccess(definingClass = loadedType, type = announcementType, opcode = Opcode.IGET_OBJECT),
        methodCall(
            name = "<init>",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            opcode = Opcode.INVOKE_DIRECT,
        ),
        methodCall(
            parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;"),
            returnType = "Z",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        opcode(Opcode.IF_EQZ, MatchAfterWithin(1)),
    ),
)
