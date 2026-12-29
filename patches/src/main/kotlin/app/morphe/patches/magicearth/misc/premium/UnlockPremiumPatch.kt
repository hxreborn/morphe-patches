/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.magicearth.misc.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.dart.DART_AOT_LIBRARY
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.replaceMasked

internal val STORE_SUBSCRIPTION_COPY_WITH =
    ("fd79bfa9fd030faaefe100d1bf00166ba1000054207040b800801c8be40300aa" +
        "02000014e40305aaa00b40f9a4831cf8").hexToByteArray()

internal val STORE_SUBSCRIPTION_COPY_WITH_MASK =
    ("ffffffffffffffffffffffffffffffff1f0000ffffffffffffffffffffffffff" +
        "000000fcffffffffffffffffffffffff").hexToByteArray()

internal val STORE_SUBSCRIPTION_COPY_WITH_DART_3_14 =
    ("a30f40f9a7831ef87f00166b61000054233042b863801c8ba3031ff8" +
        "bf00166ba1000054257040b8a5801c8be10305aa02000014e10305aaa1831ff8").hexToByteArray()

internal val STORE_SUBSCRIPTION_COPY_WITH_DART_3_14_MASK = ByteArray(STORE_SUBSCRIPTION_COPY_WITH_DART_3_14.size) { -1 }

internal val LOAD_TRUE = "c4820091".hexToByteArray()

internal val LOAD_TRUE_DART_3_14 = "c1820091".hexToByteArray()

internal val BRANCH_PAST_DEFAULT = "06000014".hexToByteArray()

private const val IS_ACTIVE_NULL_CHECK_OFFSET = 12

private const val IS_ACTIVE_BRANCH_OFFSET = 16

private const val IS_ACTIVE_NULL_CHECK_OFFSET_DART_3_14 = 28

private const val IS_ACTIVE_BRANCH_OFFSET_DART_3_14 = 32

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks offline maps, real-time traffic and weather, elevation maps, activity recording, " +
        "vehicle profiles, personalized voices and Android Auto.",
) {
    compatibleWith(AppCompatibilities.MAGIC_EARTH)
    availability(requireArm64)

    execute {
        val library = dartAotLibrary()

        val replaced = library.replaceMasked(
            STORE_SUBSCRIPTION_COPY_WITH,
            STORE_SUBSCRIPTION_COPY_WITH_MASK,
            mapOf(
                IS_ACTIVE_NULL_CHECK_OFFSET to LOAD_TRUE,
                IS_ACTIVE_BRANCH_OFFSET to BRANCH_PAST_DEFAULT,
            ),
        ) || library.replaceMasked(
            STORE_SUBSCRIPTION_COPY_WITH_DART_3_14,
            STORE_SUBSCRIPTION_COPY_WITH_DART_3_14_MASK,
            mapOf(
                IS_ACTIVE_NULL_CHECK_OFFSET_DART_3_14 to LOAD_TRUE_DART_3_14,
                IS_ACTIVE_BRANCH_OFFSET_DART_3_14 to BRANCH_PAST_DEFAULT,
            ),
        )
        if (!replaced) {
            throw PatchException("Could not find the store subscription state in $DART_AOT_LIBRARY")
        }
    }
}
