/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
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
