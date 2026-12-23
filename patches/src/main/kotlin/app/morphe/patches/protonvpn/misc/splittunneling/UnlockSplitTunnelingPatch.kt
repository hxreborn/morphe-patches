/*
 * Copyright (C) 2026 Hoo-dles
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hoo-dles/morphe-patches:
 * https://github.com/hoo-dles/morphe-patches/commit/ef804d67c346ee40f6430b80962896df4f9b880e
 * Commit ef804d67c346ee40f6430b80962896df4f9b880e (2026-09-02),
 * patches/src/main/kotlin/hoodles/morphe/patches/protonvpn/splittunneling/UnlockSplitTunnelingPatch.kt
 */
package app.morphe.patches.protonvpn.misc.splittunneling

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonvpn.misc.restrictions.TvSetting
import app.morphe.patches.protonvpn.misc.restrictions.unlockTvSetting
import app.morphe.patches.protonvpn.misc.restrictions.unlockUserSetting
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.proton.markPatchApplied

@Suppress("unused")
val unlockSplitTunnelingPatch: Patch = patch(
    name = "Unlock split tunneling",
    description = "Unlocks split tunneling on free plans.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied(VPN_SETTINGS_CLASS, "unlockSplitTunneling", unlockSplitTunnelingPatch)
        unlockUserSetting(
            SplitTunnelingViewStateFingerprint,
            splitTunnelingRestrictionFingerprint(),
        )
        unlockTvSetting(TvSetting.SPLIT_TUNNELING)
    }
}
