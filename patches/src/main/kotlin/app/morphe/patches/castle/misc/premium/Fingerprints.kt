/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.castle.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patches.castle.shared.BeanFingerprint
import app.morphe.patches.castle.shared.BeanGetterFingerprint

internal object UserFingerprint : BeanFingerprint("User(gender=")

internal object VipInfosFingerprint : BeanGetterFingerprint(UserFingerprint, "vipInfos")

internal object VideoFingerprint : BeanFingerprint("VideoBean(expireTime=")

internal object IsPreviewFingerprint : BeanGetterFingerprint(VideoFingerprint, "isPreview", "Ljava/lang/Boolean;")

internal object VideoBodyFingerprint : BeanFingerprint("VideoBody(episodeId=")

internal object DeviceGuidFingerprint : Fingerprint(
    parameters = listOf(),
    returnType = STRING_CLASS,
    strings = listOf(GUID_GETTER_LOG),
)

internal object ResponseDecryptFingerprint : Fingerprint(
    custom = { method, _ -> method.parameterTypes.firstOrNull() == CHAIN_CLASS },
    strings = listOf(RESPONSE_DECRYPT_LOG),
)

internal object RequestSigningFingerprint : Fingerprint(
    custom = { method, _ -> method.parameterTypes.firstOrNull() == CHAIN_CLASS },
    strings = listOf(REQUEST_SIGNING_LOG),
)

internal object RechargeCountdownFingerprint : Fingerprint(strings = listOf(RECHARGE_COUNTDOWN_COLOR))

internal object PlaylistParserFingerprint : Fingerprint(
    custom = { method, _ -> method.parameterTypes.firstOrNull() == "Landroid/net/Uri;" },
    strings = listOf(PLAYLIST_HEADER_ERROR),
)
