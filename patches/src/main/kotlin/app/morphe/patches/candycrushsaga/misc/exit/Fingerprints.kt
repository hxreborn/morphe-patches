/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.candycrushsaga.misc.exit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object MapBackFingerprint : Fingerprint(
    definingClass = "Lcom/king/core/JavaExceptionGeneratorForTest;",
    name = "generateUncaughtException",
)

internal object HideGameFingerprint : Fingerprint(
    definingClass = "Lcom/king/core/gameactivity/GameLib\$",
    name = "run",
    filters = listOf(methodCall(name = "moveTaskToBack")),
)

internal object DestroyGameFingerprint : Fingerprint(
    definingClass = "Lcom/king/main/EngineActivity;",
    name = "onDestroy",
)
