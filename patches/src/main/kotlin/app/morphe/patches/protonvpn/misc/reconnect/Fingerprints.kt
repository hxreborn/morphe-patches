/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.reconnect

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object ErrorTypeFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("UNREACHABLE"), string("UNREACHABLE_INTERNAL"), string("MAX_SESSIONS")),
)
