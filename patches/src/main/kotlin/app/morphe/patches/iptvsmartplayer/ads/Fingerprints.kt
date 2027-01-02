/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.iptvsmartplayer.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object StartAdsFingerprint : Fingerprint(
    definingClass = "Lcom/iptv/MainActivity;",
    name = "onCreate",
    filters = listOf(
        fieldAccess(type = "Ljava/lang/ref/WeakReference;", opcode = Opcode.IPUT_OBJECT),
        fieldAccess(type = "Z", opcode = Opcode.IGET_BOOLEAN, location = MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        methodCall(name = "invoke", location = MatchAfterImmediately()),
    ),
)
