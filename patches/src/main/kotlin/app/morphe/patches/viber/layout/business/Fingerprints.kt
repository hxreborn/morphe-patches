/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.layout.business

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import app.morphe.patches.viber.shared.preferenceFilters

internal object ChatSelectionFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(
        string("[conversations].[deleted] = 0 and "),
        string("[conversations].[grouping_key] = 'customers_inbox_'||?"),
    ),
)

internal object BusinessInboxIntroPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("pref_business_chat_inbox_show_intro_dialog_ftue"),
)

internal object BusinessInboxTooltipPreferenceFingerprint : Fingerprint(
    filters = preferenceFilters("pref_business_chat_inbox_show_tooltip_ftue"),
)
