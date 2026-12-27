/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.oneweather.misc.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

internal const val QUALIFIED_PROMPT_CLASS = "Lcom/oneweather/home/home/enums/QualifiedPrompt;"

internal object QualifyingPromptFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/home/home/usecases/GetQualifyingPromptUseCase;",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/Continuation;"),
    filters = listOf("WidgetAddition", "RateItDialog").map { prompt ->
        fieldAccess(definingClass = QUALIFIED_PROMPT_CLASS, name = prompt, opcode = Opcode.SGET_OBJECT)
    },
)
