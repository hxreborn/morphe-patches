/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonmail.misc.banner

import app.morphe.patcher.Fingerprint

internal object AutoDeleteStatesFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("AutoDeleteUpsell", "AutoDeleteDisabled", "AutoDeleteEnabled"),
)

internal object AutoDeleteBannerFingerprint : Fingerprint(
    strings = listOf("Getting the auto-delete banner failed."),
)
