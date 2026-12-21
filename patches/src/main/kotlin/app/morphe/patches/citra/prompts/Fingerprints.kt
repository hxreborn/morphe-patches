/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.citra.prompts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal object RemoteConfigPromptsFingerprint : Fingerprint(
    definingClass = "Lcom/theemulator/citra/ui/main/MainActivity;",
    returnType = "V",
    parameters = listOf("Lcom/theemulator/citra/ui/main/MainActivity;", "Lcom/theemulator/citra/data/RemoteConfig;"),
    filters = listOf(
        fieldAccess(definingClass = "Lcom/theemulator/citra/data/RemoteConfig\$Maintenance;", name = "enabled", opcode = Opcode.IGET_BOOLEAN),
        fieldAccess(definingClass = "Lcom/theemulator/citra/data/RemoteConfig\$Update;", name = "enabled", opcode = Opcode.IGET_BOOLEAN),
        methodCall(definingClass = "Lcom/theemulator/citra/ReviewHelper;", name = "onAppOpened"),
        methodCall(definingClass = "Lcom/theemulator/citra/TelegramHelper;", name = "onAppOpened"),
    ),
)
