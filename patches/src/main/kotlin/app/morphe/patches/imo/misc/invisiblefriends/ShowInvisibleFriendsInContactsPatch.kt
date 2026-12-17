/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.invisiblefriends

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.imo.shared.enumConstantField
import app.morphe.patches.imo.shared.storedFlagGetterFingerprint
import app.morphe.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val showInvisibleFriendsInContactsPatch = patch(
    name = "Show invisible friends in contacts",
    description = "Adds the Invisible Friends entry to the contacts list. Requires at least one invisible friend.",
) {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.IMO_HD)

    execute {
        storedFlagGetterFingerprint(enumConstantField("ENABLE_ENTRANCE_IN_CONTACT_LIST"))
            .method.returnEarly(true)
    }
}
