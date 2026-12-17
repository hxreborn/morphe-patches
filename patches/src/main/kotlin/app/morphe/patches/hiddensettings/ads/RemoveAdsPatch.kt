/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.hiddensettings.ads

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.hiddensettings.misc.settings.markPatchApplied
import app.morphe.patches.hiddensettings.shared.DartCheck
import app.morphe.patches.hiddensettings.shared.applyDartChecks
import app.morphe.patches.hiddensettings.shared.instruction
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.extension.hiddenSettingsSettingsExtensionPatch
import app.morphe.patches.shared.misc.requireArm64

private val LOAD_NULL_INTO_X0 = instruction(0xaa1603e0.toInt())

internal val BANNER_AD_LOAD = DartCheck(
    name = "banner ad load",
    pattern = (
        "fd79bfa9fd030faaef4100d1b6831ff8e20301aaa1031ff8502740f9ff0110eb69020054" +
            "602f40f93112f797403f40f900d84cf9504b40f91f00106b81000054622f4091424c47f9" +
            "37640c94e10300aaa2035ff808000094e10300aaa1031ff89311f797e00316aa8810f717" +
            "266c0c94edffff17"
        ).hexToByteArray(),
    mask = (
        "ffffffffffffffffffffffffff0fe0ffffffffffff0fe0ffff03c0ffffffffff1f0000ff" +
            "ff03c0ff000000fcff03c0ffff03c0ffff03c0ffffffffff1f0000ffff03c0ffff03c0ff" +
            "000000fcffffffffff0fe0ff000000fcffffffffff0fe0ff000000fcffffffff000000fc" +
            "000000fc000000fc"
        ).hexToByteArray(),
    replacements = mapOf(84 to LOAD_NULL_INTO_X0),
)

internal val INTERSTITIAL_AD_LOAD = DartCheck(
    name = "interstitial ad load",
    pattern = (
        "602f40f9658bf8979f000094e10300aa6033409100c040f9a1831ef820f000b8a0035ff8" +
            "203001b86033409100c440f9207000b8403f40f900d84cf9504b40f91f00106b81000054" +
            "622f4091424c47f960dd0d94e10300aaa2835ef819000094e10300aaa1031ff8bc8af897" +
            "e00316aab189f817"
        ).hexToByteArray(),
    mask = (
        "ff03c0ff000000fc000000fcffffffffff03c0ffff03c0ffff0fe0ffff0fe0ffff0fe0ff" +
            "ff0fe0ffff03c0ffff03c0ffff0fe0ffff03c0ffff03c0ffff03c0ffffffffff1f0000ff" +
            "ff03c0ffff03c0ff000000fcffffffffff0fe0ff000000fcffffffffff0fe0ff000000fc" +
            "ffffffff000000fc"
        ).hexToByteArray(),
    replacements = mapOf(92 to LOAD_NULL_INTO_X0),
)

internal val AD_LOAD_CHECKS = listOf(BANNER_AD_LOAD, INTERSTITIAL_AD_LOAD)

@Suppress("unused")
val removeAdsPatch: Patch = patch(
    name = "Remove ads",
    description = "Removes banner and interstitial ads and the ad consent form. Rewarded ads the app " +
        "offers for a feature are left untouched.",
) {
    compatibleWith(AppCompatibilities.HIDDEN_SETTINGS)
    availability(requireArm64)
    dependsOn(hiddenSettingsSettingsExtensionPatch)

    execute {
        markPatchApplied("removeAds", removeAdsPatch)
        dartAotLibrary().applyDartChecks(AD_LOAD_CHECKS)
        ConsentRequestFingerprint.method.returnEarly()
    }
}
