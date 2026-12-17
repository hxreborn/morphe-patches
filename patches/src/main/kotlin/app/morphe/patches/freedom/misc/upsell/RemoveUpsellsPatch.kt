/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.freedom.misc.upsell

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.arm64.Arm64
import app.morphe.patches.shared.misc.dart.DART_AOT_LIBRARY
import app.morphe.patches.shared.misc.dart.NativeMethods
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.readInt
import app.morphe.patches.shared.replaceMasked
import app.morphe.patches.shared.writeInt

internal val OUTRO_STEP_LIST =
    ("e10316aac20080d2325f1794e20300aaa0035ff8a2831ff840f000b8a0035ef8403001b8" +
        "a0035df8407001b86183409121b843f95e5a1794e10300aaa0835ff8a1031ff820f000b8" +
        "c00080d220b000b80b000094a1035ff8017000b8").hexToByteArray()

internal val OUTRO_STEP_LIST_MASK =
    ("ffffffffffffffff000000fcffffffffffffffffffffffffffffffffffffffffffffffff" +
        "ffffffffffffffffff03c0ffff03c0ff000000fcffffffffffffffffffffffffffffffff" +
        "ffffffffffffffff000000fcffffffffffffffff").hexToByteArray()

internal val TODAY_FREE_USER_CHECK =
    ("a2835ff841f040b821801c8b233041b863801c8be10303aa1d01009420012037a0835ff8" +
        "01f040b821801c8b023041b8").hexToByteArray()

internal val TODAY_FREE_USER_CHECK_MASK =
    ("ffffffffffffffffffffffffffffffffffffffffffffffff000000fcffffffffffffffff" +
        "ffffffffffffffffffffffff").hexToByteArray()

internal val SETTINGS_FREE_USER_CHECK =
    ("40000054f08a0c94813041b821801c8b2a050094c0042037a0835df8a1835ff8a2035ff8" +
        "68040094e20300aaa0835df8").hexToByteArray()

internal val SETTINGS_FREE_USER_CHECK_MASK =
    ("1f0000ff000000fcffffffffffffffff000000fcffffffffffffffffffffffffffffffff" +
        "000000fcffffffffffffffff").hexToByteArray()

internal val LOAD_FALSE = "c0c20091".hexToByteArray()

internal const val TODAY_FREE_USER_CALL_OFFSET = 24

internal const val SETTINGS_FREE_USER_CALL_OFFSET = 16

internal val OUTRO_LENGTH_ONE_STEP = "400080d2".hexToByteArray()

internal const val OUTRO_LENGTH_OFFSET = 72

private const val ONBOARDING_PAYWALL_CLOSED_LOG = "Onboarding paywall closed"
private const val BRANCH_REGISTER_WITH_LINK = 0xd63f0000.toInt()
private const val BRANCH_REGISTER_MASK = 0xfffffc1f.toInt()
private const val MOVE_X1_FROM_X0 = 0xaa0003e1.toInt()

internal fun ByteArray.skipOnboardingPaywall() {
    val methods = NativeMethods(this)
    val function = methods.single(ONBOARDING_PAYWALL_CLOSED_LOG)
    val dispatch = (function.start until function.end step Arm64.INSTRUCTION_BYTES)
        .singleOrNull {
            readInt(it) and BRANCH_REGISTER_MASK == BRANCH_REGISTER_WITH_LINK &&
                readInt(it + Arm64.INSTRUCTION_BYTES) == MOVE_X1_FROM_X0
        }
        ?: throw PatchException("Could not find the onboarding paywall call (blr followed by mov x1, x0)")
    val awaitCall = methods.calls(function).firstOrNull { it > dispatch }
        ?: throw PatchException("Could not find the await after the onboarding paywall call")
    writeInt(dispatch, Arm64.branch((awaitCall + Arm64.INSTRUCTION_BYTES - dispatch) / Arm64.INSTRUCTION_BYTES))
}

@Suppress("unused")
val removeUpsellsPatch = patch(
    name = "Remove upsells",
    description = "Removes the sign-up trial offers and the Unlock Premium prompts on Today and in Settings.",
) {
    compatibleWith(AppCompatibilities.FREEDOM)
    availability(requireArm64)

    execute {
        val library = dartAotLibrary()

        val bytes = library.readBytes()
        bytes.skipOnboardingPaywall()
        library.writeBytes(bytes)

        val outroPatched = library.replaceMasked(
            OUTRO_STEP_LIST,
            OUTRO_STEP_LIST_MASK,
            mapOf(OUTRO_LENGTH_OFFSET to OUTRO_LENGTH_ONE_STEP),
        )
        if (!outroPatched) throw PatchException("Could not find the onboarding outro steps in $DART_AOT_LIBRARY")

        val todayPatched = library.replaceMasked(
            TODAY_FREE_USER_CHECK,
            TODAY_FREE_USER_CHECK_MASK,
            mapOf(TODAY_FREE_USER_CALL_OFFSET to LOAD_FALSE),
        )
        if (!todayPatched) throw PatchException("Could not find the Today free user check in $DART_AOT_LIBRARY")

        val settingsPatched = library.replaceMasked(
            SETTINGS_FREE_USER_CHECK,
            SETTINGS_FREE_USER_CHECK_MASK,
            mapOf(SETTINGS_FREE_USER_CALL_OFFSET to LOAD_FALSE),
        )
        if (!settingsPatched) throw PatchException("Could not find the Settings free user check in $DART_AOT_LIBRARY")
    }
}
