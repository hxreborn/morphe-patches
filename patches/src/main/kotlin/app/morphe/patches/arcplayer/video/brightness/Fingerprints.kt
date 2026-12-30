/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.arcplayer.video.brightness

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object ReadSystemBrightnessFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            smali = "Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;",
        ),
        string("screen_brightness", location = MatchAfterWithin(1)),
        methodCall(
            smali = "Landroid/provider/Settings\$System;->getInt(Landroid/content/ContentResolver;Ljava/lang/String;)I",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

internal object DefaultBrightnessFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(type = "Lcom/teeter/videoplayer/PlayerActivity;", opcode = Opcode.IGET_OBJECT),
        methodCall(
            smali = "Landroid/app/Activity;->getWindow()Landroid/view/Window;",
            location = MatchAfterImmediately(),
        ),
        fieldAccess(
            smali = "Landroid/view/WindowManager\$LayoutParams;->screenBrightness:F",
            opcode = Opcode.IGET,
            location = MatchAfterWithin(3),
        ),
        literal(0.5f, location = MatchAfterWithin(2)),
    ),
)
