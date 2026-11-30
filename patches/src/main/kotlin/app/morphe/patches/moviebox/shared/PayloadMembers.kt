/*
 * Copyright (C) 2026 rushiranpise
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Additional terms under GPLv3 section 7:
 * - You must preserve reasonable legal notices and author attributions in this file.
 * - Modified versions must not misrepresent the origin of this file.
 *
 * Ported from rushiranpise/morphe-patches:
 * https://github.com/rushiranpise/morphe-patches/commit/636876589815a96ed23979b3a329f5b7826032af
 * Commit 636876589815a96ed23979b3a329f5b7826032af (2026-09-06),
 * patches/src/main/kotlin/app/template/patches/moviebox/phone/MovieBoxPhonePatch.kt
 */
package app.morphe.patches.moviebox.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata

internal const val MOVIEBOX_4_0_03 = "4.0.03.1020.03"
internal const val MOVIEBOX_4_0_04 = "4.0.04.1127.03"

internal const val MEMBER_PROVIDER = "Lcom/transsion/member/MemberProvider;"
internal const val PREMIUM_PROVIDER = "Lcom/transsion/member/premium/PremiumProvider;"

internal const val UNLIMITED = Int.MAX_VALUE
internal const val FREE = 0

internal fun <T> Map<String, T>.forPatchedVersion(): T {
    val version = packageMetadata.versionName
    return get(version) ?: throw PatchException(
        "MovieBox $version has no known member names. Patch one of: ${keys.joinToString()}",
    )
}
