/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.trainline.times

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val HOUR_MINUTE_24_SKELETON = "Hm"

@Suppress("unused")
val show24HourTimesPatch = patch(
    name = "Show 24-hour times",
    description = "Shows an afternoon train as 15:49 when the phone uses the 12-hour clock.",
    default = false,
) {
    compatibleWith(AppCompatibilities.TRAINLINE)

    execute {
        val (getTimeInstance) = FormatPatternFingerprint.instructionMatches
        val localeRegister = getTimeInstance.getInstruction<FiveRegisterInstruction>().registerD

        FormatPatternFingerprint.method.addInstructions(
            getTimeInstance.index,
            """
                const-string t0, "$HOUR_MINUTE_24_SKELETON"
                invoke-static { v$localeRegister, t0 }, Landroid/text/format/DateFormat;->getBestDateTimePattern(Ljava/util/Locale;Ljava/lang/String;)Ljava/lang/String;
                move-result-object t0
                return-object t0
            """,
        )
    }
}
