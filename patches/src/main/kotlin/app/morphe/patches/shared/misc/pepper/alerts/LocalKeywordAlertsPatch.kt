/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.pepper.alerts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.pepperLocalAlertsExtensionPatch
import app.morphe.patches.shared.misc.pepper.field
import app.morphe.patches.shared.misc.pepper.privacy.PepperApplicationOnCreateFingerprint
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.patches.shared.misc.smali.addStaticMethod
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val LOCAL_ALERTS = "Lapp/hxreborn/extension/pepper/alerts/LocalAlerts;"
private const val SCREEN_STYLE = "Lapp/hxreborn/extension/pepper/alerts/AlertsScreenStyle;"
private const val ALERT_JOB_SERVICE = "app.hxreborn.extension.pepper.alerts.AlertJobService"
private const val ALERTS_ACTIVITY = "app.hxreborn.extension.pepper.alerts.LocalAlertsActivity"
private const val KEYWORD_PAYLOAD = "Lcom/pepper/presentation/keywordalert/onboarding/KeywordAlertSubscriptionPayload\$Keyword;"
private const val CARD_PAYLOAD = "Lcom/pepper/presentation/thread/KeywordAlertSubscriptionPayload\$Card;"
private const val EMPTY_SEARCH_PAYLOAD = "Lcom/pepper/presentation/thread/KeywordAlertSubscriptionPayload\$EmptySearchResult;"
private const val STRING = "Ljava/lang/String;"

private val registerComponentsPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(
                document.createElement("service").apply {
                    setAttribute("android:name", ALERT_JOB_SERVICE)
                    setAttribute("android:exported", "false")
                    setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
                },
            )
            application.appendChild(
                document.createElement("activity").apply {
                    setAttribute("android:name", ALERTS_ACTIVITY)
                    setAttribute("android:exported", "false")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault.DayNight")
                },
            )
        }
    }
}

@Suppress("unused")
val localKeywordAlertsPatch: Patch = patch(
    name = "Local keyword alerts",
    description = "Saves keyword alerts on the device while signed out, notifies you about new matching deals " +
        "and lists them in the main screen menu. " +
        "Requires a standard install.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch)
    availability(requireStandardInstall)

    dependsOn(pepperLocalAlertsExtensionPatch, registerComponentsPatch)

    execute {
        hookGuestRegistrationPrompt()
        hookMainMenu()
        hookOAuthConsumer()
        hookCloudflareSecret()
        resolveHostValues()
        resolveScreenStyle()

        PepperApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $LOCAL_ALERTS->initialize(Landroid/app/Application;)V",
        )
        markPatchApplied("localKeywordAlerts", localKeywordAlertsPatch)
    }
}

private fun hookGuestRegistrationPrompt() {
    val (prompt, _) = GuestRegistrationPromptFingerprint.method.addFreeRegisters(2)
    prompt.addInstructionsWithLabels(
        0,
        """
            move-object/from16 v1, p5
            instance-of v0, v1, $CARD_PAYLOAD
            if-eqz v0, :plain
            const/4 v0, 0x2
            goto :decide
            :plain
            instance-of v0, v1, $KEYWORD_PAYLOAD
            if-nez v0, :plain_kind
            instance-of v0, v1, $EMPTY_SEARCH_PAYLOAD
            if-eqz v0, :unknown
            :plain_kind
            const/4 v0, 0x1
            goto :decide
            :unknown
            const/4 v0, 0x0
            :decide
            invoke-static { v1, v0 }, $LOCAL_ALERTS->handleSignInPrompt(Landroid/os/Parcelable;I)Z
            move-result v0
            if-eqz v0, :stock
            return-void
        """,
        ExternalLabel("stock", prompt.getInstruction(0)),
    )
}

private fun hookMainMenu() {
    MainActivityPrepareMenuFingerprint.method.addInstructions(
        0,
        "invoke-static { p1 }, $LOCAL_ALERTS->addMenuItem(Landroid/view/Menu;)V",
    )
    val (selection, _) = MainActivityMenuSelectionFingerprint.method.addFreeRegisters(1)
    selection.addInstructionsWithLabels(
        0,
        """
            invoke-static { p0, p1 }, $LOCAL_ALERTS->openFromMenu(Landroid/app/Activity;Landroid/view/MenuItem;)Z
            move-result v0
            if-eqz v0, :stock
            return v0
        """,
        ExternalLabel("stock", selection.getInstruction(0)),
    )
}

