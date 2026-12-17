/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimateguitar.misc.pairip

import app.morphe.patcher.Fingerprint

internal object GuardedAsyncTaskDoInBackgroundFingerprint : Fingerprint(
    definingClass = GUARDED_ASYNC_TASK,
    name = DO_IN_BACKGROUND,
    returnType = "Ljava/lang/Void;",
)
