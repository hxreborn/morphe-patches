/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.shumei.nativechecks

internal const val SMSDK_LIBRARY_NAME = "libsmsdk.so"
internal const val SMSDK_ARM64_LIBRARY = "lib/arm64-v8a/$SMSDK_LIBRARY_NAME"

private val NATIVE_ROOT_CHECK_EDITS: List<(ByteArray) -> ByteArray> = listOf(
    ByteArray::withSuFileCheckReturningZero,
    ByteArray::withMountsReadFromEmptyFile,
    ByteArray::withRootPropertiesRenamed,
    ByteArray::withRootMarkerPathsUnresolvable,
)

internal fun ByteArray.withNativeRootChecksDisabled(): ByteArray =
    NATIVE_ROOT_CHECK_EDITS.fold(this) { library, edit -> edit(library) }
