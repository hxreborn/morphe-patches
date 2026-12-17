/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.watchit.misc.piracy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.smali.descriptor

internal val disablePiracyCheckPatch = patch {
    execute {
        val start = PiracyCheckerStartFingerprint.match()
        val (allowCallbackRead) = start.instructionMatches
        val allowCallbackField = allowCallbackRead.fieldReference
        val (allowCallbackCall) = allowVerificationCallbackFingerprint(allowCallbackField.type)
            .match(start.method, start.classDef).instructionMatches

        start.method.addInstructions(
            0,
            """
                iget-object v0, p0, ${descriptor(allowCallbackField)}
                if-eqz v0, :skip
                invoke-virtual { v0 }, ${descriptor(allowCallbackCall.methodReference)}
                :skip
                return-void
            """,
        )
    }
}
