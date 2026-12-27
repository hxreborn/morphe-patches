/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.shared

import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

internal val paletteGroupRead = opcode(Opcode.IGET_OBJECT)

internal val paletteColorRead = fieldAccess(opcode = Opcode.IGET_WIDE, type = "J", location = MatchAfterImmediately())
