/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.guest

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.misc.smali.addOverride
import app.morphe.patches.shared.misc.smali.argumentRegister
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_PACKAGE = "Lapp/hxreborn/extension/protonvpn/guest/signin"
private const val GUEST_SIGN_IN_CLASS = "$EXTENSION_PACKAGE/TvGuestSignIn;"
private const val GUEST_BUTTON_CLASS = "$EXTENSION_PACKAGE/TvGuestButton;"
private const val WELCOME_SCREEN_CLASS = "$EXTENSION_PACKAGE/TvWelcomeScreen;"

private const val ADD_ACCOUNT_ACTIVITY = "Lme/proton/core/auth/presentation/ui/AddAccountActivity;"
private const val TV_MAIN_ACTIVITY = "Lcom/protonvpn/android/tv/main/TvMainActivity;"

private const val ON_ACTIVITY_RESULT = "onActivityResult"

private const val ACTIVITY_RESULT_REGISTERS = 4
private const val INTENT_STUB_REGISTERS = 3

private fun MutableClass.replaceIntentStub(name: String, target: String) = replaceStub(
    name,
    INTENT_STUB_REGISTERS,
    """
        new-instance v0, Landroid/content/Intent;
        const-class v1, $target
        invoke-direct { v0, p0, v1 }, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V
        return-object v0
    """,
)

internal fun addTvGuestSignIn() {
    mutableClassDefBy(GUEST_SIGN_IN_CLASS).apply {
        replaceIntentStub("guestIntent", ADD_ACCOUNT_ACTIVITY)
        replaceIntentStub("mainActivityIntent", TV_MAIN_ACTIVITY)
        methods.single { it.name == "phoneIdentity" }.returnEarly(PHONE_APP_IDENTITY)
    }

    AppIdentityFingerprint.match().run {
        val (concat) = instructionMatches
        val identity = "v${concat.instruction.argumentRegister(0)}"
        method.addInstructions(
            concat.index,
            """
                invoke-static { $identity }, $GUEST_SIGN_IN_CLASS->appIdentity(Ljava/lang/String;)Ljava/lang/String;
                move-result-object $identity
            """,
        )
    }

    TvQrLoginOnCreateFingerprint.classDef.apply {
        addOverride(
            ON_ACTIVITY_RESULT,
            listOf("I", "I", "Landroid/content/Intent;"),
            "V",
            AccessFlags.PROTECTED,
            ACTIVITY_RESULT_REGISTERS,
            """
                invoke-super { p0, p1, p2, p3 }, $superclass->$ON_ACTIVITY_RESULT(IILandroid/content/Intent;)V
                invoke-static { p0, p1, p2 }, $GUEST_SIGN_IN_CLASS->$ON_ACTIVITY_RESULT(Landroid/app/Activity;II)V
                return-void
            """,
        )
    }
}

internal fun addTvGuestButton() {
    mutableClassDefBy(GUEST_BUTTON_CLASS)
        .replaceResourceIdStubs(ResourceType.STRING, mapOf("labelId" to "auth_credentialless_guest_button"))
    TvQrLoginOnCreateFingerprint.classDef.addKeyEventHandler(GUEST_BUTTON_CLASS, "Landroid/app/Activity;")
    TvQrLoginOnCreateFingerprint.method.apply {
        addInstruction(
            indexOfFirstInstructionReversedOrThrow(Opcode.RETURN_VOID),
            "invoke-static { p0 }, $GUEST_BUTTON_CLASS->attach(Landroid/app/Activity;)V",
        )
    }
}

internal fun showOnlyGuestButtonOnTvWelcomeScreen() {
    mutableClassDefBy(WELCOME_SCREEN_CLASS).replaceResourceIdStubs(
        ResourceType.ID,
        mapOf(
            "guestButtonId" to "sign_in_guest",
            "signInButtonId" to "sign_in",
            "noLogsButtonId" to "no_logs_button",
        ),
    )
    WelcomeScreenFingerprint.method.addInstruction(
        0,
        "invoke-static { p1 }, $WELCOME_SCREEN_CLASS->showOnlyGuestButton(Landroid/view/View;)V",
    )
}
