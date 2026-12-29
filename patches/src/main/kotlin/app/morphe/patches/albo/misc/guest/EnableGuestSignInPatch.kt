/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.albo.misc.guest

import app.morphe.patcher.patch.patch
import app.morphe.patches.albo.misc.LibraryEdit
import app.morphe.patches.albo.misc.applyFirstMatchingEdits
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.pairip.removePairipProtectionPatch
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.signature.spoofCertificateHeaderPatch

private val NOP = "1f2003d5".hexToByteArray()
private val BRANCH_OVER_TOKEN_CHECK = "0a000014".hexToByteArray()
private val LOAD_NULL_AND_BRANCH_OVER_TOKEN_REQUEST = "e00316aa03000014".hexToByteArray()

private val GUEST_BUTTON_VISIBILITY_CHECK = LibraryEdit(
    pattern = ("30f05f3811f05f38300a508a1f825cea400000545832229484042036a0835ff8" +
        "60002037e00316aa").hexToByteArray(),
    mask = ("ffffffffffffffffffffffffffffffff1f0000ff000000fc1f00f8ffff0fe0ff" +
        "1f00f8ffffffffff").hexToByteArray(),
    replacementOffset = 24,
    replacement = NOP,
)

private val FLAGGED_CAPTCHA_TOKEN_REQUEST = LibraryEdit(
    pattern = ("a08357f801f040b821801c8b62374491423c47f908e9d39740012037" +
        "a08357f8013041b821801c8b70010094e10300aa").hexToByteArray(),
    mask = ("ff0fe0ffffffffffffffffffff0380ffff03c0ff000000fc1f00f8ff" +
        "ff0fe0ffffffffffffffffff000000fcffffffff").hexToByteArray(),
    replacementOffset = 24,
    replacement = BRANCH_OVER_TOKEN_CHECK,
)

private val CAPTCHA_TOKEN_REQUEST = LibraryEdit(
    pattern = ("a08357f801f040b821801c8b70010094e10300aaa10317f896c77094" +
        "a00317f8a10358f83f00166b010100541f0aca97013043b8").hexToByteArray(),
    mask = ("ff0fe0ffffffffffffffffff000000fcffffffffff0fe0ff000000fc" +
        "ff0fe0ffff0fe0ffffffffff1f0000ff000000fcff0fe0ff").hexToByteArray(),
    replacementOffset = 12,
    replacement = LOAD_NULL_AND_BRANCH_OVER_TOKEN_REQUEST,
)

private val GUEST_SIGN_IN_SITES = mapOf(
    "guest button visibility check" to listOf(GUEST_BUTTON_VISIBILITY_CHECK),
    "guest captcha token request" to listOf(FLAGGED_CAPTCHA_TOKEN_REQUEST, CAPTCHA_TOKEN_REQUEST),
)

@Suppress("unused")
val enableGuestSignInPatch = patch(
    name = "Enable guest sign-in",
    description = "Enables guest sign-in without a Google account.",
) {
    compatibleWith(AppCompatibilities.ALBO)
    availability(requireArm64)
    dependsOn(removePairipProtectionPatch, spoofCertificateHeaderPatch)

    execute {
        dartAotLibrary().applyFirstMatchingEdits(GUEST_SIGN_IN_SITES)
    }
}
