/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.catzy

import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patches.catzy.misc.protection.removeAppProtectionPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64Availability
import app.morphe.patches.shared.misc.extension.kotlinUuidExtensionPatch

internal fun catzyPatch(
    name: String,
    description: String,
    selection: PatchAvailability = PatchAvailability.ENABLED,
    block: () -> Unit,
) = patch(name, description) {
    compatibleWith(AppCompatibilities.CATZY)

    availability(arm64Availability(selection))

    dependsOn(removeAppProtectionPatch, kotlinUuidExtensionPatch)

    execute(block)
}
