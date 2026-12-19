/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.viber.misc.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DATA_SDK_CONFIG_CLASS =
    "Lcom/viber/voip/core/cdranalytics/datasdk/config/DataSdkGbExperimentProvider\$SerializableModel;"

internal object TrackerStateRefreshFingerprint : Fingerprint(
    filters = listOf(
        literal(300L),
        methodCall(
            definingClass = "Ljava/util/concurrent/ScheduledExecutorService;",
            name = "schedule",
        ),
        methodCall(
            definingClass = "Ljava/util/concurrent/atomic/AtomicReference;",
            name = "getAndSet",
        ),
    ),
)

internal object TrackerAllowedFingerprint : Fingerprint(
    classFingerprint = TrackerStateRefreshFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        methodCall(name = "isEnabled", returnType = "Z"),
        opcode(Opcode.XOR_INT_LIT8),
    ),
)

internal object TrackerRegistryFingerprint : Fingerprint(
    filters = listOf(string("There is no tracker for event: ")),
)

internal object TrackerConsentFingerprint : Fingerprint(
    classFingerprint = TrackerRegistryFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = listOf("Z"), returnType = "V"),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = listOf(), returnType = "Z"),
        methodCall(opcode = Opcode.INVOKE_INTERFACE, parameters = listOf("Z"), returnType = "V"),
    ),
)

internal object EventManifestFetchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/viber/voip/core/dataproducer/manifest/ManifestsHolderImpl;",
            name = "getMixpanelManifest",
        ),
    ),
)

internal object DataSdkOutputFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        checkCast(DATA_SDK_CONFIG_CLASS),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = DATA_SDK_CONFIG_CLASS,
            type = "Ljava/lang/Boolean;",
            location = MatchAfterImmediately(),
        ),
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = DATA_SDK_CONFIG_CLASS,
            type = "Ljava/lang/Boolean;",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object SnapKitInitFingerprint : Fingerprint(
    definingClass = "Lcom/snapchat/kit/sdk/SnapKitInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

internal object AudienceNetworkInitFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/internal/dynamicloading/DynamicLoaderFactory;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/facebook/ads/internal/settings/MultithreadedBundleWrapper;",
        "Lcom/facebook/ads/AudienceNetworkAds\$InitListener;",
        "Z",
    ),
)

internal object FirebaseSessionsEnabledFingerprint : Fingerprint(
    returnType = "Ljava/lang/Boolean;",
    filters = listOf(string("firebase_sessions_enabled")),
)

internal object CrashlyticsEnabledFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(string("firebase_crashlytics_collection_enabled manifest flag")),
)

internal object FirebaseMetadataFingerprint : Fingerprint(
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("Failed to load metadata: Metadata bundle is null")),
)

internal fun metadataFlagFingerprint(key: String, reader: MethodReference) = Fingerprint(
    filters = listOf(
        string(key),
        methodCall(reference = reader, location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    ),
)
