/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.terabox.misc.login

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.terabox.misc.driveimport.driveImportSignInPatch
import app.morphe.patches.terabox.misc.fix.signature.spoofSignaturePatch
import app.morphe.util.findElementByAttributeValueOrThrow
import app.morphe.util.findInstructionIndicesReversed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patches.shared.misc.extension.sharedNightModeExtensionPatch
import app.morphe.patches.shared.misc.extension.teraboxFixGoogleLoginExtensionPatch

private const val EXTENSION_CLASS = "Lapp/hxreborn/extension/terabox/login/GoogleLoginChromeClient;"

private const val WEB_LOGIN_PAGE_MODE = 0

private const val LOADING_INDICATOR_SIZE = "64.0dp"

private val loginLoadingIndicatorPatch = patch {
    execute {
        document("res/layout/activity_account_webview.xml").use { document ->
            document.getElementsByTagName("com.dubox.drive.ui.widget.DegradedPerformanceLottieView")
                .findElementByAttributeValueOrThrow("android:id", "@id/image_loading")
                .apply {
                    setAttribute("android:layout_width", LOADING_INDICATOR_SIZE)
                    setAttribute("android:layout_height", LOADING_INDICATOR_SIZE)
                    removeAttribute("android:paddingTop")
                    removeAttribute("android:paddingBottom")
                }
        }
    }
}

internal val webLoginPagePatch = patch {
    dependsOn(
        sharedNightModeExtensionPatch,
        teraboxFixGoogleLoginExtensionPatch,
        loginLoadingIndicatorPatch,
        spoofSignaturePatch,
        driveImportSignInPatch,
    )

    execute {
        NativeAccountPageFingerprint.method.returnEarly(false)
        if (packageMetadata.versionName != "4.31.0") {
            LoginPageModeFingerprint.method.returnEarly(WEB_LOGIN_PAGE_MODE)
        }
        mutableClassDefBy(EXTENSION_CLASS).replaceResourceIdStubs(
            ResourceType.ID,
            mapOf("backButtonId" to "left_button"),
        )
        OfflinePackageManifestFingerprint.method.returnEarly(null)

        WebViewSetupFingerprint.method.apply {
            addInstructions(
                0,
                """
                    const/4 t0, 0x1
                    invoke-virtual { p1 }, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
                    move-result-object t1
                    invoke-virtual { t1, t0 }, Landroid/webkit/WebSettings;->setSupportMultipleWindows(Z)V
                    invoke-virtual { t1, t0 }, Landroid/webkit/WebSettings;->setJavaScriptCanOpenWindowsAutomatically(Z)V
                    invoke-static { }, Landroid/webkit/CookieManager;->getInstance()Landroid/webkit/CookieManager;
                    move-result-object t1
                    invoke-virtual { t1, p1, t0 }, Landroid/webkit/CookieManager;->setAcceptThirdPartyCookies(Landroid/webkit/WebView;Z)V
                """,
            )
        }

        WebViewUserAgentFingerprint.method.apply {
            findInstructionIndicesReversed {
                opcode == Opcode.INVOKE_VIRTUAL && getReference<MethodReference>()?.name == "setUserAgentString"
            }.forEach { index ->
                val instruction = getInstruction<FiveRegisterInstruction>(index)

                replaceInstruction(
                    index,
                    "invoke-static { v${instruction.registerC}, v${instruction.registerD} }, " +
                        "$EXTENSION_CLASS->setBrowserUserAgent(" +
                        "Landroid/webkit/WebSettings;Ljava/lang/String;)V",
                )
            }
        }

        WebChromeClientFingerprint.match().classDef.setSuperClass(EXTENSION_CLASS)
        WebChromePromptFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p5 }, $EXTENSION_CLASS->onLoginPrompt(Landroid/webkit/WebView;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Landroid/webkit/JsPromptResult;)Z
                    move-result t0
                    if-eqz t0, :original
                    return t0
                    :original
                    nop
                """,
            )
        }
    }
}
