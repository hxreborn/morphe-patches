/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.mymoveset.misc.premium

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.expo.disableOtaUpdatesPatch
import app.morphe.patches.shared.misc.hermes.hermesVariantsPatch
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch

private const val IS_PRO_FROM_USER_1_5 =
    "90 09 04 37 02 03 01 9D 6D 0B 02 02 0B 02 02 40 00 02 9D 6D"
private const val IS_PRO_TRUE_1_5 =
    "90 09 04 37 02 03 01 9D 6D 78 02 78 02 78 02 40 00 02 9D 6D"

private const val SYNC_INTERVAL_FREE_1_5 =
    "37 05 05 07 43 B8 90 0B 06 37 06 05 08 93 57 8E 08 37 06 05 09 2B 56"
private const val SYNC_INTERVAL_PRO_1_5 =
    "37 05 05 07 43 B8 90 0B 06 37 06 05 08 2B 56 8E 08 37 06 05 09 2B 56"

private const val IS_PRO_FROM_USER_2_0 =
    "90 09 04 37 02 03 01 F6 6E 0B 02 02 0B 02 02 40 00 02 F6 6E"
private const val IS_PRO_TRUE_2_0 =
    "90 09 04 37 02 03 01 F6 6E 78 02 78 02 78 02 40 00 02 F6 6E"

private const val SYNC_INTERVAL_FREE_2_0 =
    "37 05 05 07 36 BA 90 0B 06 37 06 05 08 15 58 8E 08 37 06 05 09 D6 56"
private const val SYNC_INTERVAL_PRO_2_0 =
    "37 05 05 07 36 BA 90 0B 06 37 06 05 08 D6 56 8E 08 37 06 05 09 D6 56"

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks unlimited move views, goals and move cards, manual sync, earlier " +
        "library updates and card customization. Disables OTA updates.",
) {
    compatibleWith(AppCompatibilities.MYMOVESET)

    dependsOn(
        disableOtaUpdatesPatch,
        removePairipProtectionPatch,
        hermesVariantsPatch(
            setOf(
                IS_PRO_FROM_USER_1_5 to IS_PRO_TRUE_1_5,
                SYNC_INTERVAL_FREE_1_5 to SYNC_INTERVAL_PRO_1_5,
            ),
            setOf(
                IS_PRO_FROM_USER_2_0 to IS_PRO_TRUE_2_0,
                SYNC_INTERVAL_FREE_2_0 to SYNC_INTERVAL_PRO_2_0,
            ),
        ),
    )
}
