/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.glassify.misc.sync

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EDITOR = "Landroid/content/SharedPreferences\$Editor;"

internal val markWidgetSyncAttestedPatch = patch {
    execute {
        LayoutSyncAttestedWriterFingerprint.match()

        ApplicationOnCreateFingerprint.method.addInstructions(
            1,
            """
                invoke-static { p0 }, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                move-result-object t0
                invoke-interface { t0 }, Landroid/content/SharedPreferences;->edit()$EDITOR
                move-result-object t0
                const-string t1, "$LAYOUT_SYNC_ATTESTED_KEY"
                const/4 t2, 0x1
                invoke-interface { t0, t1, t2 }, $EDITOR->putBoolean(Ljava/lang/String;Z)$EDITOR
                move-result-object t0
                invoke-interface { t0 }, $EDITOR->apply()V
            """,
        )
    }
}
