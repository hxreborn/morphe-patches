/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.showly.misc.analytics

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.analytics.BillingLoggerSendFingerprint
import app.morphe.patches.shared.misc.analytics.deactivateFirebaseAnalyticsPatch
import app.morphe.patches.shared.misc.analytics.disableAnalyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableCrashlyticsCollectionPatch
import app.morphe.patches.shared.misc.analytics.disableFirebaseSessionsPatch
import app.morphe.patches.shared.misc.analytics.putApplicationMetaData
import app.morphe.patches.shared.misc.extension.showlyAppliedPatchesExtensionPatch
import app.morphe.patches.shared.misc.extension.showlyNotificationsExtensionPatch
import app.morphe.patches.shared.misc.manifest.removeUsesPermissions
import app.morphe.patches.showly.misc.settings.markPatchApplied
import app.morphe.util.asSequence
import app.morphe.util.findElementByAttributeValueOrThrow
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element

private val removedPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.CHANGE_NETWORK_STATE",
)

private val pinnedRemoteConfigDefaults = mapOf(
    "trakt_vip_login_enabled" to "true",
    "in_app_review_type" to "count",
)

private const val NEWS_SUBSCRIPTION = "Lapp/hxreborn/extension/showly/notifications/NewsSubscription;"

private const val QONVERSION_ERROR = "${QONVERSION_PACKAGE}dto/QonversionError;"
private const val QONVERSION_ERROR_CODE = "${QONVERSION_PACKAGE}dto/QonversionErrorCode;"
private const val QONVERSION_LAUNCH_CALLBACK = "${QONVERSION_PACKAGE}listeners/QonversionLaunchCallback;"
private const val QONVERSION_REQUEST_TRIGGER = "${QONVERSION_INTERNAL_PACKAGE}api/RequestTrigger;"

private fun Document.hideElementWithId(id: String) =
    getElementsByTagName("*").findElementByAttributeValueOrThrow("android:id", "@id/$id")
        .setAttribute("android:visibility", "gone")

private fun Document.setRemoteConfigDefault(key: String, value: String) {
    val entry = getElementsByTagName("entry").asSequence().filterIsInstance<Element>().single {
        it.getElementsByTagName("key").item(0).textContent == key
    }
    entry.getElementsByTagName("value").item(0).textContent = value
}

private fun MutableMethod.failStartRequestWithoutPurchases() = addInstructionsWithLabels(
    0,
    """
        invoke-virtual { p1 }, $QONVERSION_INIT_REQUEST->getRequestTrigger()$QONVERSION_REQUEST_TRIGGER
        move-result-object t0
        sget-object t1, $QONVERSION_REQUEST_TRIGGER->Init:$QONVERSION_REQUEST_TRIGGER
        if-ne t0, t1, :send
        invoke-virtual { p1 }, $QONVERSION_INIT_REQUEST->getPurchases()Ljava/util/List;
        move-result-object t0
        if-eqz t0, :no_purchases
        invoke-interface { t0 }, Ljava/util/List;->isEmpty()Z
        move-result t0
        if-eqz t0, :send
        :no_purchases
        iget-object t0, p0, $QONVERSION_PRODUCT_CENTER->entitlementCallbacks:Ljava/util/List;
        invoke-interface { t0 }, Ljava/util/List;->isEmpty()Z
        move-result t0
        if-eqz t0, :send
        iget-object t0, p0, $QONVERSION_PRODUCT_CENTER->productsCallbacks:Ljava/util/List;
        invoke-interface { t0 }, Ljava/util/List;->isEmpty()Z
        move-result t0
        if-eqz t0, :send
        invoke-virtual { p1 }, $QONVERSION_INIT_REQUEST->getCallback()$QONVERSION_LAUNCH_CALLBACK
        move-result-object t0
        if-eqz t0, :send
        new-instance t1, $QONVERSION_ERROR
        sget-object t2, $QONVERSION_ERROR_CODE->LaunchError:$QONVERSION_ERROR_CODE
        const-string t3, ""
        const/4 t4, 0x0
        invoke-direct { t1, t2, t3, t4 }, $QONVERSION_ERROR-><init>(${QONVERSION_ERROR_CODE}Ljava/lang/String;Ljava/lang/Integer;)V
        invoke-interface { t0, t1 }, $QONVERSION_LAUNCH_CALLBACK->onError($QONVERSION_ERROR)V
        return-void
    """,
    ExternalLabel("send", getInstruction(0)),
)

