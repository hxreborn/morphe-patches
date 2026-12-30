/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.imo.misc.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue

private const val FULL_AVATAR_KEY = "allow_show_full_icon_in_profile"

internal val avatarPrivacyKeys = listOf(FULL_AVATAR_KEY, "icon_visible_allowed")

internal val jsonFlagRead = methodCall(
    returnType = "Z",
    parameters = listOf("Lorg/json/JSONObject;", "Ljava/lang/String;", "Ljava/lang/Boolean;"),
)

private fun jsonFlagReadFilters(key: String) = listOf(
    string(key),
    jsonFlagRead,
    opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
)

internal object ProfileAvatarFlagsFingerprint : Fingerprint(
    filters = avatarPrivacyKeys.flatMap(::jsonFlagReadFilters),
    strings = listOf("privacy_profile"),
)

internal object VoiceRoomFullAvatarFingerprint : Fingerprint(
    definingClass = "Lcom/imo/android/imoim/clubhouse/profile/data/RevenueUserProfile;",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList(),
    custom = { method, classDef ->
        val flagField = classDef.fields.firstOrNull { field ->
            field.annotations.any { annotation ->
                annotation.elements.any { (it.value as? StringEncodedValue)?.value == FULL_AVATAR_KEY }
            }
        }
        flagField != null && method.implementation?.instructions?.any { instruction ->
            instruction.getReference<FieldReference>()?.name == flagField.name
        } == true
    },
)

private const val CHAT_IDENTITY = "Lcom/imo/android/imoim/im/domain/ChatIdentity"

private const val IMO_SETTINGS_DELEGATE = "Lcom/imo/android/imoim/setting/IMOSettingsDelegate;"

private const val PROTECTION_FLAG_READ_DISTANCE = 20

internal object ProtectedMessageFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = CHAT_IDENTITY, returnType = "Z", parameters = listOf("Ljava/lang/String;")),
        fieldAccess(type = "Z", opcode = Opcode.SGET_BOOLEAN, location = MatchAfterWithin(PROTECTION_FLAG_READ_DISTANCE)),
    ),
)

internal fun copyAvailabilityFingerprint(copyDisabledConstant: FieldReference) = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/LinkedHashSet;"),
    filters = listOf(
        methodCall(returnType = "Z", parameters = listOf("L")),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(copyDisabledConstant, Opcode.SGET_OBJECT),
    ),
)

private val privacyChatSettingRead = methodCall(
    definingClass = IMO_SETTINGS_DELEGATE,
    name = "enableSecretPrivacyChat",
    returnType = "Z",
)

private val privacyChatSettingResult = listOf(
    privacyChatSettingRead,
    opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
)

internal fun privacyChatSettingReadFingerprint(definingClass: String) = Fingerprint(
    definingClass = definingClass,
    filters = listOf(privacyChatSettingRead),
)

internal object MediaViewerConfigFingerprint : Fingerprint(
    returnType = "Lcom/imo/android/media/viewer/data/MediaViewerFeatureConfig;",
    parameters = emptyList(),
    filters = privacyChatSettingResult,
)

private const val PRIVACY_CHECK_DISTANCE = 10

internal object FilePrivacyCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        privacyChatSettingRead,
        methodCall(
            returnType = "Z",
            parameters = listOf("L"),
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterWithin(PRIVACY_CHECK_DISTANCE),
        ),
    ),
)

internal fun privacyMessageCheckFingerprint(privacyMessageCheck: MethodReference) = Fingerprint(
    filters = privacyChatSettingResult +
        methodCall(privacyMessageCheck, MatchAfterWithin(PRIVACY_CHECK_DISTANCE)),
)

internal object VideoPrivacyCheckFingerprint : Fingerprint(
    filters = privacyChatSettingResult + methodCall(
        definingClass = "Lcom/imo/android/imoim/activities/video/data/IVideoPostTypeParam;",
        returnType = "Z",
        parameters = emptyList(),
        location = MatchAfterWithin(PRIVACY_CHECK_DISTANCE),
    ),
)

private const val FLAG_BRANCH_DISTANCE = 4
private const val SECRET_CHAT_CHECK_DISTANCE = 6

internal object NotificationPrivacyCheckFingerprint : Fingerprint(
    filters = listOf(
        methodCall(returnType = "Z", parameters = emptyList()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterWithin(FLAG_BRANCH_DISTANCE)),
        methodCall(
            returnType = "Z",
            parameters = emptyList(),
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.IF_EQZ, MatchAfterImmediately()),
        fieldAccess(type = "$CHAT_IDENTITY;", opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            definingClass = CHAT_IDENTITY,
            returnType = "Z",
            parameters = listOf("Ljava/lang/String;"),
            location = MatchAfterWithin(SECRET_CHAT_CHECK_DISTANCE),
        ),
    ),
)