private fun hookOAuthConsumer() {
    val signer = OAuthSigningFingerprint.match().classDef
    val constructor = mutableClassDefBy(signer.type).methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING, STRING)
    } ?: throw PatchException("Expected one (String, String) constructor in ${signer.type}")
    constructor.addInstructions(
        0,
        "invoke-static { p1, p2 }, $LOCAL_ALERTS->rememberConsumer(Ljava/lang/String;Ljava/lang/String;)V",
    )
}

private fun hookCloudflareSecret() {
    val interceptor = CloudflareHeaderConstructorFingerprint.match()
    val interceptorClass = mutableClassDefBy(interceptor.classDef.type)
    val secretReader = interceptorClass.methods.single(Method::isNativeStringGetter)
    val constructor = interceptor.method
    val booleanStores = constructor.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.IPUT_BOOLEAN }
    if (booleanStores.size != 1) {
        throw PatchException("Expected one boolean store in ${interceptor.classDef.type} constructor, found ${booleanStores.size}")
    }
    val loadedStoreIndex = booleanStores.single().index
    val loadedStore = constructor.getInstruction<TwoRegisterInstruction>(loadedStoreIndex)
    val rememberSecret = interceptorClass.addStaticMethod(
        name = "hxRememberSecret",
        parameters = listOf(interceptorClass.type),
        returnType = "V",
        registers = 2,
        smali = """
            iget-boolean v0, p0, ${descriptor(loadedStore.field)}
            if-eqz v0, :done
            invoke-virtual { p0 }, ${descriptor(secretReader)}
            move-result-object v0
            invoke-static { v0 }, $LOCAL_ALERTS->rememberCloudflareSecret(Ljava/lang/String;)V
            :done
            return-void
        """,
    )
    constructor.addInstructions(
        loadedStoreIndex + 1,
        "invoke-static/range { v${loadedStore.registerB} .. v${loadedStore.registerB} }, $rememberSecret",
    )
}

private fun resolveHostValues() {
    KeywordAlertChannelFingerprint.match()
    AlertsDatabaseNameFingerprint.matchAll()
    UserDatabaseNameFingerprint.matchAll()
    val extension = mutableClassDefBy(LOCAL_ALERTS)
    extension.replaceResourceIdStubs(
        ResourceType.STRING,
        mapOf(
            "domainResourceId" to "domain_full_name",
            "channelNameResourceId" to "notification_channel_keyword_alert_name",
            "channelDescriptionResourceId" to "notification_channel_keyword_alert_description",
        ),
    )
    extension.replaceResourceIdStubs(
        ResourceType.DRAWABLE,
        mapOf("smallIconResourceId" to "ic_android_notification_small"),
    )
    extension.replaceStub(
        "keywordAlertChannelId",
        1,
        """
            const-string v0, "$KEYWORD_ALERT_CHANNEL_ID"
            return-object v0
        """,
    )
    val mutation = KeywordAlertMutationFingerprint.instructionMatches.first().instruction
        .getReference<StringReference>()?.string
        ?: throw PatchException("Expected the keyword alert mutation document as a string literal")
    mapOf(
        "alertsDatabaseName" to ALERTS_DATABASE_NAME,
        "userDatabaseName" to USER_DATABASE_NAME,
        "keywordAlertMutation" to mutation,
    )
        .forEach { (stub, value) ->
            extension.replaceStub(
                stub,
                1,
                """
                    const-string v0, "${value.replace("\\", "\\\\").replace("\"", "\\\"")}"
                    return-object v0
                """,
            )
        }
}

private fun resolveScreenStyle() {
    val style = mutableClassDefBy(SCREEN_STYLE)
    style.replaceResourceIdStubs(
        ResourceType.COLOR,
        mapOf(
            "pageColorResourceId" to "bg_base_secondary",
            "cardColorResourceId" to "bg_neutral_primary",
            "strokeColorResourceId" to "border_neutral_primary",
            "primaryTextColorResourceId" to "text_neutral_primary",
            "secondaryTextColorResourceId" to "text_neutral_secondary",
            "iconColorResourceId" to "graphic_neutral_secondary",
            "negativeColorResourceId" to "graphic_status_negative",
            "accentColorResourceId" to "static_bg_accent_brand_primary",
            "onAccentColorResourceId" to "static_text_neutral_inverted_primary",
        ),
    )
    style.replaceResourceIdStubs(
        ResourceType.DRAWABLE,
        mapOf(
            "backIconResourceId" to "ic_arrow_back_black_24",
            "deleteIconResourceId" to "ic_delete_24dp",
            "addIconResourceId" to "ic_alarm_add",
            "emptyImageResourceId" to "keyword_alert_bell_non_tintable",
        ),
    )
    style.replaceResourceIdStubs(ResourceType.STRING, mapOf("navigateUpResourceId" to "abc_action_bar_up_description"))
}
