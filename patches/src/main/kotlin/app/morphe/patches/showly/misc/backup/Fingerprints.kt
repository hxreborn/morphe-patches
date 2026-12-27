/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.showly.misc.backup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal val traktClientId = opcode(Opcode.CONST_STRING, location = MatchAfterImmediately())

internal object TraktHeadersFingerprint : Fingerprint(
    filters = listOf(string("trakt-api-key"), traktClientId, string("trakt-api-version")),
)
