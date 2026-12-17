/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.settings

internal typealias NativeFunction = app.morphe.patches.shared.misc.dart.NativeFunction
internal typealias NativeMethods = app.morphe.patches.shared.misc.dart.NativeMethods

internal fun NativeMethods.asyncBodyStart(function: NativeFunction): Int =
    asyncBodyStart(function, single("/api/base/v1/review/trigger"))
