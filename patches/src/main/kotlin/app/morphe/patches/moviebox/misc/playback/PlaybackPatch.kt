/*
 * Copyright (C) 2026 rushiranpise
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from rushiranpise/morphe-patches:
 * https://github.com/rushiranpise/morphe-patches/commit/636876589815a96ed23979b3a329f5b7826032af
 * Commit 636876589815a96ed23979b3a329f5b7826032af (2026-09-06),
 * patches/src/main/kotlin/app/template/patches/moviebox/phone/MovieBoxPhonePatch.kt
 */
package app.morphe.patches.moviebox.misc.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.moviebox.shared.MOVIEBOX_4_0_03
import app.morphe.patches.moviebox.shared.forPatchedVersion
import app.morphe.patches.shared.misc.ijiami.editIjiamiPayload
import app.morphe.patches.shared.misc.ijiami.ijiamiPatch
import app.morphe.patches.shared.misc.ijiami.installAppHook
import app.morphe.util.inputStreamFromBundledResource

private const val APP_HOOK_CLASS = "hx.AppPatch"
private const val HOST_CONFIG_ASSET = "assets/hx_host_config"

private const val LIFE_STATUS_INTERCEPTOR = "Lcom/transsion/baselib/net/AppLifeStatusInterceptor;"
private const val TINKER_INTERNALS = "Lcom/tencent/tinker/loader/shareutil/ShareTinkerInternals;"

private const val PLAY_MODE_IS_STREAM = "b"

private val WARNING_DIALOG_HANDLERS = listOf("i", "j")
private const val BACKGROUND_REQUEST_FREEZE = "n"

private const val NO_SIM = ""

private const val GATEWAY_DEVICE_UTILS = "Lcom/transsion/api/gateway/utils/DeviceUtils;"
private const val DEVICE_INFO_SIM_OPERATOR = "f"
private const val DEVICE_IDENTITY_SIM_OPERATOR = "o"

private class PlaybackNames(
    val playMode: String,
    val deviceInfo: String,
    val deviceIdentity: String,
    val networkManager: String,
    val sharedHeaders: String,
    val buildTagFormat: String,
    val loginProvider: String,
    val currentUser: String,
    val saveUser: String,
    val acceptResponse: String,
)

private val PLAYBACK_NAMES = mapOf(
    MOVIEBOX_4_0_03 to PlaybackNames(
        playMode = "Lkk/s;",
        deviceInfo = "Lcom/transsion/core/deviceinfo/DeviceInfo;",
        deviceIdentity = "Loh/b;",
        networkManager = "fh.c",
        sharedHeaders = "eh.b",
        buildTagFormat = "MICROS_WITH_NONCE",
        loginProvider = "com.transsnet.login.t",
        currentUser = "i",
        saveUser = "c",
        acceptResponse = "h",
    ),
)

internal val playbackPatch = patch {
    dependsOn(ijiamiPatch)

    execute {
        val names = PLAYBACK_NAMES.forPatchedVersion()
        resourceFile(HOST_CONFIG_ASSET, copy = false).writeText(
            "network_manager=${names.networkManager}\nshared_headers=${names.sharedHeaders}\n" +
                "build_tag_format=${names.buildTagFormat}\nlogin_provider=${names.loginProvider}\n" +
                "login_current_user=${names.currentUser}\nlogin_save_user=${names.saveUser}\n" +
                "login_accept_response=${names.acceptResponse}\n",
        )

        val hook = inputStreamFromBundledResource("moviebox", "dashhook.dex")
            ?: throw PatchException("Missing bundled resource: moviebox/dashhook.dex")
        installAppHook(hook.use { it.readBytes() }, APP_HOOK_CLASS)

        editIjiamiPayload {
            method(names.playMode, PLAY_MODE_IS_STREAM).returnEarly(true)

            listOf(
                GATEWAY_DEVICE_UTILS to "getSimOperator",
                names.deviceInfo to DEVICE_INFO_SIM_OPERATOR,
                names.deviceIdentity to DEVICE_IDENTITY_SIM_OPERATOR,
            ).forEach { (holder, name) -> method(holder, name).returnString(NO_SIM) }

            val loginProvider = "L${names.loginProvider.replace('.', '/')};"
            listOf(names.currentUser, names.saveUser, names.acceptResponse).forEach { methods(loginProvider, it) }

            WARNING_DIALOG_HANDLERS.forEach { method(LIFE_STATUS_INTERCEPTOR, it).returnEarly() }
            method(LIFE_STATUS_INTERCEPTOR, BACKGROUND_REQUEST_FREEZE).returnEarly(false)

            method(TINKER_INTERNALS, "isTinkerEnabled").returnEarly(false)
        }
    }
}
