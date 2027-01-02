/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.rdioscanner.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal object LoadBannerAdFingerprint : Fingerprint(
    name = "onMethodCall",
    strings = listOf("loadBannerAd"),
    filters = listOf(
        methodCall(name = "setAdListener"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "V", location = MatchAfterWithin(4)),
    ),
)

internal object ConsentFormAvailableFingerprint : Fingerprint(
    name = "onMethodCall",
    strings = listOf("ConsentInformation#isConsentFormAvailable"),
    filters = listOf(
        methodCall(smali = "Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;"),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        opcode(Opcode.MOVE, MatchAfterImmediately()),
    ),
)
