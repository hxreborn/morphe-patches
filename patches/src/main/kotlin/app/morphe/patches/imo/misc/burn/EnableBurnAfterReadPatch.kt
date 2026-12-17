/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.burn

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val enableBurnAfterReadPatch = patch(
    name = "Enable burn-after-read messages",
    description = "Adds the burn-after-read option to voice messages in private and group chats.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        EnableBurnAfterReadForSendFingerprint.methodUnlessRetired()?.returnEarly(true)
        EnableGroupBurnAfterReadForSendFingerprint.methodUnlessRetired()?.returnEarly(true)
    }
}
