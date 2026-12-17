/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.settings

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.dart.dartAotLibrary

internal lateinit var nativeMethods: NativeMethods
    private set

internal val nativeMethodsPatch = patch {
    execute { nativeMethods = NativeMethods(dartAotLibrary().readBytes()) }
}
