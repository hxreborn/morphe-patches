/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.accounts

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.deepseek.misc.loginentry.loginEntryHookPatch
import app.morphe.patches.deepseek.misc.settings.MmkvDefaultFingerprint
import app.morphe.patches.deepseek.misc.settings.patchesSettingsPatch
import app.morphe.patches.deepseek.shared.markPatchApplied
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.deepseekAccountsExtensionPatch
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val ACCOUNTS = "Lapp/hxreborn/extension/deepseek/accounts/"

private const val SETTINGS = "Lapp/hxreborn/extension/deepseek/settings/"

@Suppress("unused")
val switchBetweenSavedAccountsPatch: Patch = patch(
    name = "Switch between saved accounts",
    description = "Adds an Accounts page to the patches menu that keeps several accounts signed in and switches " +
        "between them. Saved sign-ins are encrypted on this device. Each account keeps its own chats, custom " +
        "instructions, greeting, wallpaper, assistant picture and emoji rain. Switching restarts the app.",
    default = false,
) {
    compatibleWith(*AppCompatibilities.DEEPSEEK_APPS)
    dependsOn(deepseekAccountsExtensionPatch, loginEntryHookPatch, patchesSettingsPatch)

    execute {
        StoredSessionSerializerFingerprint.match()
        AccountDatabaseNameFingerprint.match()

        markPatchApplied("accountSwitcher", switchBetweenSavedAccountsPatch)

        mutableClassDefBy("${ACCOUNTS}AccountSwitcher;").replaceStub(
            "store",
            1,
            """
                invoke-static { }, ${descriptor(MmkvDefaultFingerprint.originalMethod)}
                move-result-object v0
                return-object v0
            """,
        )
        mutableClassDefBy("${SETTINGS}LoginEntry;").replaceStub(
            "canReturnToSavedAccount",
            1,
            """
                invoke-static { }, ${ACCOUNTS}AccountSwitcher;->canReturnToSavedAccount()Z
                move-result v0
                return v0
            """,
        )
        forwardStub("${SETTINGS}PatchesSettingsActivity;", "addAccountsRow", "${ACCOUNTS}AccountsRow;")
        forwardStub("${SETTINGS}PatchesSettingsActivity;", "openAccountsPage", "${ACCOUNTS}AccountsRow;", "openPage")

        val (storeReady) = ApplicationCreateFingerprint.instructionMatches
        val application = (storeReady.instruction as FiveRegisterInstruction).registerC
        ApplicationCreateFingerprint.method.addInstruction(
            storeReady.index + 1,
            "invoke-static { v$application }, ${ACCOUNTS}AccountSwitcher;->onAppStart(Landroid/content/Context;)V",
        )

        val (_, saveCall) = SaveSessionFingerprint.instructionMatches
        val session = (saveCall.instruction as FiveRegisterInstruction).registerE
        SaveSessionFingerprint.method.addInstruction(
            saveCall.index + 1,
            "invoke-static { v$session }, ${ACCOUNTS}AccountSwitcher;->onSessionSaved(Ljava/lang/String;)V",
        )
    }
}
