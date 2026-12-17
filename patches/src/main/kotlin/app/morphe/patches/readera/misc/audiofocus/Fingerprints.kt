/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.audiofocus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object AudioFocusChangeFingerprint : Fingerprint(
    name = "onAudioFocusChange",
    parameters = listOf("I"),
    returnType = "V",
    filters = listOf(
        string("AudioFocusHelper AUDIOFOCUS_LOSS_TRANSIENT"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "V"),
        string("AudioFocusHelper AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "V"),
    ),
)