private fun MutableMethod.launchBeforeFirstEntitlementCheck() = addInstructionsWithLabels(
    0,
    """
        iget-object t0, p0, $QONVERSION_PRODUCT_CENTER->launchError:$QONVERSION_ERROR
        if-eqz t0, :answer
        invoke-virtual { t0 }, $QONVERSION_ERROR->getCode()$QONVERSION_ERROR_CODE
        move-result-object t0
        sget-object t1, $QONVERSION_ERROR_CODE->LaunchError:$QONVERSION_ERROR_CODE
        if-ne t0, t1, :answer
        iget-object t0, p0, $QONVERSION_PRODUCT_CENTER->entitlementCallbacks:Ljava/util/List;
        invoke-interface { t0, p1 }, Ljava/util/List;->add(Ljava/lang/Object;)Z
        sget-object t0, $QONVERSION_REQUEST_TRIGGER->ActualizePermissions:$QONVERSION_REQUEST_TRIGGER
        const/4 t1, 0x0
        invoke-virtual { p0, t0, t1 }, $QONVERSION_PRODUCT_CENTER->launch($QONVERSION_REQUEST_TRIGGER$QONVERSION_LAUNCH_CALLBACK)V
        return-void
    """,
    ExternalLabel("answer", getInstruction(0)),
)

private fun Match.replaceTopicOperations() {
    val (operationRead, topicRead, _, _, unsubscribeRequest) = instructionMatches
    val operation = method.getInstruction<TwoRegisterInstruction>(operationRead.index).registerA
    val topic = method.getInstruction<TwoRegisterInstruction>(topicRead.index).registerA
    val contextField = classDef.fields.single { it.type == "Landroid/content/Context;" }

    method.addInstruction(
        unsubscribeRequest.index + 1,
        "invoke-static { v$topic }, $NEWS_SUBSCRIPTION->saveUnsubscribed(Ljava/lang/String;)V",
    )
    method.addInstructions(
        topicRead.index + 1,
        """
            invoke-static { v$topic }, $NEWS_SUBSCRIPTION->operationFor(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$operation
        """,
    )
    method.addInstructions(
        0,
        """
            iget-object t0, p0, $contextField
            invoke-static { t0 }, $NEWS_SUBSCRIPTION->setContext(Landroid/content/Context;)V
        """,
    )
}

@Suppress("unused")
val disableAnalyticsPatch: Patch = patch(
    name = "Disable analytics",
    description = "Stops analytics, crash reports, Firebase Remote Config, Play Store update checks and the " +
        "developer's news notifications. Purchases still connect to Qonversion, without the device ID. " +
        "Removes the Privacy switches from Settings.",
) {
    compatibleWith(AppCompatibilities.SHOWLY)
    dependsOn(
        showlyAppliedPatchesExtensionPatch,
        showlyNotificationsExtensionPatch,
        disableAnalyticsCollectionPatch,
        deactivateFirebaseAnalyticsPatch,
        disableCrashlyticsCollectionPatch,
        disableFirebaseSessionsPatch,
    )

    execute {
        markPatchApplied("disableAnalytics", disableAnalyticsPatch)
        CrashlyticsCollectionEnabledFingerprint.method.returnEarly(false)
        QonversionCrashReporterFingerprint.method.returnEarly()
        QonversionFacebookAttributionFingerprint.method.returnEarly()
        QonversionKidsModeFingerprint.method.returnEarly(true)
        BillingLoggerSendFingerprint.method.returnEarly()
        InAppUpdateCreateFingerprint.method.returnEarly()
        InAppUpdateDestroyFingerprint.method.returnEarly()
        NetworkStatusStartFingerprint.match().apply { method.removeInstruction(instructionMatches.single().index) }

        QonversionDeviceIdFingerprint.method.returnEarly("")
        QonversionCarrierFingerprint.method.returnEarly("")
        QonversionStartRequestFingerprint.method.failStartRequestWithoutPurchases()
        QonversionEntitlementCheckFingerprint.method.launchBeforeFirstEntitlementCheck()

        RemoteConfigFetchFingerprint.match().apply {
            val (_, _, cacheAgeBranch) = instructionMatches
            method.removeInstruction(cacheAgeBranch.index)
        }
        document("res/xml/remote_config_defaults.xml").use { defaults ->
            pinnedRemoteConfigDefaults.forEach { (key, value) -> defaults.setRemoteConfigDefault(key, value) }
        }

        MessagingTopicOperationFingerprint.match().replaceTopicOperations()

        document("res/layout/fragment_settings_privacy.xml").use { it.hideElementWithId("settingsContent") }
        document("res/layout/view_settings_filters.xml").use { it.hideElementWithId("privacyChip") }

        document("AndroidManifest.xml").use {
            it.removeUsesPermissions(removedPermissions)
            it.putApplicationMetaData("firebase_messaging_auto_init_enabled", "false")
        }
    }
}
