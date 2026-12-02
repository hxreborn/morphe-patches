/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.protonmail.misc.settings

import app.morphe.patcher.patch.Patch
import app.morphe.patches.protonmail.account.removeFreeAccountsLimitPatch
import app.morphe.patches.protonmail.misc.accountswipe.swipeToSwitchAccountsPatch
import app.morphe.patches.protonmail.misc.layout.hideLayoutComponentsPatch
import app.morphe.patches.protonmail.misc.loadingindicator.loadingIndicatorPatch
import app.morphe.patches.protonmail.misc.materialswitch.materialSwitchesPatch
import app.morphe.patches.protonmail.misc.notifications.accountNotificationsPatch
import app.morphe.patches.protonmail.misc.scheduleddeletion.scheduledDeletionPatch
import app.morphe.patches.protonmail.misc.scheduling.unlockCustomTimePickerPatch
import app.morphe.patches.protonmail.misc.theme.accentColorPatch
import app.morphe.patches.protonmail.misc.theme.amoledThemePatch
import app.morphe.patches.protonmail.misc.upselling.hideUpgradePromotionsPatch
import app.morphe.patches.protonmail.signature.removeSentFromSignaturePatch

internal val MAIL_CHANGELOG_SCOPES = listOf("Proton Mail")
internal val MAIL_FAMILY_SCOPES = listOf("Shared", "Proton")

internal fun mailCatalog(): List<Patch> = listOf(
    accentColorPatch,
    accountNotificationsPatch,
    amoledThemePatch,
    hideLayoutComponentsPatch,
    hideUpgradePromotionsPatch,
    loadingIndicatorPatch,
    materialSwitchesPatch,
    removeFreeAccountsLimitPatch,
    removeSentFromSignaturePatch,
    scheduledDeletionPatch,
    swipeToSwitchAccountsPatch,
    unlockCustomTimePickerPatch,
)
