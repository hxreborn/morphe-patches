/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.zipoapps

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy

private const val NO_PROMPT_CONSTANT = "NONE"

internal fun noPromptConstant(promptType: String): String {
    if (classDefBy(promptType).fields.none { it.name == NO_PROMPT_CONSTANT && it.type == promptType }) {
        throw PatchException("Could not find $NO_PROMPT_CONSTANT in the rate prompt type $promptType")
    }

    return "$promptType->$NO_PROMPT_CONSTANT:$promptType"
}
