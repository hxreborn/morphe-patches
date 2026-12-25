/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.progress

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val PROGRESS_BAR_PACKAGE = "Lcom/duolingo/data/session/progressbar"

internal object EaseLessonProgressFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "F",
    parameters = listOf("F"),
    filters = listOf(
        methodCall(definingClass = "Ljava/lang/Math;", name = "log"),
    ),
)

internal object ClassicBarMinimumWidthFingerprint : Fingerprint(
    definingClass = "$PROGRESS_BAR_PACKAGE/LessonProgressBarAndroidView;",
    name = "getMinProgressWidth",
    returnType = "F",
    parameters = listOf(),
)

internal object AnimatedBarPercentFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "F",
    parameters = listOf("F", "$PROGRESS_BAR_PACKAGE/ProgressBarInitValueCondition;", "I", "F"),
    filters = listOf(opcode(Opcode.ADD_FLOAT_2ADDR)),
)
