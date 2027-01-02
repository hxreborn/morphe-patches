/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pairip

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities

val removePairipProtectionPatch: Patch = patch {
    compatibleWith(
        AppCompatibilities.AIR_EXPLORER,
        AppCompatibilities.ALBO,
        AppCompatibilities.ALOA,
        AppCompatibilities.ANYTRACKER,
        AppCompatibilities.ARDUINODROID,
        AppCompatibilities.AT_THEME_STUDIO,
        AppCompatibilities.AUDIOBOOK_UNLIMITED,
        AppCompatibilities.AUDIOLAB,
        AppCompatibilities.BANGLA_CALENDAR,
        AppCompatibilities.BEHISABI,
        AppCompatibilities.BIOBIRD,
        AppCompatibilities.BITTORRENT,
        AppCompatibilities.BLOCKIT,
        AppCompatibilities.BLURWALL,
        AppCompatibilities.BUDS,
        AppCompatibilities.CATZY,
        AppCompatibilities.CHESS_SCANNER,
        *AppCompatibilities.PEPPER_APPS,
        AppCompatibilities.CITRA,
        AppCompatibilities.CLINK,
        AppCompatibilities.CODDY,
        AppCompatibilities.CONNECTED2,
        AppCompatibilities.DATALAKE,
        AppCompatibilities.DEEPSEEK,
        AppCompatibilities.DEEPSEEK_ANY_VERSION,
        AppCompatibilities.DSEEK,
        AppCompatibilities.DSEEK_ANY_VERSION,
        AppCompatibilities.DEPTHPIX,
        AppCompatibilities.DOKUEN_JAPANESE_READER,
        AppCompatibilities.ECHO_EQUALIZER,
        AppCompatibilities.ECHOGRAM,
        AppCompatibilities.EXIFTOOL,
        AppCompatibilities.FILMISH,
        AppCompatibilities.FLIPACLIP,
        AppCompatibilities.FLIGHTS25,
        AppCompatibilities.FPS_OVERLAY,
        AppCompatibilities.GLASS_WIDGETS,
        AppCompatibilities.GLASSIFY,
        AppCompatibilities.GRAMMARLY,
        AppCompatibilities.HABITIFY,
        AppCompatibilities.HINDU_CALENDAR,
        AppCompatibilities.HOURLY_CHIME,
        AppCompatibilities.INFINITE_PAINTER,
        AppCompatibilities.INK_CRAFT,
        AppCompatibilities.INTERNET_SPEED_METER_LITE,
        AppCompatibilities.IOTOTOY,
        AppCompatibilities.JUJO,
        AppCompatibilities.KEEPA,
        AppCompatibilities.KWGT,
        AppCompatibilities.LAGGUY_WALLPAPERS,
        AppCompatibilities.LED_BLINKER,
        AppCompatibilities.LINGODEER,
        AppCompatibilities.LUMO,
        AppCompatibilities.MANGATIME,
        AppCompatibilities.MEDICNEET,
        AppCompatibilities.MOTU,
        AppCompatibilities.MUSICOLET,
        AppCompatibilities.MUSICOLET_CAST_PLUGIN,
        AppCompatibilities.MUVIZ_WIDGETS,
        AppCompatibilities.MYMOVESET,
        AppCompatibilities.MYSCRIPT_NOTES,
        AppCompatibilities.NEETPREP,
        AppCompatibilities.NETWORK_MANAGER,
        AppCompatibilities.NOTEIN,
        AppCompatibilities.ONE_SEC,
        AppCompatibilities.OPAL,
        AppCompatibilities.OVERPEAK,
        AppCompatibilities.PEPPEDIA,
        AppCompatibilities.POE,
        AppCompatibilities.PRAYER_TIMES,
        AppCompatibilities.PRAYER_TIMES_WEAR,
        AppCompatibilities.PRECISEQ,
        AppCompatibilities.PUNTO,
        AppCompatibilities.QURANIFY,
        AppCompatibilities.RATEGLANCE,
        AppCompatibilities.RDIO_SCANNER,
        AppCompatibilities.RPG_COMPANION,
        AppCompatibilities.RUBBER_BANDS,
        AppCompatibilities.SHOTSY,
        AppCompatibilities.SIRO,
        AppCompatibilities.STORYWISE,
        AppCompatibilities.TUNNELDOOM_VPN,
        AppCompatibilities.ULTIMATE_GUITAR,
        AppCompatibilities.USA_VPN,
        AppCompatibilities.UTORRENT,
        AppCompatibilities.VLLO,
        AppCompatibilities.VPN_INDIA,
        AppCompatibilities.WALP,
        AppCompatibilities.WORD_FINDER,
        AppCompatibilities.WRITE_IT,
        AppCompatibilities.YUKA,
        AppCompatibilities.ZERO_CLEANER,
    )

    execute {
        if (classDefByOrNull(LICENSE_CLIENT_CLASS) != null) {
            InitializeLicenseCheckFingerprint.matchSingle().method.returnEarly()
        } else {
            ObfuscatedCheckLicenseFingerprint.methodOrNull?.returnEarly()
        }
    }
}
