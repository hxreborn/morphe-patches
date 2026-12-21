/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.notein.misc.limits

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral
import com.android.tools.smali.dexlib2.Opcode

internal const val PAPER_COLOR_LIMIT = 10
internal const val FAVORITE_PEN_LIMIT = 20

internal object FavoritePenLimitFingerprint : Fingerprint(
    filters = listOf(
        opcode(Opcode.IF_LT),
        opcode(Opcode.IGET_OBJECT, MatchAfterImmediately()),
        resourceLiteral(ResourceType.STRING, "favorite_pen_size_limit", location = MatchAfterImmediately()),
    ),
)

internal object PaperColorLimitFingerprint : Fingerprint(
    filters = listOf(
        literal(PAPER_COLOR_LIMIT.toLong()),
        opcode(Opcode.IF_GE, MatchAfterImmediately()),
        newInstance("Lcom/orion/notein/domain/models/paper/ColorLimitExceededException;"),
    ),
)

internal object FavoritePenListTrimFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Lcom/orion/notein/domain/models/note/PenInfo;", name = "copy\$default"),
        methodCall(
            definingClass = "Ljava/util/ArrayList;",
            name = "add",
            parameters = listOf("I", "Ljava/lang/Object;"),
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
        literal(FAVORITE_PEN_LIMIT.toLong(), location = MatchAfterImmediately()),
        methodCall(
            parameters = listOf("Ljava/lang/Iterable;", "I"),
            returnType = "Ljava/util/List;",
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately(),
        ),
    ),
)
