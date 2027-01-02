/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

@Suppress("MemberVisibilityCanBePrivate")
internal object AppCompatibilities {
    val ACALENDAR = Compatibility(
        name = "aCalendar",
        packageName = "org.withouthat.acalendar",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0277BD,
        signatures = setOf(
            "6e3434746912534281a97d9db0c05d02b7c87b9c4486aa534658bd42fda43a1d",
        ),
        targets = listOf(
            AppTarget(version = "2.9.6", versionCode = 2009600, minSdk = 21),
            AppTarget(version = "2.9.8", versionCode = 2009800, minSdk = 23),
        ),
    )

    val ACALENDAR_INEXACT_REMINDERS = Compatibility(
        name = ACALENDAR.name!!,
        packageName = ACALENDAR.packageName!!,
        apkFileType = ACALENDAR.apkFileType,
        appIconColor = ACALENDAR.appIconColor,
        signatures = ACALENDAR.signatures,
        targets = ACALENDAR.targets.filterNot { it.version == "2.9.8" },
    )

    val AFTERLIGHT = Compatibility(
        name = "Afterlight",
        packageName = "com.fueled.afterlight",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x090909,
        signatures = setOf(
            "5abcc6aa7f69add7685766b7e4bec6a8fc37d0b6bd7387c6d6ca4c2f8d6954ec",
        ),
        targets = listOf(AppTarget(version = "1.8", versionCode = 18000, minSdk = 29)),
    )

    val AIRBRUSH = Compatibility(
        name = "Airbrush",
        packageName = "com.magicv.airbrush",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFF5834,
        signatures = setOf(
            "fbf80b9d1e44cc257b3ff3e51abece20d911fe76c0210b21ff58602c734c0153",
        ),
        targets = listOf(
            AppTarget(version = "8.23.0", versionCode = 108230002, minSdk = 29),
            AppTarget(version = "8.24.0", versionCode = 108240000, minSdk = 29),
        ),
    )

    val AIR_EXPLORER = Compatibility(
        name = "Air Explorer",
        packageName = "com.mobile.airexplorer",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "8a2b0a2601662629983aa6562a8a4dac8ddfe0266885f61e9e4d99c07bdedec5",
        ),
        targets = listOf(
            AppTarget(version = "1.6.0", versionCode = 21, minSdk = 24),
            AppTarget(version = "1.6.1", versionCode = 22, minSdk = 24),
        ),
    )

    val ALBO = Compatibility(
        name = "Albo",
        packageName = "com.thesortdapp.sortd",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1E1E1E,
        signatures = setOf(
            "ae23b6062bfe3fea5e0372c58ee809e0ee3eb3b356350cfaa2734dd6742c15b9",
        ),
        targets = listOf(
            AppTarget(version = "1.28.2", versionCode = 1140, minSdk = 26),
            AppTarget(version = "1.29.1", versionCode = 1177, minSdk = 26),
        ),
    )

    val ALIEXPRESS = Compatibility(
        name = "AliExpress",
        packageName = "com.alibaba.aliexpresshd",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFF4747,
        signatures = setOf(
            "4fc3b267393ea2351c4716b37e6910517f197eb479bc43d9c9a5a46d49dd700e",
        ),
        targets = listOf(
            AppTarget(version = "8.182.2", versionCode = 80006015, minSdk = 21),
            AppTarget(version = "8.185.2", versionCode = 80006023, minSdk = 24),
        ),
    )

    val ALL_IN_ONE_CALCULATOR = Compatibility(
        name = "All-In-One Calculator",
        packageName = "all.in.one.calculator",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x455A64,
        signatures = setOf(
            "e84de8a3c91c9806d2eefe29e4caf433d2672dcdcc8def0c5d55e98da40138bd",
        ),
        targets = listOf(
            AppTarget(version = "3.4.0", versionCode = 340, minSdk = 24),
            AppTarget(version = "3.4.4", versionCode = 344, minSdk = 32),
        ),
    )

    val ALL_VIDEO_PLAYER = Compatibility(
        name = "All Video Player App",
        packageName = "com.allformatplayer.streamvideoplayer",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x0072FF,
        signatures = setOf(
            "567e9fdfe00635da716359222fee014a6a8621cf4b7fc08c579eaafba59bf690",
        ),
        targets = listOf(AppTarget(version = "1.4", versionCode = 14, minSdk = 26)),
    )

    val ALOA = Compatibility(
        name = "Aloa",
        packageName = "com.getaloa.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFAB2AA,
        signatures = setOf(
            "48e539b414808f7a13343b5e10310d268f63030ba3cd479db290048ca0a77e8f",
        ),
        targets = listOf(
            AppTarget(version = "1.3.7", versionCode = 35, minSdk = 24),
            AppTarget(version = "1.3.8", versionCode = 36, minSdk = 24),
        ),
    )

    val ALPINEQUEST = Compatibility(
        name = "AlpineQuest",
        packageName = "psyberia.alpinequest.free",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0057BD,
        signatures = setOf(
            "996376d9a3c60df13ac82f5477905b36b5870b5f29d3367323302dad3ad133e8",
        ),
        targets = listOf(
            AppTarget(version = "2.4.1", versionCode = 414, minSdk = 7),
            AppTarget(version = "2.4.1b", versionCode = 416, minSdk = 7),
        ),
    )

    val ANYTRACKER = Compatibility(
        name = "AnyTracker",
        packageName = "com.shervinkoushan.anyTracker",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0D4AD8,
        signatures = setOf(
            "5e95a289ea73c30af95199eed6d64a2abf0ffc59c578f7686f24c5ce902ea26c",
        ),
        targets = listOf(
            AppTarget(version = "7.5.6", versionCode = 388, minSdk = 24),
            AppTarget(version = "7.5.10", versionCode = 392, minSdk = 24),
        ),
    )

    val APK_EXTRACTOR = Compatibility(
        name = "APK Extractor & XAPK Installer",
        packageName = "com.sugarapps.apkextractor",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "2fdd4ebd6be15efbfd681b40abdfd46442b00cba090a43be191bb86f9a548182",
        ),
        targets = listOf(AppTarget(version = "6.3", versionCode = 22, minSdk = 23)),
    )

    val APNA_TUNNEL_LITE = Compatibility(
        name = "APNA Tunnel Lite",
        packageName = "com.apnatunnel.lite",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf(
            "81183630b83ec0f67515e2dcb0834d9f33b0ef0b4ad785b1b01d50f6fb683415",
        ),
        targets = listOf(AppTarget(version = "APNA", versionCode = 51, minSdk = 24)),
    )

    val ARC_PLAYER = Compatibility(
        name = "Arc Player",
        packageName = "com.videoplayer.arcplayer",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x528AEA,
        signatures = setOf(
            "51b6ef995b6ccd1a3fff12872d04fc7b69f01bf5ff523a3ea016c9beca1d70a3",
        ),
        targets = listOf(
            AppTarget(version = "1.5.1.147", versionCode = 147, minSdk = 29),
            AppTarget(version = "1.5.2.149", versionCode = 149, minSdk = 29),
        ),
    )

    val ARDUINODROID = Compatibility(
        name = "ArduinoDroid",
        packageName = "name.antonsmirnov.android.arduinodroid2",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x00979D,
        signatures = setOf(
            "9ac3cd0b6ca8b71164e555c4b9db580c0b16936de763445e2044b2fa8177e21d",
        ),
        targets = listOf(
            AppTarget(version = "9.8.0", versionCode = 9807, minSdk = 32),
            AppTarget(version = "9.9.2", versionCode = 9904, minSdk = 29),
        ),
    )

    val AT_THEME_STUDIO = Compatibility(
        name = "AT Theme Studio",
        packageName = "com.at.studio",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x7659F2,
        signatures = setOf(
            "f9151fa206dddd75b42e90ac9443556645cbea9024eae1bf1b5e3e82eeafab14",
        ),
        targets = listOf(
            AppTarget(version = "2.0.0", versionCode = 18, minSdk = 33),
            AppTarget(version = "2.1.0", versionCode = 20, minSdk = 33),
        ),
    )

    val ATHAN = Compatibility(
        name = "Athan",
        packageName = "com.athan",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x514EFF,
        signatures = setOf(
            "9028baa741e6a6b2833e33ccca4db8bf9b82340f6093642ef3f1d569c942ede4",
        ),
        targets = listOf(
            AppTarget(version = "11.0.8", versionCode = 2017033176, minSdk = 24),
            AppTarget(version = "11.0.9", versionCode = 2017033181, minSdk = 24),
        ),
    )

    val ATLOMAPS = Compatibility(
        name = "AtloMaps",
        packageName = "com.atlogis.atlomaps",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0683DF,
        signatures = setOf(
            "1baaafcba015bf426728f81f2aae050df2d20a567383d8f2a278561d531134b3",
        ),
        targets = listOf(
            AppTarget(version = "2.0.4", versionCode = 181, minSdk = 29),
            AppTarget(version = "2.1.0", versionCode = 184, minSdk = 26),
        ),
    )

    val ATVLAUNCHER = Compatibility(
        name = "ATV Launcher",
        packageName = "ca.dstudio.atvlauncher.pro",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A0FF,
        signatures = setOf(
            "a0021c6f1cdedaf6ff690caa0a2b4d8c83bd97eda89f32e9809af0d98cef88ae",
        ),
        targets = listOf(
            AppTarget(version = "0.1.43-sideload", versionCode = 30003536, minSdk = 23),
            AppTarget(version = "0.1.44-sideload", versionCode = 30004134, minSdk = 23),
        ),
    )

    val ATVTOOLS = Compatibility(
        name = "atvTools",
        packageName = "dev.vodik7.atvtools",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x2F2F2F,
        signatures = setOf(
            "27c97c3fe97f85b061ee5683cc95d4f024c35909a38d2f72965ecef2b013c672",
        ),
        targets = listOf(
            AppTarget(version = "1.3.2", versionCode = 49, minSdk = 26),
            AppTarget(version = "2.0.0", versionCode = 66, minSdk = 26),
        ),
    )

    val AUDIBLE = Compatibility(
        name = "Audible",
        packageName = "com.audible.application",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF8991C,
        signatures = setOf(
            "57901d5c9f6744f28636f98f68ae5a3248571c0ef610470c09b08b34b6b3a80f",
        ),
        targets = listOf(
            AppTarget(version = "26.49.03", versionCode = 2090264903, minSdk = 28),
            AppTarget(version = "26.51.02", versionCode = 2090265102, minSdk = 28),
        ),
    )

    val AUDIOBOOK_UNLIMITED = Compatibility(
        name = "Audiobook Unlimited for Kindle",
        packageName = "com.oneletters.audiobooksai",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x2890E9,
        signatures = setOf(
            "2c2c9d68b4564d29e20fea9a363b7597b15e246ddbc553f5353e07c2da956d0e",
        ),
        targets = listOf(AppTarget(version = "1.7.32", versionCode = 213, minSdk = 24)),
    )

    val AUDIOMACK = Compatibility(
        name = "Audiomack",
        packageName = "com.audiomack",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFFA200,
        signatures = setOf("3562a57fd9e67dc1ef9f3c35a2c5448069a1b4534b91a8c8f9fd8342fcc9fcd4"),
        targets = listOf(
            AppTarget(version = "8.13.0", versionCode = 34082, minSdk = 24),
            AppTarget(version = "8.14.0", versionCode = 34196, minSdk = 24),
        ),
    )

    val AUDIOLAB = Compatibility(
        name = "AudioLab",
        packageName = "com.hitrolab.audioeditor",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFA4C3F,
        signatures = setOf(
            "d441c034a8cd999a79ec5b09f0d03627d8689a53e0441a04aaa4a16315e5cec0",
        ),
        targets = listOf(AppTarget(version = "1.3.33", versionCode = 5163, minSdk = 26)),
    )

    val BANGLA_CALENDAR = Compatibility(
        name = "Bangla Calendar",
        packageName = "com.outscar.bd.bongcal",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x006A4E,
        signatures = setOf(
            "d06b27d0bbcec5f0a462796ae16688880cc5740ca33abc9a96f4aaaf107f2cad",
        ),
        targets = listOf(AppTarget(version = "3.0.01q", versionCode = 302400174, minSdk = 29)),
    )

    val BEHISABI = Compatibility(
        name = "BeHisabi",
        packageName = "com.neonbhoot.behisabi",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "57bdbb354fcd5a663e3a88de1f308eb086411d1b2be85af6c1be89be5eeeea0e",
        ),
        targets = listOf(
            AppTarget(version = "1.0.8", versionCode = 11, minSdk = 24),
            AppTarget(version = "1.0.9", versionCode = 12, minSdk = 24),
        ),
    )

    val BEREAL = Compatibility(
        name = "BeReal",
        packageName = "com.bereal.ft",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf(
            "2efdbd738f3fdae901ecb96ead2d7b9b1ee6d2ceab911bdf7b1a3df812f3cfc4",
        ),
        targets = listOf(
            AppTarget(version = "3.101.1", versionCode = 3606462, minSdk = 26),
            AppTarget(version = "3.105.1", versionCode = 3611068, minSdk = 26),
        ),
    )

    val BETTERSLEEP = Compatibility(
        name = "BetterSleep",
        packageName = "ipnossoft.rma.free",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1D204B,
        signatures = setOf(
            "22c4c3a7776a3b54b9380a6021fa86cea27fd6844792ea6c579ba9ad0d2dbd71",
        ),
        targets = listOf(AppTarget(version = "26.20", versionCode = 27237, minSdk = 26)),
    )

    val BRAIN_OUT = Compatibility(
        name = "Brain Out",
        packageName = "com.mind.quiz.brain.out",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "c0abc2f073e88566d4a6e2fb40640b5b62b4104b70b4fb1042d7370c43e1063b",
        ),
        targets = listOf(
            AppTarget(version = "3.5.3", versionCode = 3050301, minSdk = 23),
            AppTarget(version = "3.5.5", versionCode = 3050501, minSdk = 24),
        ),
    )

    val BIOBIRD = Compatibility(
        name = "Biobird Flashcards",
        packageName = "com.biobird.exvee",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x075948,
        signatures = setOf(
            "908874fc41478d0780790e5c8a178727f83b2182c147f20689a3d5404fd4ded0",
        ),
        targets = listOf(
            AppTarget(version = "3.0.0", versionCode = 41, minSdk = 24),
            AppTarget(version = "4.0.0", versionCode = 46, minSdk = 24),
        ),
    )

    val BITTORRENT = Compatibility(
        name = "BitTorrent",
        packageName = "com.bittorrent.client",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1C103E,
        signatures = setOf(
            "9f45df3b66b8cbba1edb84c8a87d6fbc9a8edd822fcc1b0fd4a8ab27fdd16a97",
        ),
        targets = listOf(AppTarget(version = "8.4.3", versionCode = 7735, minSdk = 24)),
    )

    val BIWENGER = Compatibility(
        name = "Biwenger",
        packageName = "com.biwenger.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xC80A00,
        signatures = setOf(
            "b3901a058ccf0d6ffd3b825cb9ea17075c1f80a50aea5776a911aea620ec58f7",
        ),
        targets = listOf(
            AppTarget(version = "4.0.7", versionCode = 240, minSdk = 24),
            AppTarget(version = "4.0.8", versionCode = 241, minSdk = 24),
        ),
    )

    val BLOCKIT = Compatibility(
        name = "blockit",
        packageName = "com.hypenet.focused",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE3E1DD,
        signatures = setOf(
            "2ae4c0e21d3b244c69d6f122c2a1df907ac4c8d08f21c74425ff63c2b74efb1b",
        ),
        targets = listOf(
            AppTarget(version = "2.3.9", versionCode = 166, minSdk = 28),
            AppTarget(version = "2.3.10", versionCode = 167, minSdk = 28),
        ),
    )

    val BLOSSOM_BLAST_SAGA = Compatibility(
        name = "Blossom Blast Saga",
        packageName = "com.king.blossomblast",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x32C4EB,
        signatures = setOf(
            "ac7f3b3537e8e6797be7270fa4f9f6a2414e660f51a86efd47c75f00603bc328",
        ),
        targets = listOf(
            AppTarget(version = "100.234.0.1", versionCode = 625, minSdk = 24),
            AppTarget(version = "100.235.1.0", versionCode = 627, minSdk = 24),
        ),
    )

    val BLUETOOTH_KEYBOARD_MOUSE = Compatibility(
        name = "Bluetooth Keyboard & Mouse",
        packageName = "io.appground.blek",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "9e42da49bc76491db6bcbe914b22f5c9aadc8f8c50dcbf90fec43bf2c7637901",
        ),
        targets = listOf(AppTarget(version = "6.26.5", versionCode = 269, minSdk = 29, isExperimental = true)),
    )

    val BLURWALL = Compatibility(
        name = "BlurWall",
        packageName = "apps.automan.blurwallpaper",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x101010,
        signatures = setOf(
            "9f2432d1e831e49c5fbfc4d8a089062ee6ad42f3e3f1402e9085c0973a71ef24",
        ),
        targets = listOf(
            AppTarget(version = "2.9.8", versionCode = 31, minSdk = 23),
            AppTarget(version = "3.0.0", versionCode = 32, minSdk = 24),
        ),
    )

    val BOTIM = Compatibility(
        name = "botim",
        packageName = "im.thebot.messenger",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1F8EFA,
        signatures = setOf(
            "4a75cf385d6aa8530a1a34ba4ed089da6bf1ae6989f62757839fd01e4f2fcd99",
        ),
        targets = listOf(
            AppTarget(version = "4.23.1", versionCode = 7212, minSdk = 24),
            AppTarget(version = "4.24.1", versionCode = 7233, minSdk = 24),
        ),
    )

    val BUDS = Compatibility(
        name = "Earbuds for Galaxy Buds",
        packageName = "com.aaltostudio.sa.buds.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x367CF5,
        signatures = setOf(
            "ba1727ee0f30c576ad592973b0566c6847f59f11dcb6df29c2e0ddf68cbc3079",
        ),
        targets = listOf(
            AppTarget(version = "1.3.1", versionCode = 14, minSdk = 29, isExperimental = true),
        ),
    )

    val CALCNOTE = Compatibility(
        name = "CalcNote",
        packageName = "com.burton999.notecal",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x3DABE1,
        signatures = setOf(
            "81a63b3b52728ce385b0897c6f6537dfe994ae950a605dcea41feebb8150d569",
        ),
        targets = listOf(
            AppTarget(version = "2.25.111", versionCode = 1523, minSdk = 24),
            AppTarget(version = "2.25.112", versionCode = 1532, minSdk = 29),
        ),
    )

    val CANDY_CRUSH_SAGA = Compatibility(
        name = "Candy Crush Saga",
        packageName = "com.king.candycrushsaga",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x098AD3,
        signatures = setOf(
            "ac7f3b3537e8e6797be7270fa4f9f6a2414e660f51a86efd47c75f00603bc328",
        ),
        targets = listOf(
            AppTarget(version = "1.340.0.1", versionCode = 13400010, minSdk = 24),
            AppTarget(version = "1.341.2.1", versionCode = 13412010, minSdk = 24),
        ),
    )

    val CANDY_CRUSH_SODA_SAGA = Compatibility(
        name = "Candy Crush Soda Saga",
        packageName = "com.king.candycrushsodasaga",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x098AD3,
        signatures = setOf(
            "ac7f3b3537e8e6797be7270fa4f9f6a2414e660f51a86efd47c75f00603bc328",
        ),
        targets = listOf(
            AppTarget(version = "1.331.3", versionCode = 13310030, minSdk = 24),
            AppTarget(version = "1.332.6", versionCode = 13320060, minSdk = 24),
        ),
    )

    val CASTLE = Compatibility(
        name = "Castle",
        packageName = "com.external.castle",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE53935,
        signatures = setOf(
            "917ee66c56caf0a5201a17ac8eddff1575aeac1c6a1091a6e0d29b4c08176130",
        ),
        targets = listOf(
            AppTarget(version = "2.1.4", versionCode = 161, minSdk = 23),
            AppTarget(version = "2.1.5", versionCode = 165, minSdk = 23),
        ),
    )

    val CASTLE_FOR_TV = Compatibility(
        name = "Castle for TV",
        packageName = "com.gxnet.castle.indiatv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE53935,
        signatures = setOf(
            "17c6e44afc6b4c627fecdd30c27db7ad97cda41f728b74160ad55377dc4c7078",
        ),
        targets = listOf(
            AppTarget(version = "1.1.6", versionCode = 38, minSdk = 21),
            AppTarget(version = "1.1.7", versionCode = 41, minSdk = 21),
        ),
    )

    val CATZY = Compatibility(
        name = "Catzy",
        packageName = "com.nieruo.healthapp",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x4059B9,
        signatures = setOf(
            "9cf85b81cc307a9dc367d5421dbe47737724275e92781c95768a8eef9e529a39",
        ),
        targets = listOf(
            AppTarget(version = "1.61.0", versionCode = 281, minSdk = 24),
        ),
    )

    val CHESS_SCANNER = Compatibility(
        name = "Chess Scanner",
        packageName = "com.stervs.chessscanner",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xA06E59,
        signatures = setOf(
            "ca685e41c4a9e9f3f9c8638aa5c032041fe42daf11f5abd59796f1c65cf666e6",
        ),
        targets = listOf(
            AppTarget(version = "1.8.33", versionCode = 81, minSdk = 26),
            AppTarget(version = "1.8.36", versionCode = 84, minSdk = 26),
        ),
    )

    val CHIPOLO = Compatibility(
        name = "Chipolo",
        packageName = "chipolo.net.v3",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0CC85C,
        signatures = setOf(
            "235616801ec4707a2f05c8470ac60ea181bd7e1b396dcba15b1fa55b46b7c8b7",
        ),
        targets = listOf(
            AppTarget(version = "5.13.0", versionCode = 5130006, minSdk = 31),
            AppTarget(version = "5.14.1", versionCode = 5140100, minSdk = 31),
        ),
    )

    val CHOLLOMETRO = Compatibility(
        name = "Chollometro",
        packageName = "com.chollometro",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "75b2ee12df7f528ca9aa9f327ee5f86c862387c6c4ba421130029cda4c532769",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val CLASSDOJO = Compatibility(
        name = "ClassDojo",
        packageName = "com.classdojo.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x97DF0D,
        signatures = setOf(
            "7c05f9ed40aff35f7e5601281fa344ef5a2e19c535197946d8221cf987b349d9",
        ),
        targets = listOf(
            AppTarget(version = "9.20.0", versionCode = 260092000, minSdk = 26),
            AppTarget(version = "9.24.0", versionCode = 260092400, minSdk = 26),
        ),
    )

    val CITRA = Compatibility(
        name = "Citra",
        packageName = "com.theemulator.citra",
        apkFileType = ApkFileType.XAPK,
        signatures = setOf("3bb551953a857144c326adb0f4be011a671e84ff7b12c2f1968a927cd00d8c35"),
        targets = listOf(AppTarget(version = "b3105a4-googleplay", versionCode = 33510292, minSdk = 29)),
    )

    val CLEVER_TANKEN = Compatibility(
        name = "clever-tanken",
        packageName = "de.mobilesoftwareag.clevertanken",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x132946,
        signatures = setOf(
            "ee766478a97f08c71f13a60523247f67226f8f29840b399c68c9e65f068b65ff",
        ),
        targets = listOf(AppTarget(version = "8.5.0", versionCode = 80781, minSdk = 25)),
    )

    val CLINK = Compatibility(
        name = "Clink",
        packageName = "ltd.anti.clink",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF7F7F8,
        signatures = setOf(
            "8ea7bd2c094bd6d2dfbd605764c42ffd57c3d2ecf781b9aaf0135ff06b0cbde0",
        ),
        targets = listOf(
            AppTarget(version = "2.1.2", versionCode = 213, minSdk = 28),
            AppTarget(version = "2.1.4", versionCode = 298, minSdk = 28),
        ),
    )

    val CLIP_STUDIO_PAINT = Compatibility(
        name = "Clip Studio Paint",
        packageName = "jp.co.celsys.clipstudiopaint.googleplay",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x3F9BF5,
        signatures = setOf(
            "2c7507b2c986a1e3750c0d4876d6b1e8035b873a5d221149c167293b3e5449ca",
        ),
        targets = listOf(
            AppTarget(version = "5.2.1", versionCode = 261202150, minSdk = 31),
            AppTarget(version = "5.2.0", versionCode = 261125160, minSdk = 31),
        ),
    )

    val CLONE_APP = Compatibility(
        name = "Clone App",
        packageName = "com.pengyou.cloneapp",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x508CEC,
        signatures = setOf(
            "828b91795e6ef35a08c2fafe039bec74beffa824bf063167bc30257b14c81127",
        ),
        targets = listOf(
            AppTarget(version = "4.2.6", versionCode = 847, minSdk = 29),
            AppTarget(version = "4.2.7", versionCode = 866, minSdk = 24),
        ),
    )

    val CODDY = Compatibility(
        name = "Coddy",
        packageName = "tech.coddy.coddyapp",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x29A9E2,
        signatures = setOf(
            "70442accd302f59833b6193984fcdb50bbae68ba6c1e07f88dbb97ca1d8d6728",
        ),
        targets = listOf(AppTarget(version = "2.3.11", versionCode = 164, minSdk = 30)),
    )

    val COLOR_WIDGETS = Compatibility(
        name = "Color Widgets",
        packageName = "com.blueskysoft.colorwidgets",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "1fdc54a27e8ce0d39c29e037a23fc4682c4f23b2804bebc041dcb38adc842789",
        ),
        targets = listOf(
            AppTarget(version = "1.12.8", versionCode = 324, minSdk = 26),
        ),
    )

    val CONCEPTS = Compatibility(
        name = "Concepts",
        packageName = "com.tophatch.concepts",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFFFFFF,
        signatures = setOf(
            "5fbc1330ecb994d7c57e103b1c87c3f1ab49e6e6275336413b517cae164c0dba",
        ),
        targets = listOf(AppTarget(version = "2026.12.1", versionCode = 261210673, minSdk = 26)),
    )

    val CONNECTED2 = Compatibility(
        name = "Connected2.me",
        packageName = "com.connected2.ozzy.c2m",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x5B5FB8,
        signatures = setOf(
            "f264ad5badb9510986215aea993d48b47399e2d516f014f71ea04551303df459",
        ),
        targets = listOf(
            AppTarget(version = "3.396", versionCode = 1822300993, minSdk = 24),
            AppTarget(version = "3.397", versionCode = 1822301003, minSdk = 24),
        ),
    )

    val CUBASIS_LE_3 = Compatibility(
        name = "Cubasis LE 3",
        packageName = "com.steinberg.cubasisle3",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1B5E88,
        signatures = setOf(
            "b655d27a9bafa034143c2a742979fef80da4a44a7cdf1b75b388eb416665570a",
        ),
        targets = listOf(
            AppTarget(version = "3.8.6", versionCode = 3080603, minSdk = 28),
            AppTarget(version = "3.9", versionCode = 3090012, minSdk = 28),
        ),
    )

    val CX_FILE_EXPLORER = Compatibility(
        name = "Cx File Explorer",
        packageName = "com.cxinventor.file.explorer",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x5167F6,
        signatures = setOf(
            "26a41539862a721906efc29d786cfdb3eebed7349d349f97c3871e0e748c906d",
        ),
        targets = listOf(
            AppTarget(version = "2.8.1", versionCode = 281, minSdk = 21),
            AppTarget(version = "2.8.3", versionCode = 2831, minSdk = 32),
        ),
    )

    val CXXDROID = Compatibility(
        name = "Cxxdroid",
        packageName = "ru.iiec.cxxdroid",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x51596D,
        signatures = setOf(
            "51e9dd37a2a6ac1efa2f3fe597d483f394ddcb75a96f5f8babd29998311f6718",
        ),
        targets = listOf(
            AppTarget(version = "6.0_arm64", versionCode = 1075, minSdk = 24),
            AppTarget(version = "6.1_arm64", versionCode = 1077, minSdk = 24),
        ),
    )

    val DATALAKE = Compatibility(
        name = "DataLake 3.0",
        packageName = "com.digitalindiacorporation.datalake",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x1F4E8C,
        signatures = setOf("0960987fa0b21f9a7dea71685c40ae8de00ae091ee1769a0b207e2df57306c70"),
        targets = listOf(AppTarget(version = "1.0.36", versionCode = 67, minSdk = 26, isExperimental = true)),
    )

    val DEEPSEEK = Compatibility(
        name = "DeepSeek",
        packageName = "com.deepseek.chat",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x4D6BFE,
        signatures = setOf(
            "1eecc46fdc2173437d70140f163aaa97941d41b04d91da3eb689aec4f339abeb",
            "c6893c5368f7b5122fecdafc6c4ecf49e0b3dc4e42bd166cdb646907788c7ffa",
        ),
        targets = listOf(AppTarget(version = "2.11.1", versionCode = 314, minSdk = 24)),
    )

    val DRAWING_PAD_LITE = Compatibility(
        name = "Drawing Pad Lite",
        packageName = "com.raed.drawing",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "b2c6d7f937c6c28f0ff35cbeaeb7162c45dfc1375aaf45a25e93494f4d2f5632",
        ),
        targets = listOf(
            AppTarget(version = "2.6.3", versionCode = 30227, minSdk = 26),
        ),
    )

    val DSEEK = Compatibility(
        name = "DSeek",
        packageName = "com.deepseek.chat.nov",
        apkFileType = DEEPSEEK.apkFileType,
        appIconColor = DEEPSEEK.appIconColor,
        signatures = setOf("4de87ddd3c6ec3a229242f1a01e2ce52a3c1a921d62b7eccbebde13fc6420fbf"),
        targets = listOf(AppTarget(version = "2.11.1", versionCode = 314, minSdk = 24)),
    )

    val DEEPSEEK_APPS = arrayOf(DEEPSEEK, DSEEK)

    val DSEEK_ANY_VERSION = Compatibility(
        name = DSEEK.name!!,
        packageName = DSEEK.packageName!!,
        apkFileType = DSEEK.apkFileType,
        appIconColor = DSEEK.appIconColor,
        signatures = DSEEK.signatures,
        targets = listOf(AppTarget(version = null, minSdk = 24)),
    )

    val DEEPSEEK_ANY_VERSION = Compatibility(
        name = DEEPSEEK.name!!,
        packageName = DEEPSEEK.packageName!!,
        apkFileType = DEEPSEEK.apkFileType,
        appIconColor = DEEPSEEK.appIconColor,
        signatures = DEEPSEEK.signatures,
        targets = listOf(AppTarget(version = null, minSdk = 24)),
    )

    val DEPTHPIX = Compatibility(
        name = "DepthPix",
        packageName = "com.androholic.wallpapersdepthpix",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x926FC5,
        signatures = setOf(
            "73ddcf1fcf184dd559d6239ea2de84c2a6f08d4224b78c4491dc921b5f11d54e",
        ),
        targets = listOf(
            AppTarget(version = "1.0.42", versionCode = 84, minSdk = 24),
            AppTarget(version = "1.0.44", versionCode = 86, minSdk = 24),
        ),
    )

    val DESH_TELUGU_KEYBOARD = Compatibility(
        name = "Desh Telugu Keyboard",
        packageName = "com.telug.keyboard.for.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x08231C,
        signatures = setOf(
            "26728e842b7473b4c79b72324ee107ece06bce213520028c8973aeb2edb987af",
        ),
        targets = listOf(
            AppTarget(version = "17.7.6", versionCode = 11776, minSdk = 23),
            AppTarget(version = "17.7.7", versionCode = 11777, minSdk = 23),
        ),
    )

    val DEVCHECK = Compatibility(
        name = "DevCheck",
        packageName = "flar2.devcheck",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1E88E5,
        signatures = setOf(
            "f816aa5ff72263d1a9a6afb81e4c25e72fbf9002444f80a6e043f080c7010990",
        ),
        targets = listOf(
            AppTarget(version = "6.63", versionCode = 663, minSdk = 24),
            AppTarget(version = "6.68", versionCode = 668, minSdk = 24),
        ),
    )

    val DOKUEN_JAPANESE_READER = Compatibility(
        name = "Dokuen Japanese Reader",
        packageName = "io.github.dokuendev.dokuenreader",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xC0392B,
        signatures = setOf(
            "09be27774a951ef3381c4019ea74c1589da312a2c979cbae03fb085b3fe42057",
        ),
        targets = listOf(
            AppTarget(version = "1.11.0", versionCode = 102, minSdk = 29),
            AppTarget(version = "1.10.1", versionCode = 101, minSdk = 29),
        ),
    )

    val DUOLINGO = Compatibility(
        name = "Duolingo",
        packageName = "com.duolingo",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x58CC02,
        signatures = setOf(
            "1233ff6de4c70ef4d7deae54af15b167fc7cfd2539517bd2175870f3cb771731",
        ),
        targets = listOf(
            AppTarget(version = "6.109.5", versionCode = 2520, minSdk = 29),
            AppTarget(version = "6.110.2", versionCode = 2523, minSdk = 29, isExperimental = true),
        ),
    )

    val DWG_FASTVIEW = Compatibility(
        name = "DWG FastView",
        packageName = "com.gstarmc.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1AACAC,
        signatures = setOf(
            "8fdce506f048af0e813622bbe20448a49fccd7606808e7b3c00c5634aa03ec5f",
        ),
        targets = listOf(
            AppTarget(version = "5.20.0", versionCode = 620, minSdk = 23),
            AppTarget(version = "5.21.0", versionCode = 630, minSdk = 23),
        ),
    )

    val ECHO_EQUALIZER = Compatibility(
        name = "Echo Equalizer",
        packageName = "com.hapibits.soundlift",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2E2E45,
        signatures = setOf(
            "96cdac84105ee04a12a48110d37ec60888aa8fbff8220345888d7f9c12c2f3fa",
        ),
        targets = listOf(
            AppTarget(version = "10.3", versionCode = 97, minSdk = 24),
            AppTarget(version = "10.8", versionCode = 102, minSdk = 24),
        ),
    )

    val ECHOGRAM = Compatibility(
        name = "Echogram",
        packageName = "com.liori.echogram",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x191E31,
        signatures = setOf(
            "331fa00a81a7f2e70aeaec25ee709aa4f1f17062d61e7aa6048f14abc47f0d1a",
        ),
        targets = listOf(
            AppTarget(version = "1.1.0", versionCode = 143, minSdk = 26),
            AppTarget(version = "1.1.5", versionCode = 147, minSdk = 32),
        ),
    )

    val EDGE_LIGHTING_BORDERLIGHT = Compatibility(
        name = "Edge Lighting - Borderlight",
        packageName = "com.pixelkraft.edgelighting",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "62446b202cdb8613c762a53b26e42a4f080daf684544167e5299a948d28b1031",
        ),
        targets = listOf(
            AppTarget(version = "3.3.26", versionCode = 671, minSdk = 26),
        ),
    )

    val ETSY = Compatibility(
        name = "Etsy",
        packageName = "com.etsy.android",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF1641E,
        signatures = setOf(
            "c6edc602bd5132e723c24e4571bdeadcf0d1d9dbe1cf7fa16e3bb34d37589c9c",
        ),
        targets = listOf(
            AppTarget(version = "8.8.0", versionCode = 80800134, minSdk = 28),
            AppTarget(version = "8.10.0", versionCode = 81000139, minSdk = 29),
        ),
    )

    val EXIFTOOL = Compatibility(
        name = "ExifTool for photo and video",
        packageName = "com.exiftool.free",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf("583d9482b1cf2601f1b80f1efd822d37b78b70c885d147acfb795d0be86847ae"),
        targets = listOf(
            AppTarget(version = "5.1.5-gms", versionCode = 92, minSdk = 32),
            AppTarget(version = "5.1.10-gms", versionCode = 97, minSdk = 24),
        ),
    )

    val EXTREME_CAR_DRIVING = Compatibility(
        name = "Extreme Car Driving Simulator",
        packageName = "com.aim.racing",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "5df9a45ee5ced770414c8521edab8fce7edbd7dfbd75680ffba5480ea7fbf79d",
        ),
        targets = listOf(
            AppTarget(version = "7.28.0", versionCode = 74081, minSdk = 24),
        ),
    )

    val FAST_STL_VIEWER = Compatibility(
        name = "Fast STL Viewer",
        packageName = "com.performance.meshview",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73B2,
        signatures = setOf(
            "925c7b1df5689fef2371e1f6e71e98a3956295df95221baa06145222aa89f769",
        ),
        targets = listOf(
            AppTarget(version = "3.01", versionCode = 361, minSdk = 24),
            AppTarget(version = "3.06", versionCode = 383, minSdk = 24),
        ),
    )

    val FDDB = Compatibility(
        name = "Fddb",
        packageName = "com.fddb",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x006495,
        signatures = setOf(
            "9caf67d3efca4ffb9f888256a5963c6117c28051a0669bc3d8bb098291ea9f4f",
        ),
        targets = listOf(
            AppTarget(version = "v7.11.1-Build-1-gms-release", versionCode = 7110101, minSdk = 26),
            AppTarget(version = "v7.11.3-Build-1-gms-release", versionCode = 7110301, minSdk = 26),
        ),
    )

    val FILMISH = Compatibility(
        name = "Film(ish)",
        packageName = "com.filmish.android",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "8c4796b83da37c13eb88c9ca7f1703afbdba5ed65929c3bacae7ddc4597b843a",
            "978fffa2caaebc8f8cdf0e1423bbd2558e1a2e7716b45a50b7bb538a533b9fd4",
        ),
        targets = listOf(
            AppTarget(version = "1.2.4", versionCode = 22, minSdk = 32),
            AppTarget(version = "2.0.5", versionCode = 25, minSdk = 26),
        ),
    )

    val FLIPACLIP = Compatibility(
        name = "FlipaClip",
        packageName = "com.vblast.flipaclip",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "9addfb5e975ac696d02c1a6b9c0d5035be76d587761ba3ddac1bf551b2b6a0cd",
        ),
        targets = listOf(AppTarget(version = "5.0.3", versionCode = 962, minSdk = 24)),
    )

    val FLIGHTS25 = Compatibility(
        name = "Flights25",
        packageName = "de.app.flighttracker",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x324A5D,
        signatures = setOf(
            "0f3d745866700174774015eca5da32a5b385fd9d6d4212253ac70f5962f6105b",
        ),
        targets = listOf(
            AppTarget(version = "1.4.8", versionCode = 86, minSdk = 24),
            AppTarget(version = "2.0.0", versionCode = 94, minSdk = 24),
        ),
    )

    val FLIPBOARD = Compatibility(
        name = "Flipboard",
        packageName = "flipboard.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF52828,
        signatures = setOf(
            "a6785fa9b3da2a1da4ac1a6f70656046dd7cdda0a442e9f1b50d97076905fca5",
        ),
        targets = listOf(
            AppTarget(version = "4.3.69", versionCode = 5527, minSdk = 24),
            AppTarget(version = "4.3.70", versionCode = 5532, minSdk = 24),
        ),
    )

    val FOCUS_NOW = Compatibility(
        name = "FocusNow",
        packageName = "com.ferdinandobermeier.focusmate",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFF5800,
        signatures = setOf(
            "7ea799fb96bbbe7cc574ce4667a75dcb96291fe8cf5d61f31d053d4f28aea3fa",
        ),
        targets = listOf(
            AppTarget(version = "3.8.0", versionCode = 237, minSdk = 24),
            AppTarget(version = "4.0.1", versionCode = 255, minSdk = 24),
        ),
    )

    val FONTS_AA = Compatibility(
        name = "Fonts Aa",
        packageName = "com.neupanedinesh.fonts.fontskeyboard",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "97ad17417ffc6efbaa159abe18f0fa9328b4207a0dc686fe402fe6cdf16c8c51",
        ),
        targets = listOf(
            AppTarget(version = "18.4.8", versionCode = 167, minSdk = 26),
        ),
    )

    val FORUS = Compatibility(
        name = "ForusApp",
        packageName = "com.myvitale.forus",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0772BA,
        signatures = setOf(
            "441726a9e32e66ad9acff03596d2c4eecf984e9ebbaf1ec3ba3eab015abc1a0b",
        ),
        targets = listOf(
            AppTarget(version = "3.0.18", versionCode = 99, minSdk = 26),
            AppTarget(version = "3.0.20", versionCode = 102, minSdk = 26),
        ),
    )

    val FPS_OVERLAY = Compatibility(
        name = "FPS Monitor - FPS Meter",
        packageName = "yugi.oh.fps_overlay",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x90F070,
        signatures = setOf("36766c54606dac4bf99bd02aae4fd9cbeeed75de06c1169c9f2b0a79ece98a0d"),
        targets = listOf(AppTarget(version = "1.1.5", versionCode = 29, minSdk = 29)),
    )

    val FREEDOM = Compatibility(
        name = "Freedom",
        packageName = "to.freedom.android2",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x366A4B,
        signatures = setOf(
            "b279c5ef7c476e8ac4f6c4acf5dca4ada9b0375da328dc98400745300080c536",
        ),
        targets = listOf(
            AppTarget(version = "7.21.0", versionCode = 9645, minSdk = 25),
            AppTarget(version = "7.21.1", versionCode = 9647, minSdk = 25),
        ),
    )

    val FV_FILE_EXPLORER = Compatibility(
        name = "FV File Explorer",
        packageName = "com.folderv.file",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFFFFFF,
        signatures = setOf(
            "6b94f6ef0ad9b6854f38fd0b56a0b86e5b18d781bc10db96b83f5b0212b453de",
        ),
        targets = listOf(
            AppTarget(version = "1.29.2", versionCode = 1823, minSdk = 26),
            AppTarget(version = "2.0.0.2612280933", versionCode = 2612285, minSdk = 26),
        ),
    )

    val GAMMA_SCAN = Compatibility(
        name = "QR & Barcode Scanner",
        packageName = "com.gamma.scan",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2196F3,
        signatures = setOf(
            "48ecff8f95a8b8c35100c2adb87d3ad1635555c02a6a7e90fed912833b112042",
        ),
        targets = listOf(
            AppTarget(version = "2.2.227", versionCode = 227, minSdk = 24),
            AppTarget(version = "2.2.229", versionCode = 229, minSdk = 24),
        ),
    )

    val GESTOR_DE_GASTOS = Compatibility(
        name = "Gestor de gastos",
        packageName = "ru.innim.my_finance",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x63A085,
        targets = listOf(AppTarget(version = "1.17.0", versionCode = 4253, minSdk = 24)),
    )

    val GIF_MAKER = Compatibility(
        name = "GIF Maker - GIF Editor",
        packageName = "com.media.zatashima.studio",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "123bb73a91d0cac69ad5ef2ff95a785c53f0367c151921a9f9663dc93776c4f6",
        ),
        targets = listOf(AppTarget(version = "1.6.12.486Q", versionCode = 2912486, minSdk = 29)),
    )

    val GSMARENA = Compatibility(
        name = "GSMArena",
        packageName = "com.gsmarena.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "65eba25fac89e8895cf74a1e6607934dbb485f87c698540a51dd620b26fe0526",
        ),
        targets = listOf(AppTarget(version = "1.9.1", versionCode = 191, minSdk = 21)),
    )

    val GLASS_WIDGETS = Compatibility(
        name = "Glass Widgets",
        packageName = "com.jndapp.glass.widgets",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf(
            "6566216a168c676d7290543751611e836d79c88a0c9e616c9ba3db9688c9737b",
        ),
        targets = listOf(
            AppTarget(version = "1.0.10", versionCode = 11, minSdk = 32),
            AppTarget(version = "1.0.2", versionCode = 12, minSdk = 32),
        ),
    )

    val GLASSIFY = Compatibility(
        name = "Glassify",
        packageName = "com.mahmoudzadah.glassifywidgets",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "e7c67de8db49d2f7ee408ea5df09528222abbedaa31be0fec6fa1eac035452cd",
        ),
        targets = listOf(
            AppTarget(version = "1.8.3", versionCode = 363, minSdk = 30),
            AppTarget(version = "1.8.4", versionCode = 364, minSdk = 30),
        ),
    )

    val HABITIFY = Compatibility(
        name = "Habitify",
        packageName = "co.unstatic.habitify",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x2E6EED,
        signatures = setOf(
            "df8b4b20196d12964c51fec02f8f83e332cc7b1bcbce8f1eb3a708c7ec051d50",
        ),
        targets = listOf(
            AppTarget(version = "55.0.0", versionCode = 298, minSdk = 24),
            AppTarget(version = "56.0.0", versionCode = 301, minSdk = 32),
        ),
    )

    val HIDDEN_SETTINGS = Compatibility(
        name = "Hidden Settings",
        packageName = "com.ceyhan.sets",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x2C303B,
        signatures = setOf(
            "31aeaa6f13229c52a014b2cc058d4ab8e2cd327d5542c88fddb59bae81e1b333",
        ),
        targets = listOf(
            AppTarget(version = "7.50", versionCode = 1021751, minSdk = 28),
            AppTarget(version = "7.51", versionCode = 1021754, minSdk = 28),
        ),
    )

    val HINDU_CALENDAR = Compatibility(
        name = "Hindu Calendar",
        packageName = "com.alokmandavgane.hinducalendar",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF89532,
        signatures = setOf(
            "1dc3da6664982c69c3c7326282beaf0c6f153daa7da36bd7ec4cd4313e664651",
        ),
        targets = listOf(AppTarget(version = "9.4.0", versionCode = 177, minSdk = 28)),
    )

    val HOURLY_CHIME = Compatibility(
        name = "Hourly Chime: Talking Clock",
        packageName = "com.caynax.hourlychime",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "06de85390a864eebed6d18969090901f6d23015ddb595cbd2dd643562eb7f966",
            "52ef458b45d97fceef2260db561de8e9feef920286bbf4d2416f8ffcc49af857",
            "5cb811ee80db8155505fec75f7bacfa6a7968dfa6ab6ad2ae802ec3517509756",
            "66d7d3bc2fdf615680dabd2aea58b0bdf675697fd9f72114bc1546dc9a7e8d8c",
        ),
        targets = listOf(
            AppTarget(version = "16.3.1", versionCode = 160301, minSdk = 29),
            AppTarget(version = "16.5.2", versionCode = 160502, minSdk = 29),
        ),
    )

    val HYPIC = Compatibility(
        name = "Hypic",
        packageName = "com.xt.retouchoversea",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xADFF02,
        signatures = setOf(
            "bb3afb81a8a2c4fd8cdb786f09afe378d29859ecbcef82365590bf3787e64a7c",
        ),
        targets = listOf(
            AppTarget(version = "10.5.0", versionCode = 105030, minSdk = 23),
            AppTarget(version = "10.7.0", versionCode = 107080, minSdk = 23),
        ),
    )

    val IDLEFISH = Compatibility(
        name = "Xianyu",
        packageName = "com.taobao.idlefish",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFFE60F,
        signatures = setOf(
            "e4c15e30502f8da0e878e0fe73877403b8d99f8f761809507a6512ecfed84909",
        ),
        targets = listOf(
            AppTarget(version = "7.28.86.1", versionCode = 529, minSdk = 21),
            AppTarget(version = "7.29.52.2", versionCode = 534, minSdk = 21),
        ),
    )

    val ILOVEPDF = Compatibility(
        name = "iLovePDF",
        packageName = "com.ilovepdf.www",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xE5322D,
        signatures = setOf(
            "d36aa4f8780c982853e75476b6740ef10c2bb2cce972b5ff515eb2ea8edf891c",
        ),
        targets = listOf(
            AppTarget(version = "4.2.3", versionCode = 4002003, minSdk = 26),
            AppTarget(version = "4.3.0", versionCode = 4003000, minSdk = 32),
        ),
    )

    val IMO = Compatibility(
        name = "imo",
        packageName = "com.imo.android.imoim",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1B4A91,
        signatures = setOf(
            "44483f98c17bf49fbde08d3376af09c6fc1f9370c7a046c35a3dca45f5785150",
        ),
        targets = listOf(
            AppTarget(version = "2026.11.1031", versionCode = 26111031, minSdk = 23),
            AppTarget(version = "2026.11.1041", versionCode = 26111041, minSdk = 21),
        ),
    )

    val IMO_HD = Compatibility(
        name = "imo HD",
        packageName = "com.imo.android.imoimhd",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1B4A91,
        signatures = setOf(
            "44483f98c17bf49fbde08d3376af09c6fc1f9370c7a046c35a3dca45f5785150",
        ),
        targets = listOf(
            AppTarget(version = "2026.10.1048", versionCode = 26101048, minSdk = 32),
            AppTarget(version = "2026.11.1048", versionCode = 26111048, minSdk = 23),
        ),
    )

    val INFINITE_PAINTER = Compatibility(
        name = "Infinite Painter",
        packageName = "com.brakefield.painter",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF04050,
        signatures = setOf(
            "c98988028ae81d5bb4c324263fed11b820aba9f84466b876131fd74406308c90",
        ),
        targets = listOf(AppTarget(version = "7.2.12", versionCode = 400803, minSdk = 29)),
    )

    val INK_CRAFT = Compatibility(
        name = "Ink Craft",
        packageName = "com.intellectx.platen",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xEAE3D2,
        signatures = setOf(
            "fdaf2ec17cc396741db77420db9e68ca14e63f47138b0ee40701e0a93272eb4f",
        ),
        targets = listOf(
            AppTarget(version = "1.8.5", versionCode = 32, minSdk = 24),
            AppTarget(version = "1.10.0", versionCode = 36, minSdk = 24),
        ),
    )

    val INSTADDR = Compatibility(
        name = "InstAddr",
        packageName = "air.kukulive.mailnow",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFF9F19,
        signatures = setOf("bac049fcc3b5cba59d06ef97746f5bdc2703a9a31186508a38c7256bfe2d01c2"),
        targets = listOf(AppTarget(version = "2026.12.29.1", versionCode = 1099000, minSdk = 23)),
    )

    val INTERNET_SPEED_METER_LITE = Compatibility(
        name = "Internet Speed Meter Lite",
        packageName = "com.internet.speed.meter.lite",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x3070C0,
        signatures = setOf(
            "802dcbe0db7955225c2f432aafed521681b835e274e0337aba8477b39c0261cf",
        ),
        targets = listOf(AppTarget(version = "1.7.0-lite", versionCode = 57, minSdk = 28)),
    )

    val IOTOTOY = Compatibility(
        name = "IoToToy",
        packageName = "com.hardcodedjoy.iototoy",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xDEEEEE,
        signatures = setOf(
            "8bae701239d3a6167dace90b3676b2c46a7aca80e4c136a95e2511dcec5a9fca",
        ),
        targets = listOf(
            AppTarget(version = "1.1.0", versionCode = 11, minSdk = 24),
            AppTarget(version = "1.1.1", versionCode = 12, minSdk = 24),
        ),
    )

    val IVOOX = Compatibility(
        name = "iVoox",
        packageName = "com.ivoox.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF25F30,
        signatures = setOf(
            "abf5cdd2d0f7377cb763ddee219d3cb282492fec262e43bc50b638b2d5e7555e",
        ),
        targets = listOf(
            AppTarget(version = "2.4060", versionCode = 625, minSdk = 23),
            AppTarget(version = "2.4070", versionCode = 626, minSdk = 23),
        ),
    )

    val JUJO = Compatibility(
        name = "Jujo",
        packageName = "com.dev2a.junk_journal",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xE8B4A0,
        signatures = setOf(
            "851f5a9aa9e8287bdade98d0e41a0bdd13a685064307040133626697f16445e4",
        ),
        targets = listOf(
            AppTarget(version = "1.3.0", versionCode = 115, minSdk = 24),
            AppTarget(version = "1.3.1", versionCode = 122, minSdk = 24),
        ),
    )

    val JVDROID = Compatibility(
        name = "Jvdroid",
        packageName = "ru.iiec.jvdroid",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE76F00,
        signatures = setOf(
            "51e9dd37a2a6ac1efa2f3fe597d483f394ddcb75a96f5f8babd29998311f6718",
        ),
        targets = listOf(
            AppTarget(version = "2.8", versionCode = 1041, minSdk = 21),
            AppTarget(version = "2.9", versionCode = 1042, minSdk = 21),
        ),
    )

    val JOYN = Compatibility(
        name = "Joyn",
        packageName = "de.prosiebensat1digital.seventv",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000F15,
        signatures = setOf("71733196d1b3d681ee981cb02563e6778585f1891ed74b1d31604c1444c6b10a"),
        targets = listOf(
            AppTarget(version = "6.10.0-AOS-610020444", versionCode = 610020444, minSdk = 32),
            AppTarget(version = "6.10.1-AOS-610148723", versionCode = 610148723, minSdk = 24),
        ),
    )

    val JOYN_AT = Compatibility(
        name = "Joyn Austria",
        packageName = "at.zappn",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000F15,
        signatures = setOf("8827dfbc7a7acf9ff37cfc7b6c1e544f80dc1fb8a235a8ca8174b08028e5d089"),
        targets = listOf(
            AppTarget(version = "6.9.2-AOS-JOYN_AT-2282180", versionCode = 2282180, minSdk = 24),
            AppTarget(version = "6.10.1-AOS-JOYN_AT-2348723", versionCode = 2348723, minSdk = 29),
        ),
    )

    val KICK = Compatibility(
        name = "Kick",
        packageName = "com.kick.mobile",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x53FC18,
        signatures = setOf(
            "b12320227268c9c37e190b493120a7f6ce83c0e9a761f9213df677b58d095b73",
        ),
        targets = listOf(
            AppTarget(version = "40.35.4", versionCode = 60006993, minSdk = 24),
            AppTarget(version = "40.35.11", versionCode = 60007012, minSdk = 29),
        ),
    )

    val KICK_ANY_VERSION = Compatibility(
        name = KICK.name!!,
        packageName = KICK.packageName!!,
        apkFileType = KICK.apkFileType,
        appIconColor = KICK.appIconColor,
        signatures = KICK.signatures,
    )

    val KEEPA = Compatibility(
        name = "Keepa",
        packageName = "com.keepa.mobile",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x256A93,
        signatures = setOf(
            "43329e3a67415def40f307e5a7b3343498db9a821f436785d0a5487c636b9bcd",
        ),
        targets = listOf(
            AppTarget(version = "6.9.0", versionCode = 60320, minSdk = 30),
            AppTarget(version = "6.9.1", versionCode = 64339, minSdk = 30),
        ),
    )

    val KLASSIK_RADIO = Compatibility(
        name = "Klassik Radio+",
        packageName = "de.klassikradio.app",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        signatures = setOf(
            "6f5a15a28766d182828dada7dfa171d9effd0fe63f521906322e1f417c72d860",
        ),
        targets = listOf(
            AppTarget(version = "p5.12.4", versionCode = 50150, minSdk = 24),
            AppTarget(version = "p5.12.5", versionCode = 50156, minSdk = 24),
        ),
    )

    val KWGT = Compatibility(
        name = "KWGT",
        packageName = "org.kustom.widget",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x5087BC,
        signatures = setOf(
            "62beafc9b4eb12ac6b242b0420f11b4b3c3f7dd3c0eb732e5d791a66776cc274",
        ),
        targets = listOf(
            AppTarget(version = "3.82b621115", versionCode = 382621115, minSdk = 26),
        ),
    )

    val LAGGUY_WALLPAPERS = Compatibility(
        name = "Lagguy Wallpapers",
        packageName = "com.lagguy.wallpapers",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFFFFFF,
        signatures = setOf(
            "d39a40cf5446332eff3e40b9b203b5a8aa9b1f1d834f683df5bb1cc4d1d45edf",
        ),
        targets = listOf(AppTarget(version = "40.0.44", versionCode = 37, minSdk = 24)),
    )

    val LAUNCHBOX = Compatibility(
        name = "LaunchBox",
        packageName = "com.unbrokensoftware.launchbox",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF4A00,
        signatures = setOf(
            "3cdff8f43287a0a12493eacc46fe75ca589a75e49bc52cc716e6bf0307bca186",
        ),
        targets = listOf(AppTarget(version = "1.23", versionCode = 194, minSdk = 26)),
    )

    val LED_BLINKER = Compatibility(
        name = "LED Blinker",
        packageName = "com.ledblinker",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x190C53,
        signatures = setOf(
            "40a44cbdf290932098b46c12ae0c9932c82211659a27253ddda4e5ca62780dea",
        ),
        targets = listOf(AppTarget(version = "26.01.08", versionCode = 12506, minSdk = 24)),
    )

    val LIFTOFF = Compatibility(
        name = "Liftoff",
        packageName = "com.gymbros.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x24A8FF,
        signatures = setOf(
            "5fc760275f21c908355419006ad8022187cbf72d7ea701680fc4907cf234bc30",
        ),
        targets = listOf(
            AppTarget(version = "2.18.7", versionCode = 672, minSdk = 26),
            AppTarget(version = "2.19.2", versionCode = 692, minSdk = 26),
        ),
    )

    val LINGODEER = Compatibility(
        name = "LingoDeer",
        packageName = "com.lingodeer",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x38D06C,
        signatures = setOf(
            "b341b1d855ee55eb2c6c9287eaafc6449c0b34065e170af7bf5bc21a03f05bf2",
        ),
        targets = listOf(
            AppTarget(version = "2.99.428", versionCode = 692, minSdk = 26),
            AppTarget(version = "2.99.434", versionCode = 698, minSdk = 26),
        ),
    )

    val LOCALSEND = Compatibility(
        name = "LocalSend",
        packageName = "org.localsend.localsend_app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "bb3ee28239b1418af16ddc647d5a948a573c2d136d2b74bce47e9d8e2335304e",
        ),
        targets = listOf(
            AppTarget(version = "1.19.0", versionCode = 65, minSdk = 24),
            AppTarget(version = "1.19.1", versionCode = 66, minSdk = 24),
        ),
    )

    val LUMO = Compatibility(
        name = "Proton Lumo",
        packageName = "me.proton.android.lumo",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x6D4AFF,
        signatures = setOf(
            "a747eaee28611e25217b793c07bf302234405cfd1e19068162556c79e5bf04f0",
            "dcc9439ec1a6c6a8d0203f3423ee42bcc8b970628e53cb73a0393f398dd5b853",
            "a5769b88d3c500f9c58c6939a7b09dc293630c8b93b69f4457888060bf1faa43",
        ),
        targets = listOf(
            AppTarget(version = "2.2.0-gms", versionCode = 80, minSdk = 29),
            AppTarget(version = "2.2.0-nogms", versionCode = 80, minSdk = 29),
            AppTarget(version = "2.2.1-nogms", versionCode = 81, minSdk = 29),
        ),
    )

    val MEDAL = Compatibility(
        name = "Medal",
        packageName = "tv.medal.recorder",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFFFFFF,
        signatures = setOf(
            "3d8af320f40dd64ccda47de3e5df39569440627c2ea1d4e3ce288e2790f8d5ab",
        ),
        targets = listOf(
            AppTarget(version = "7.8.0", versionCode = 842, minSdk = 32),
            AppTarget(version = "7.10.0", versionCode = 844, minSdk = 26),
        ),
    )

    val MEDICNEET = Compatibility(
        name = "MedicNEET",
        packageName = "com.halalfire.medicneet",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x4D8E78,
        signatures = setOf(
            "befd82717721a7d025fb5783b48469bcf222536a224a7466098459f0ba1f4559",
        ),
        targets = listOf(AppTarget(version = "1.5.138", versionCode = 259, minSdk = 24)),
    )

    val MAGIC_EARTH = Compatibility(
        name = "Magic Earth",
        packageName = "com.generalmagic.magicearth",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x9D85FD,
        signatures = setOf(
            "fa91bd3a8bfa2b03bda48422b238d584f23921154a5279e721f2f90a74d38806",
        ),
        targets = listOf(
            AppTarget(version = "7.1.26.47.015A35DD.EB1E568B5", versionCode = 2026161815, minSdk = 28),
            AppTarget(version = "7.1.26.51.D5F62698.A7C6B3389", versionCode = 2026171415, minSdk = 28),
        ),
    )

    val MANGATIME = Compatibility(
        name = "MangaTime",
        packageName = "net.mangatime.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xEB654A,
        signatures = setOf(
            "f5fc7fee2657ed7afa5fc868803974b46c224618f6d7472befc993c7eceb3957",
        ),
        targets = listOf(
            AppTarget(version = "1.27.2", versionCode = 239, minSdk = 29),
            AppTarget(version = "1.28.0", versionCode = 246, minSdk = 24),
        ),
    )

    val MARGINS = Compatibility(
        name = "Margins",
        packageName = "app.margins.margins",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x2A2A2A,
        signatures = setOf(
            "3dc91b5fc3d05202c169267dccbb7c8132c5cc146a6c1e9102e3eb2a942b1add",
        ),
        targets = listOf(
            AppTarget(version = "2026.11.12", versionCode = 142, minSdk = 29),
            AppTarget(version = "2026.12.04", versionCode = 145, minSdk = 29),
        ),
    )

    val MEMONEET = Compatibility(
        name = "MemoNeet",
        packageName = "com.adithya.memoneet",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x8865BC,
        signatures = setOf(
            "0b35fb5df963d4382ba19bf70923a66a056334335721a4fe395bf9365721a151",
            "c3f2c1d09fe211d59fe243da4a639bd610a4cee4ee54ad5380c03f83310378cb",
        ),
        targets = listOf(
            AppTarget(version = "63.3", versionCode = 633, minSdk = 24),
            AppTarget(version = "64.2", versionCode = 642, minSdk = 24),
        ),
    )

    val MINISHARE = Compatibility(
        name = "MiniShare",
        packageName = "com.omniashare.minishare",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2CADC7,
        signatures = setOf(
            "cf0684e9abe941d8ad027981fc82d853746c4b0604b31962dcf4d3eea9d55fb0",
        ),
        targets = listOf(AppTarget(version = "1.6.6", versionCode = 18, minSdk = 21)),
    )

    val MONET = Compatibility(
        name = "Monet Launcher",
        packageName = "com.klevico.monet",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x657085,
        signatures = setOf(
            "1b3d405d34ab4a1ba98c26ac0efdf7b79371724fa039c8614e162c402f984af1",
        ),
        targets = listOf(
            AppTarget(version = "1.1.8", versionCode = 142, minSdk = 26),
            AppTarget(version = "1.1.10", versionCode = 144, minSdk = 26),
        ),
    )

    val MOON_READER = Compatibility(
        name = "Moon+ Reader",
        packageName = "com.flyersoft.moonreader",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x5899FC,
        signatures = setOf(
            "5ac646ebc68017e4cc582b11b1c2ae5d29b15d9b0ac3a54fc60972417b41c9ad",
        ),
        targets = listOf(
            AppTarget(version = "10.8", versionCode = 1008000, minSdk = 21),
            AppTarget(version = "11.0", versionCode = 1100004, minSdk = 26, isExperimental = true),
        ),
    )

    val MOTU = Compatibility(
        name = "Motu",
        packageName = "com.rabpaulo.motu",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0A0B0D,
        signatures = setOf(
            "ca566803fb718f60e1a5491c3ef3c464cf1a0b1bb949880d2bb01208757d47d6",
        ),
        targets = listOf(
            AppTarget(version = "1.3.6", versionCode = 61, minSdk = 26),
            AppTarget(version = "1.3.13", versionCode = 68, minSdk = 26),
        ),
    )

    val MOVIEBOX = Compatibility(
        name = "MovieBox",
        packageName = "com.community.oneroom",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x30E66D,
        signatures = setOf(
            "03d4b741632d136bc23e2de4c6adcdb7712f1980b619c183221801730bbd0410",
        ),
        targets = listOf(
            AppTarget(version = "4.0.03.1020.03", versionCode = 50020133, minSdk = 29),
        ),
    )

    val MOVIEBOX_TV = Compatibility(
        name = "MovieBox TV",
        packageName = "com.community.mbox.tv",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x30E66D,
        signatures = setOf(
            "03d4b741632d136bc23e2de4c6adcdb7712f1980b619c183221801730bbd0410",
        ),
        targets = listOf(
            AppTarget(version = "1.2.5.1228.03", versionCode = 50040024, minSdk = 24),
            AppTarget(version = "1.2.4.1214.03", versionCode = 50040023, minSdk = 23),
        ),
    )

    val MUSICOLET = Compatibility(
        name = "Musicolet",
        packageName = "in.krosbits.musicolet",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x65FFA0,
        signatures = setOf(
            "8a4d4121f541e3644c1fd1e5c3502eb4bea49792cafd26e600d413cd1f10851f",
        ),
        targets = listOf(AppTarget(version = "6.14.1 build540", versionCode = 54000, minSdk = 24)),
    )

    val MUSICOLET_CAST_PLUGIN = Compatibility(
        name = "Cast Plug-in for Musicolet",
        packageName = "in.krosbits.castplugin",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x44AF6D,
        signatures = setOf(
            "8a4d4121f541e3644c1fd1e5c3502eb4bea49792cafd26e600d413cd1f10851f",
        ),
        targets = listOf(AppTarget(version = "1.9", versionCode = 9, minSdk = 24)),
    )

    val MUSCLEWIKI = Compatibility(
        name = "MuscleWiki",
        packageName = "com.musclewiki.macro",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x264294,
        signatures = setOf("349b485d627caaf4498794ec066b43928bf8b8cc6c9de6410b2b5ba5643c6f93"),
        targets = listOf(
            AppTarget(version = "3.2.9", versionCode = 329023, minSdk = 26),
            AppTarget(version = "3.3.0", versionCode = 330001, minSdk = 26),
        ),
    )

    val MUSIC_CUTTER = Compatibility(
        name = "Music Cutter",
        packageName = "com.fragileheart.musiccutter",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "56f6734f534a924857d5a953092177f2b30b4f33c56a1bb0c7291d24e46a3286",
        ),
        targets = listOf(
            AppTarget(version = "3.7.1", versionCode = 295, minSdk = 26),
        ),
    )

    val MUSIXMATCH = Compatibility(
        name = "Musixmatch",
        packageName = "com.musixmatch.android.lyrify",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFA522E,
        signatures = setOf(
            "6696e2cf978935c637f52aaefe196760bc3d62b4ff92bcc5e3f7ed015a6d9b23",
        ),
        targets = listOf(AppTarget(version = "8.5.0", versionCode = 2026102201, minSdk = 24)),
    )

    val MUVIZ_WIDGETS = Compatibility(
        name = "Muviz Widgets",
        packageName = "com.sparkine.widgets",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF50614,
        signatures = setOf(
            "68050e20d07df18c28646c82840e03fbfaed377693997026f9d8904bf667f8a9",
        ),
        targets = listOf(
            AppTarget(version = "1.1.7.0", versionCode = 31, minSdk = 31),
            AppTarget(version = "1.1.8.0", versionCode = 32, minSdk = 31),
        ),
    )

    val MYMOVESET = Compatibility(
        name = "MyMoveset",
        packageName = "com.soulbreakers.mymoveset",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x9F1C3B,
        signatures = setOf(
            "43e77121ec866a36c6d70bdd70d7f2694011461cbf4cf8daad5d3992282ff429",
        ),
        targets = listOf(
            AppTarget(version = "1.5.0", versionCode = 17, minSdk = 24),
            AppTarget(version = "2.0.0", versionCode = 18, minSdk = 24),
        ),
    )

    val MYSCRIPT_MATH = Compatibility(
        name = "MyScript Math",
        packageName = "com.myscript.math",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFF1A1A,
        signatures = setOf(
            "405515fc77f1c69d3631d7fb0e63a848819b0bcfcd72c8cc14c91378b24b6fb4",
            "5f87e50754e55d725b5343bffbbb12fca88f5992118b2feb407e738178227cb1",
        ),
        targets = listOf(
            AppTarget(version = "2.0.2", versionCode = 2001960, minSdk = 26),
            AppTarget(version = "2.0.3", versionCode = 2001980, minSdk = 26),
        ),
    )

    val MYSCRIPT_NOTES = Compatibility(
        name = "MyScript Notes",
        packageName = "com.myscript.nebo",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x007FFD,
        signatures = setOf(
            "12645b76721993f0f3faf82dddecd6c96355260bf44d06ce6246caf2fcf3ada8",
        ),
        targets = listOf(
            AppTarget(version = "7.4.10", versionCode = 184211, minSdk = 26),
            AppTarget(version = "7.5.2", versionCode = 186261, minSdk = 26),
        ),
    )

    val MY_APK = Compatibility(
        name = "My APK",
        packageName = "com.andatsoft.myapk.fwa",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x5D3FC6,
        signatures = setOf(
            "3fa505df0e471b20b0bf0511cd05c0ecfa2fa53a9bbed6bf51886e1b7c0db90b",
        ),
        targets = listOf(AppTarget(version = "4.1.1", versionCode = 3231, minSdk = 26)),
    )

    val NARA_BABY = Compatibility(
        name = "Nara Baby",
        packageName = "com.naraorganics.nara",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFF5D01,
        signatures = setOf(
            "de6c7a92a739929e4a32b5a1e10b79c6e1b5bac0162e20453c1a6eb1c1b365c6",
        ),
        targets = listOf(
            AppTarget(version = "2.9.0", versionCode = 409, minSdk = 24),
            AppTarget(version = "2.10.0", versionCode = 414, minSdk = 24),
        ),
    )

    val NEETPREP = Compatibility(
        name = "NEETprep",
        packageName = "com.lernr.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xE5A020,
        signatures = setOf(
            "dd68677619d49bb48e69dbefc748488a3a7a70d1f0569de0e298e342d3354aa0",
        ),
        targets = listOf(AppTarget(version = "15.0.93", versionCode = 832, minSdk = 28)),
    )

    val NEETPREP_ESSENTIAL = Compatibility(
        name = "NEETprep Essential",
        packageName = "com.gooded.essential",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xE5A020,
        signatures = setOf(
            "205e64b5fc537e9d80d96da86cff1a4b57dec493691493d4abb46b19a93fe9b7",
        ),
        targets = listOf(AppTarget(version = "1.2.95", versionCode = 308, minSdk = 24)),
    )

    val NETWORK_ANALYZER = Compatibility(
        name = "Network Analyzer",
        packageName = "net.techet.netanalyzerlite.an",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x3B4A5C,
        signatures = setOf(
            "3961d83e6d20d3363e07c6fe330601ef6ece07d44cda2fe46a0048bc70eacdaf",
        ),
        targets = listOf(AppTarget(version = "5.1", versionCode = 19502, minSdk = 29)),
    )

    val NETWORK_MANAGER = Compatibility(
        name = "Network Manager",
        packageName = "com.eakteam.networkmanager.pro",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFFE105,
        signatures = setOf(
            "1cc857da28741d2960a535d146df3967dc60854cd21d1635d024850c17a2184f",
        ),
        targets = listOf(AppTarget(version = "32.0.1-PRO", versionCode = 3201, minSdk = 23)),
    )

    val NETWORKFLOW = Compatibility(
        name = "NetworkFlow",
        packageName = "com.evozi.network",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x11B2F9,
        signatures = setOf(
            "58d881e0c06db0d715cee5c281c84ccb571fc3a109ce5f05b796154c76c0748a",
        ),
        targets = listOf(
            AppTarget(version = "3.1.0", versionCode = 118, minSdk = 24),
            AppTarget(version = "3.2.0", minSdk = 24),
        ),
    )

    val NOTEIN = Compatibility(
        name = "Notein",
        packageName = "com.orion.notein.global",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0088FF,
        signatures = setOf(
            "740847519c431975924d4ea55d10ef2dad77d43c6565a9b6d3218c4c00c3279d",
        ),
        targets = listOf(
            AppTarget(version = "v2.1.80.0", versionCode = 423, minSdk = 26),
            AppTarget(version = "v2.1.107.0", versionCode = 434, minSdk = 26),
        ),
    )

    val NOTESNOOK = Compatibility(
        name = "Notesnook",
        packageName = "com.streetwriters.notesnook",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x008837,
        signatures = setOf(
            "23afc1f8ed5fbbd0852a37222ddce06f92927102f0126f996a5623f52774c690",
            "c10c44cdadb5e3c1dd0f6191bc12f0ca2c7521f2d62a672f4af1cfca9715213e",
        ),
        targets = listOf(
            AppTarget(version = "3.4.17", minSdk = 24),
            AppTarget(version = "3.4.18", minSdk = 24),
        ),
    )

    val OK = Compatibility(
        name = "OK",
        packageName = "ru.ok.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xEE8208,
        signatures = setOf("0bc473ae8f9488d0d610a3434880d11c198a81b91867a456ab373150e62d807e"),
        targets = listOf(
            AppTarget(version = "26.10.15", versionCode = 26101501, minSdk = 24),
            AppTarget(version = "26.12.17", versionCode = 26121702, minSdk = 24),
        ),
    )

    val OLDROLL = Compatibility(
        name = "OldRoll",
        packageName = "com.accordion.analogcam",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "3d5f8d5f5b5c618404377cf257f5646b401289ad8697f9d9b1324ac3d6485ac6",
        ),
        targets = listOf(
            AppTarget(version = "6.9.0", versionCode = 241, minSdk = 24),
            AppTarget(version = "7.0.0", versionCode = 243, minSdk = 24),
        ),
    )

    val ONE4HOME = Compatibility(
        name = "One4Home Launcher",
        packageName = "com.one4studio.one4home",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x596580,
        signatures = setOf(
            "5620d2344aa13b4fb30df6bb59df508839af348ad12f5e4f3b95fca02662b77b",
            "b87ed511109b159844ff23ab802e00d56ab9d94d1435d89edd32cf07b62551fa",
        ),
        targets = listOf(
            AppTarget(version = "0.5.359", versionCode = 671, minSdk = 29),
            AppTarget(version = "0.5.371", versionCode = 683, minSdk = 29),
        ),
    )

    val ONE_SEC = Compatibility(
        name = "one sec",
        packageName = "wtf.riedel.onesec",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf("2b775346be30d06dfd99abc150fbd1ceb15a506bd6ffb7040b50116382de1eda"),
        targets = listOf(
            AppTarget(version = "3.1.0", versionCode = 20910, minSdk = 32),
            AppTarget(version = "3.2.0", versionCode = 20913, minSdk = 29),
        ),
    )

    val ONE_WEATHER = Compatibility(
        name = "1Weather",
        packageName = "com.handmark.expressweather",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x089AED,
        signatures = setOf(
            "fdf0b5b94b447660951e9a02c1cc9b3a4f07331c82571a317668d94e2aab9727",
        ),
        targets = listOf(
            AppTarget(version = "13.1.0", versionCode = 130010, minSdk = 26),
            AppTarget(version = "12.9.3", versionCode = 120093, minSdk = 26),
        ),
    )

    val OPAL = Compatibility(
        name = "Opal",
        packageName = "com.withopal.opal",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        signatures = setOf(
            "e9b037f4be157ee608de6aa922cda5cdbe614633171cc94544c40f08e9509286",
        ),
        targets = listOf(
            AppTarget(version = "4.22.0", versionCode = 4022000, minSdk = 29),
            AppTarget(version = "4.25.0", versionCode = 4025000, minSdk = 29),
        ),
    )

    val OTO_MUSIC = Compatibility(
        name = "Oto Music",
        packageName = "com.piyush.music",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "4ed5c1eb146b2bdd01675d4ab73321159b810ef1825bc5459e315de8c20f2eeb",
        ),
        targets = listOf(AppTarget(version = "5.1.8", versionCode = 280050108, minSdk = 28)),
    )

    val OUTLOOK = Compatibility(
        name = "Outlook",
        packageName = "com.microsoft.office.outlook",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0078D4,
        signatures = setOf(
            "cc66de496bc68a04cfcdc4db906b602a1a3ee916af6c4b3e772ac2755190f50f",
        ),
        targets = listOf(
            AppTarget(version = "5.2649.2", versionCode = 72649146, minSdk = 30),
            AppTarget(version = "5.2649.3", versionCode = 72649147, minSdk = 30),
        ),
    )

    val OVERPEAK = Compatibility(
        name = "OverPeak",
        packageName = "com.rusergames.overpeak",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf(
            "84b0be4769aaed02350f36b21d180dd9c38e266ad45d6616d3d38383c5f75f28",
        ),
        targets = listOf(
            AppTarget(version = "0.71", versionCode = 5, minSdk = 25),
            AppTarget(version = "0.72", versionCode = 6, minSdk = 25),
        ),
    )

    val PATREON = Compatibility(
        name = "Patreon",
        packageName = "com.patreon.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf(
            "58474964025470a3b95e2a1e319079a787180878af8915f81a2d1e77683ae23a",
        ),
        targets = listOf(
            AppTarget(version = "126.49.0.14", versionCode = 249014, minSdk = 26),
            AppTarget(version = "126.51.0.15", versionCode = 251015, minSdk = 26),
        ),
    )

    val PCAPDROID = Compatibility(
        name = "PCAPdroid",
        packageName = "com.emanuelef.remote_capture",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x4527A0,
        signatures = setOf(
            "ac701125e653189b2bbaa78fba60c1136b88b8780078db0dc4257f019c81c9fe",
            "ca59622be5fed99a072a4b03e9a1aa05ac26354d3ffb1a2c7208cdd755463456",
        ),
        targets = listOf(AppTarget(version = "2.0.5", versionCode = 98, minSdk = 23)),
    )

    val PEPPER = Compatibility(
        name = "Pepper",
        packageName = "com.pepperdeals",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "92f1703507d8f73a6057fe1539abc30e30eb8fbcba42f8fc75a963164399e139",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val DEALABS = Compatibility(
        name = "Dealabs",
        packageName = "com.dealabs.apps.android",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "b71a36cae1728721f0bfe32a5a0865b071b305c9e39c46e656aa5d83dd1a4633",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val HOTUKDEALS = Compatibility(
        name = "HotUKDeals",
        packageName = "com.tippingcanoe.hukd",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "60be6f7d74bc074fe3bc0dae883ab4a8c5e3f1e98e7d5270510be65e296d71a0",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val MYDEALZ = Compatibility(
        name = "Mydealz",
        packageName = "com.tippingcanoe.mydealz",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "535f096cdd742686a530dcd0568fe5d97c8ca8cad1bb17059533f192637e7e01",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val PEPPER_NL = Compatibility(
        name = "Pepper NL",
        packageName = "com.tippingcanoe.peppernl",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "75b2ee12df7f528ca9aa9f327ee5f86c862387c6c4ba421130029cda4c532769",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val PEPPER_PL = Compatibility(
        name = "Pepper PL",
        packageName = "com.tippingcanoe.pepperpl",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "75b2ee12df7f528ca9aa9f327ee5f86c862387c6c4ba421130029cda4c532769",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val PEPPER_SE = Compatibility(
        name = "Pepper SE",
        packageName = "se.pepperdeals",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "5ec9c6dfdd3ecea8aa33fe48017ba26832b2e67390299a80e3f1025b972166d2",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val PIXEL_4D = Compatibility(
        name = "Pixel 4D Live Wallpapers",
        packageName = "helectronsoft.com.live.wallpaper.pixel4d",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "de23e444a2cd83eb80283694555c80e17423dc782bc275fffffbb57b99f200d8",
        ),
        targets = listOf(
            AppTarget(version = "3.4.12", versionCode = 475, minSdk = 26),
        ),
    )

    val PREISJAEGER = Compatibility(
        name = "Preisjäger",
        packageName = "com.preisjaeger",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "d13109e38f663b598e831a16c44fc5ff095ea7684730e94f09c2dbc50318fc31",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val PROMODESCUENTOS = Compatibility(
        name = "PromoDescuentos",
        packageName = "com.tippingcanoe.promodescuentos",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "75b2ee12df7f528ca9aa9f327ee5f86c862387c6c4ba421130029cda4c532769",
        ),
        targets = listOf(
            AppTarget(version = "8.22.05", versionCode = 82205, minSdk = 26),
            AppTarget(version = "8.23.02", versionCode = 82302, minSdk = 26),
        ),
    )

    val PEPPER_APPS = arrayOf(
        CHOLLOMETRO,
        DEALABS,
        HOTUKDEALS,
        MYDEALZ,
        PEPPER,
        PEPPER_NL,
        PEPPER_PL,
        PEPPER_SE,
        PREISJAEGER,
        PROMODESCUENTOS,
    )

    val PEPPEDIA = Compatibility(
        name = "PepPedia",
        packageName = "org.peppedia.peppedia",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0066FF,
        signatures = setOf(
            "424d734e4ef1c1dd966763caea3122028090c544c240fad0777b96bca629eee0",
        ),
        targets = listOf(AppTarget(version = "2.2.0", versionCode = 12, minSdk = 26)),
    )

    val PERPLEXITY = Compatibility(
        name = "Perplexity",
        packageName = "ai.perplexity.app.android",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x20808D,
        signatures = setOf(
            "b5c7a5c959b1626fb0e77bc5b72e8c394ab5c2671702a8ddf10b9bdbb0bf6d18",
        ),
        targets = listOf(
            AppTarget(version = "2.107.0", versionCode = 260688, minSdk = 26),
            AppTarget(version = "2.109.2", versionCode = 260697, minSdk = 26),
        ),
    )

    val PHONTO = Compatibility(
        name = "Phonto",
        packageName = "com.youthhr.phonto",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xCC0000,
        signatures = setOf(
            "8413f04fdba17b35b8f23bca582ef178c815476e7a21eaf38f2f9ae3a4adffeb",
        ),
        targets = listOf(AppTarget(version = "1.7.145", versionCode = 188, minSdk = 29)),
    )

    val PHOTONE = Compatibility(
        name = "Photone",
        packageName = "io.lightray.photone",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        signatures = setOf(
            "4f3a4b830ee2f3b8a79622949dbda2c2b159cb27a3c18d926672d1eaab96b88e",
        ),
        targets = listOf(
            AppTarget(version = "1.5.4", versionCode = 5624, minSdk = 24),
            AppTarget(version = "1.6.0", versionCode = 5729, minSdk = 24),
        ),
    )

    val PHOTO_EDITOR_PRO = Compatibility(
        name = "Photo Editor Pro",
        packageName = "photo.editor.photoeditor.photoeditorpro",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFA2A80,
        signatures = setOf(
            "868aa1a8470b4214e88a5c9e65a1dbe475a32e1da7a23079ba6e0be0bd50b621",
        ),
        targets = listOf(
            AppTarget(version = "1.823.268", versionCode = 268301, minSdk = 32),
            AppTarget(version = "1.842.271", versionCode = 271200, minSdk = 29),
        ),
    )

    val PERIOD_CALENDAR = Compatibility(
        name = "Period Tracker and Calendar",
        packageName = "com.lbrc.PeriodCalendar",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xE74779,
        signatures = setOf(
            "626c56a43dab2f279a257008783c7e752d1ad9ad46cfff9fd858ce68d3ff10ab",
        ),
        targets = listOf(
            AppTarget(version = "13.7.0", versionCode = 21307000, minSdk = 24),
            AppTarget(version = "13.8.0", versionCode = 21308000, minSdk = 24),
        ),
    )

    val PIXLR = Compatibility(
        name = "Pixlr",
        packageName = "com.pixlr.express",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0099CC,
        signatures = setOf(
            "a0b8e729cd652bbc754474e7e48b884704c5a3215e964e0900b6399a23b79e55",
        ),
        targets = listOf(
            AppTarget(version = "3.9.4", versionCode = 39400, minSdk = 29),
            AppTarget(version = "3.9.5", versionCode = 39500, minSdk = 28),
        ),
    )

    val PIXLR_DROPPING_DOODLE_DOTS = Compatibility(
        name = PIXLR.name!!,
        packageName = PIXLR.packageName!!,
        apkFileType = PIXLR.apkFileType,
        appIconColor = PIXLR.appIconColor,
        signatures = PIXLR.signatures,
        targets = PIXLR.targets.filterNot { it.version == "3.9.5" },
    )

    val PLAYER_PRO = Compatibility(
        name = "PlayerPro",
        packageName = "com.tbig.playerprotrial",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1C3024,
        signatures = setOf(
            "b47dd55fd8ae65646cffe81f8a2331f8329832b23f44e2c9ec9d752078fb95ca",
        ),
        targets = listOf(AppTarget(version = "6.2", versionCode = 260, minSdk = 24)),
    )

    val PLECO = Compatibility(
        name = "Pleco",
        packageName = "com.pleco.chinesesystem",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x005A94,
        signatures = setOf(
            "780a2a639a3ccb65621e0caccf18fa38c91f6cbf351d453742ebe2a114b09624",
        ),
        targets = listOf(
            AppTarget(version = "3.2.101", versionCode = 3460, minSdk = 28),
            AppTarget(version = "3.2.102", versionCode = 3468, minSdk = 28),
        ),
    )

    val POCKET_WHIP = Compatibility(
        name = "Pocket Whip",
        packageName = "com.greenstone.pocketwhip",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x232323,
        signatures = setOf(
            "27262c6f8cd7448c28622464a0f1b8ce6a848f087a131c229cc0d1846d9b0b5d",
        ),
        targets = listOf(AppTarget(version = "2.3", versionCode = 20, minSdk = 26)),
    )

    val PODCAST_REPUBLIC = Compatibility(
        name = "Podcast Republic",
        packageName = "com.itunestoppodcastplayer.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x5183DE,
        signatures = setOf(
            "d60c533725fa7d24d82e34977e2b54a62255eee11975b7594c78a878bcca4f53",
        ),
        targets = listOf(
            AppTarget(version = "26.11.28R", versionCode = 25146925, minSdk = 31),
            AppTarget(version = "26.12.28R", versionCode = 25146935, minSdk = 31),
        ),
    )

    val POE = Compatibility(
        name = "Poe",
        packageName = "com.poe.android",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        signatures = setOf(
            "099909df5cf774e2a55b3d35a352ac33931dd218969cfcc766e570ee74c5170f",
        ),
        targets = listOf(AppTarget(version = "a3.80.1", versionCode = 3080004, minSdk = 26)),
    )

    val POWERAMP_EQUALIZER = Compatibility(
        name = "Poweramp Equalizer",
        packageName = "com.maxmpz.equalizer",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1A1A1A,
        signatures = setOf(
            "f6355bdd54f8cedd64f9f6e9813bb0b55a2ac24b82b461e99f86db336ee64255",
        ),
        targets = listOf(
            AppTarget(version = "build-1033-bundle-play", versionCode = 1033004, minSdk = 28, isExperimental = true),
            AppTarget(version = "build-1035-bundle-play", versionCode = 1035009, minSdk = 28),
        ),
    )

    val PRAYER_TIMES = Compatibility(
        name = "Prayer Times and Qibla",
        packageName = "com.reworewo.prayertimes",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0E9567,
        signatures = setOf(
            "cd1f0d9a62d0479c4b71bbc4d519698269d6dc499d3953de7528087e515a1968",
        ),
        targets = listOf(AppTarget(version = "3.8.3", versionCode = 742, minSdk = 24)),
    )

    val PRAYER_TIMES_WEAR = Compatibility(
        name = "Prayer Times and Qibla",
        packageName = "com.reworewo.prayertimes",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0E9567,
        signatures = setOf(
            "cd1f0d9a62d0479c4b71bbc4d519698269d6dc499d3953de7528087e515a1968",
        ),
        targets = listOf(AppTarget(version = "1.3.2", versionCode = 717, minSdk = 26)),
        formFactor = FormFactor.WEARABLE,
    )

    val PRECISE_VOLUME = Compatibility(
        name = "Precise Volume 2.0 + Equalizer",
        packageName = "com.phascinate.precisevolume",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x4CDA8B,
        signatures = setOf(
            "7372a085bc227eb42d7dda76e9980f970fb4d5ebb9ac60df85bd9803069af66a",
        ),
        targets = listOf(AppTarget(version = "2.0.0-beta-17a", versionCode = 714, minSdk = 28)),
    )

    val PRIVACY_NOTES = Compatibility(
        name = "Privacy Notes",
        packageName = "app.privacynotes",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E40AF,
        signatures = setOf(
            "98a0bb5aaf694f6bea50adcb4a36d4b57a3c3e42f67aff08fbea4689696caa87",
        ),
        targets = listOf(
            AppTarget(version = "1.0.17", versionCode = 1000017, minSdk = 24),
            AppTarget(version = "1.0.95", versionCode = 1000095, minSdk = 24),
        ),
    )

    val PROTON_MAIL = Compatibility(
        name = "Proton Mail",
        packageName = "ch.protonmail.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6D4AFF,
        signatures = setOf(
            "dcc9439ec1a6c6a8d0203f3423ee42bcc8b970628e53cb73a0393f398dd5b853",
        ),
        targets = listOf(
            AppTarget(version = "7.12.14", versionCode = 19532, minSdk = 29),
            AppTarget(version = "7.12.16", versionCode = 19611, minSdk = 29),
        ),
    )

    val PROTON_AUTHENTICATOR = Compatibility(
        name = "Proton Authenticator",
        packageName = "proton.android.authenticator",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x6D4AFF,
        signatures = setOf(
            "dcc9439ec1a6c6a8d0203f3423ee42bcc8b970628e53cb73a0393f398dd5b853",
        ),
        targets = listOf(
            AppTarget(version = "1.3.10", versionCode = 10310372, minSdk = 27),
            AppTarget(version = "1.4.0", versionCode = 10400442, minSdk = 32),
        ),
    )

    val PROTON_PASS_FDROID = Compatibility(
        name = "Proton Pass (F-Droid)",
        packageName = "proton.android.pass.fdroid",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6D4AFF,
        signatures = setOf(
            "572c25048e6e6229bc0393619f7c640f8cbccf11d2ebf8b2fa7bc9a76363b812",
        ),
        targets = listOf(
            AppTarget(version = "1.41.5", versionCode = 14105000, minSdk = 27),
            AppTarget(version = "1.43.0", versionCode = 14300000, minSdk = 27),
        ),
    )

    val PROTON_PASS = Compatibility(
        name = "Proton Pass",
        packageName = "proton.android.pass",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x6D4AFF,
        signatures = setOf(
            "dcc9439ec1a6c6a8d0203f3423ee42bcc8b970628e53cb73a0393f398dd5b853",
        ),
        targets = listOf(
            AppTarget(version = "1.42.1", versionCode = 14201430, minSdk = 27),
            AppTarget(version = "1.43.0", versionCode = 14300433, minSdk = 27),
        ),
    )

    val PROTON_VPN = Compatibility(
        name = "Proton VPN",
        packageName = "ch.protonvpn.android",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x6D4AFF,
        signatures = setOf(
            "dcc9439ec1a6c6a8d0203f3423ee42bcc8b970628e53cb73a0393f398dd5b853",
        ),
        targets = listOf(
            AppTarget(version = "5.22.3.0", versionCode = 605220300, minSdk = 26),
            AppTarget(version = "5.22.38.0", versionCode = 605223800, minSdk = 26),
        ),
    )

    val PROTON_VPN_FDROID = Compatibility(
        name = "Proton VPN (F-Droid)",
        packageName = "ch.protonvpn.android.reproducible",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6D4AFF,
        signatures = setOf(
            "dcc9439ec1a6c6a8d0203f3423ee42bcc8b970628e53cb73a0393f398dd5b853",
        ),
        targets = listOf(
            AppTarget(version = "5.22.3.0", versionCode = 605220300, minSdk = 26),
            AppTarget(version = "5.22.38.0", versionCode = 605223800, minSdk = 26),
        ),
    )

    val PROTON_APPS = arrayOf(
        PROTON_AUTHENTICATOR,
        PROTON_MAIL,
        PROTON_PASS,
        PROTON_PASS_FDROID,
        PROTON_VPN,
        PROTON_VPN_FDROID,
    )

    val PSIPHON = Compatibility(
        name = "Psiphon",
        packageName = "com.psiphon3.subscription",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xF5A623,
        signatures = setOf(
            "76dbef15f67726d451a12359b8579c0d7a9f635d526aa37424df131632f17810",
        ),
        targets = listOf(
            AppTarget(version = "2.5.13", versionCode = 509, minSdk = 24),
            AppTarget(version = "2.5.18", versionCode = 514, minSdk = 24),
        ),
    )

    val PUBLIC = Compatibility(
        name = "Public",
        packageName = "com.cardfeed.video_public",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xEA1A1A,
        signatures = setOf(
            "38687807198e57d53bef507efdc11a6f9bf19bf7c7643b89650edff812ba2c00",
        ),
        targets = listOf(
            AppTarget(version = "3.4.5", versionCode = 9070845, minSdk = 24),
            AppTarget(version = "3.4.7", versionCode = 9070847, minSdk = 24),
        ),
    )

    val PUNTO = Compatibility(
        name = "Punto",
        packageName = "com.meloni.punto.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x2B63F4,
        signatures = setOf(
            "35aadd63b8ec3c333b0ab71828afdf279e115bda7524d5147eba30339292f104",
        ),
        targets = listOf(
            AppTarget(version = "8.1", versionCode = 53, minSdk = 24),
            AppTarget(version = "9.0", versionCode = 54, minSdk = 24),
        ),
    )

    val PYDROID = Compatibility(
        name = "Pydroid 3",
        packageName = "ru.iiec.pydroid3",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3776AB,
        signatures = setOf(
            "51e9dd37a2a6ac1efa2f3fe597d483f394ddcb75a96f5f8babd29998311f6718",
        ),
        targets = listOf(
            AppTarget(version = "8.6_arm64", versionCode = 1133, minSdk = 23),
            AppTarget(version = "8.72_arm64", versionCode = 1136, minSdk = 23),
        ),
    )

    val IIEC_APPS = arrayOf(CXXDROID, JVDROID, PYDROID)

    val QUICK_CURSOR = Compatibility(
        name = "Quick Cursor",
        packageName = "com.quickcursor",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x95585D,
        signatures = setOf(
            "137c725e8407123e717393db8559382f96677fcbab153624603796a98ae71250",
        ),
        targets = listOf(
            AppTarget(version = "3.4.3", versionCode = 275, minSdk = 24),
            AppTarget(version = "3.5.0", versionCode = 277, minSdk = 24),
        ),
    )

    val QUITZILLA = Compatibility(
        name = "Quitzilla",
        packageName = "com.despdev.quitzilla",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF15257,
        signatures = setOf(
            "728cd6661d238d304dd411327793b999c5f3cad04d06ad438cd8caf338d50b05",
        ),
        targets = listOf(AppTarget(version = "3.0.2", versionCode = 67, minSdk = 28)),
    )

    val QURANIFY = Compatibility(
        name = "Quranify",
        packageName = "com.mchutov.Quranify",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x141414,
        signatures = setOf(
            "6832f51be89158c630aa9a166c10781f2f68fc3bf1ef1e776e4fa2c218f0010d",
        ),
        targets = listOf(
            AppTarget(version = "2.4.0", versionCode = 85, minSdk = 33),
            AppTarget(version = "2.4.1", versionCode = 92, minSdk = 33),
        ),
    )

    val RATEGLANCE = Compatibility(
        name = "RateGlance",
        packageName = "com.sry.rateglance",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0D192C,
        signatures = setOf(
            "b865be2e0fb2fe30724931b1faaaf0d6114c7864ecbf103a106cd2fdc6e2ea3b",
        ),
        targets = listOf(
            AppTarget(version = "1.19.3", versionCode = 328, minSdk = 26),
            AppTarget(version = "1.19.4", versionCode = 330, minSdk = 26),
        ),
    )

    val RADIO_JAVAN = Compatibility(
        name = "Radio Javan",
        packageName = "com.radiojavan.androidradio",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE31A1A,
        signatures = setOf("9ed9acdad7d1e0b3eb51e1e06cccdef979624cb3b6bc18fddcf7165e36b06c44"),
        targets = listOf(
            AppTarget(version = "11.24.0", versionCode = 477, minSdk = 32),
            AppTarget(version = "11.27.0", versionCode = 485, minSdk = 32),
        ),
    )

    val RAINDROP = Compatibility(
        name = "Raindrop.io",
        packageName = "io.raindrop.raindropio",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x1988E0,
        signatures = setOf("ddd75c66578654d085424804cb27c7b6e04fd36616045bfee140d9756ffca563"),
        targets = listOf(
            AppTarget(version = "4.8.1", versionCode = 8699018, minSdk = 24),
            AppTarget(version = "4.8.3", versionCode = 8699020, minSdk = 24),
        ),
    )

    val REDREADER = Compatibility(
        name = "RedReader",
        packageName = "org.quantumbadger.redreader",
        apkFileType = ApkFileType.APK,
        signatures = setOf("d9496a86f995087879f41199986a6d36c19306ac90dbd1e0793f3ab1981f3744"),
        targets = listOf(AppTarget(version = "1.27", versionCode = 119, minSdk = 21)),
    )

    val REDREADER_ALPHA = Compatibility(
        name = "RedReader Alpha",
        packageName = "org.quantumbadger.redreaderalpha",
        apkFileType = ApkFileType.APK,
        signatures = setOf("3d2114ecae1f36d6d88f42780131848f9b50a7645b9e7daa72c6d65e32988123"),
        targets = listOf(AppTarget(version = "Alpha 375", versionCode = 10375, minSdk = 21)),
    )

    val REDREADER_APPS = arrayOf(REDREADER, REDREADER_ALPHA)

    val READERA = Compatibility(
        name = "ReadEra",
        packageName = "org.readera",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x0061BD,
        signatures = setOf(
            "a3b29668ba532a0ceb0c61392a026ab9534278ba2248fdb6130a6326c21bb852",
        ),
        targets = listOf(
            AppTarget(version = "26.11.06+2360", versionCode = 2360, minSdk = 23),
            AppTarget(version = "26.12.04+2380", versionCode = 2380, minSdk = 23),
        ),
    )

    val REALME_LINK = Compatibility(
        name = "Realme Link",
        packageName = "com.realme.link",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x3575C4,
        signatures = setOf(
            "eb8d65ac4944a775c9995855d0ec61ef53c1eee12db3588057f80e0f27623bb7",
        ),
        targets = listOf(AppTarget(version = "5.8.811.2814", versionCode = 530214, minSdk = 33)),
    )

    val RESPRITE = Compatibility(
        name = "Resprite",
        packageName = "com.fengeon.resprite_desktop",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xD070B0,
        signatures = setOf("4b7b35ef333631ef03f56308df5eecaf87db75c227fd3675b12e04c36b2c0ce7"),
        targets = listOf(
            AppTarget(version = "1.33.1", versionCode = 313, minSdk = 24),
        ),
    )

    val RIDMIK_KEYBOARD = Compatibility(
        name = "Ridmik Keyboard",
        packageName = "ridmik.keyboard",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x037238,
        signatures = setOf("f5f1ac10f17936cfa2da8f8073b6065e3341feca502c04014b8f6d08852ef881"),
        targets = listOf(
            AppTarget(version = "20.0.0", versionCode = 336, minSdk = 23),
            AppTarget(version = "21.1.0", versionCode = 347, minSdk = 23),
        ),
    )

    val RINGTONE_MAKER = Compatibility(
        name = "Ringtone Maker",
        packageName = "ringtonemaker.musiccutter.customringtones.freeringtonemaker",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x243ECA,
        signatures = setOf(
            "010beed294280c08688eb91719cff9b89fbd7d12a7ba4a27cfd255fb185533fd",
        ),
        targets = listOf(AppTarget(version = "1.02.04.1124", versionCode = 10169, minSdk = 24)),
    )

    val MAY_BULLET_JOURNAL = Compatibility(
        name = "May: Beautiful Bullet Journal",
        packageName = "com.azeravn.bulletjournal",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF2CF7F,
        signatures = setOf("89c58e85cc8fa88481577d6c237043f975c44765ef98f622385ecafac2f9694c"),
        targets = listOf(AppTarget(version = "1.0.216", versionCode = 216, minSdk = 24)),
    )

    val RISE = Compatibility(
        name = "RISE Sleep Tracker",
        packageName = "com.risesci.nyx",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x8E58FF,
        signatures = setOf(
            "b306d030cfac46c9ae5ab545fd50e2e326e7a69db1604531abe1bfe7affda15d",
        ),
        targets = listOf(
            AppTarget(version = "Android V1.79.4", versionCode = 1793822252, minSdk = 26),
            AppTarget(version = "Android V1.79.5", versionCode = 1795548828, minSdk = 26),
        ),
    )

    val RPG_COMPANION = Compatibility(
        name = "RPG Companion App",
        packageName = "com.blastervla.rpgcompanion.rpg_companion_app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x070707,
        signatures = setOf(
            "9248b7abc56459b483ba330545ddee47cf28df6b93ddddb624c48575d28173de",
        ),
        targets = listOf(AppTarget(version = "1.6.0", versionCode = 44, minSdk = 24)),
    )

    val RUBBER_BANDS = Compatibility(
        name = "Rubber Bands",
        packageName = "app.rubberbands.fit",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFD8700,
        signatures = setOf(
            "e66839d12891cbd85c2e662a9b715d8a30ffea48432a0e1c14d4f839349dd7dd",
        ),
        targets = listOf(
            AppTarget(version = "3.22", versionCode = 309, minSdk = 26),
            AppTarget(version = "4.0", versionCode = 310, minSdk = 26),
        ),
    )

    val SERIALIZD = Compatibility(
        name = "Serializd",
        packageName = "com.serializdmobile",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x44BBA4,
        signatures = setOf(
            "497a36a272a57be44383a0d2f21c532c968ea9d0e6b93ae66afd53c1d3aefa55",
        ),
        targets = listOf(
            AppTarget(version = "1.1002", versionCode = 1994, minSdk = 24),
            AppTarget(version = "1.1003", versionCode = 1995, minSdk = 24),
        ),
    )

    val SHAHID = Compatibility(
        name = "MBC Shahid",
        packageName = "net.mbc.shahid",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x01CD91,
        signatures = setOf(
            "74cacd21c9b4949fbf4840992052dacb9e45fdd9da10134404f238a9d38318ae",
        ),
        targets = listOf(
            AppTarget(version = "8.14.0", versionCode = 4470, minSdk = 28),
            AppTarget(version = "8.15.0", versionCode = 4471, minSdk = 28),
        ),
    )

    val SHEYTOON = Compatibility(
        name = "Sheytoon",
        packageName = "com.triovent.datingapp",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x01EBFA,
        signatures = setOf(
            "82b7283e0421735bf62ff3dc9890695b9cfc0b1b1696e48318c931c5cf6a9c7c",
        ),
        targets = listOf(AppTarget(version = "6.8", versionCode = 3034, minSdk = 26)),
    )

    val SHOTSY = Compatibility(
        name = "Shotsy - GLP-1 Tracker",
        packageName = "com.shotsy.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x2D5D7A,
        signatures = setOf(
            "1d312e6fdcfd39ca384d76b343f12c181975c2f76018220e4ae9ae0ec08b3f8e",
        ),
        targets = listOf(AppTarget(version = "2.9.0", versionCode = 152, minSdk = 26)),
    )

    val SHOWLY = Compatibility(
        name = "Showly",
        packageName = "com.michaldrabik.showly2",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF44336,
        signatures = setOf(
            "2bc4414d63ced4faa2bfbc3ff1155d4c705ce567973b7198b416f27604f895e4",
        ),
        targets = listOf(
            AppTarget(version = "3.72.0", versionCode = 843, minSdk = 28),
            AppTarget(version = "3.73.0", versionCode = 844, minSdk = 28),
        ),
    )

    val SHOWLY_OSS = Compatibility(
        name = "Showly OSS",
        packageName = "com.michaldrabik.showly_oss",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF44336,
        signatures = setOf("291fea652771500dcc4874fbed98662bf50b958f37b7cbc2b521de459efc1133"),
        targets = listOf(AppTarget(version = "3.28.0", versionCode = 625, minSdk = 23)),
    )

    val SHREDDIT = Compatibility(
        name = "Shreddit",
        packageName = "com.palmtronix.shreddit.v1",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xDE3829,
        signatures = setOf("f67c414aed24542c8deb5ca8d70861abcf215c5f2d7cfad1edd38c22524c9fdc"),
        targets = listOf(AppTarget(version = "5.56.261125", versionCode = 102, minSdk = 24)),
    )

    val SHTTPS_MARKETLESS = Compatibility(
        name = "SHTTPS Marketless",
        packageName = "com.phlox.simpleserver.marketless",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x004D46,
        signatures = setOf(
            "872a79aa71a501d4ca5be37addba5b6f8f958d58220b74799151df424ae831f0",
        ),
        targets = listOf(
            AppTarget(version = "3.4.7", versionCode = 84, minSdk = 26),
            AppTarget(version = "3.5.0", versionCode = 86, minSdk = 26),
        ),
    )

    val SIMKL_LISTS = Compatibility(
        name = "Simkl Lists",
        packageName = "com.simkl.lists",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x181818,
        signatures = setOf("ba2337cc82c5096bd64b74b728aa0aefee3e20808454744fcabb851fd02cb601"),
        targets = listOf(AppTarget(version = "1.6.1", versionCode = 106001, minSdk = 26)),
    )

    val SIMPLE_CALENDAR = Compatibility(
        name = "Simple Calendar",
        packageName = "com.simplemobiletools.calendar",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "6427443f0d9e3934f86275fdfbaefbe4ecf77ce5f8df94ef22392facb4151ce0",
        ),
        targets = listOf(
            AppTarget(version = "6.1.6", versionCode = 241, minSdk = 26),
        ),
    )

    val SIMPLE_CAMERA = Compatibility(
        name = "Simple Camera",
        packageName = "com.simplemobiletools.camera",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "385aa3d9a95f231ba8d09d62c2f6a6befa42121a0dc3a7c60f21675b0a50614e",
        ),
        targets = listOf(
            AppTarget(version = "6.1.1", versionCode = 112, minSdk = 29),
        ),
    )

    val SIMPLE_CONTACTS = Compatibility(
        name = "Simple Contacts",
        packageName = "com.simplemobiletools.contacts",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "98cc6bef10cf53a79ade855846d27cd9984b578d01e526c80ece547bc2d5a059",
        ),
        targets = listOf(
            AppTarget(version = "6.1.5.1", versionCode = 135, minSdk = 26),
        ),
    )

    val SIMPLE_FILE_MANAGER = Compatibility(
        name = "Simple File Manager",
        packageName = "com.simplemobiletools.filemanager",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "72ce71148e87ccf2efd504e78e56fdd65c1c49ce9e787b5c06e7c99f39fd2dc0",
        ),
        targets = listOf(
            AppTarget(version = "5.4.8", versionCode = 142, minSdk = 26),
        ),
    )

    val SIMPLE_FLASHLIGHT = Compatibility(
        name = "Simple Flashlight",
        packageName = "com.simplemobiletools.flashlight",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "c5762587d908c1c1c3e5156df76db3cda4b04402bdf6c37d3662a3c2cf2110e3",
        ),
        targets = listOf(
            AppTarget(version = "6.1.3", versionCode = 126, minSdk = 26),
        ),
    )

    val SIMPLE_GALLERY = Compatibility(
        name = "Simple Gallery",
        packageName = "com.simplemobiletools.gallery",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "22adf97b856d9ad92e1372d8de2ef7f35b4b8150058c22b546f800d4186720ba",
        ),
        targets = listOf(
            AppTarget(version = "6.1.16", versionCode = 370, minSdk = 26),
        ),
    )

    val SIMPLE_MUSIC_PLAYER = Compatibility(
        name = "Simple Music Player",
        packageName = "com.simplemobiletools.musicplayer",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "3666ce53d6402e9a343903a4c2b975d054032b95bd63eebfc101715b64dab73b",
        ),
        targets = listOf(
            AppTarget(version = "6.1.3", versionCode = 188, minSdk = 23),
        ),
    )

    val SIMPLE_VOICE_RECORDER = Compatibility(
        name = "Simple Voice Recorder",
        packageName = "com.simplemobiletools.voicerecorder",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "45b349aee24ddcade7b4112ec0956a77532fb7d2807edfd4e0b3efc629dab4be",
        ),
        targets = listOf(
            AppTarget(version = "6.1.6.1", versionCode = 111, minSdk = 26),
        ),
    )

    val SIRO = Compatibility(
        name = "Siro: Data Usage Monitor",
        packageName = "com.mosh.siro",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x006982,
        signatures = setOf("5bd6aceece3f9529a827bfc0fa6477758084c43a32957acaff8fa7eaae068e37"),
        targets = listOf(AppTarget(version = "3.0.1", versionCode = 100, minSdk = 29)),
    )

    val SNAPSEED = Compatibility(
        name = "Snapseed",
        packageName = "com.niksoftware.snapseed",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x20C776,
        signatures = setOf("3d12cc11f4c4be82235f70f90469be0b9c9629aec5fcb949cb32b1fa375bfc3e"),
        targets = listOf(AppTarget(version = "4.2.6.1046503647", versionCode = 1913877, minSdk = 30)),
    )

    val SPIKE_STATS = Compatibility(
        name = "Spike Stats - Valorant Tracker",
        packageName = "crocusgames.com.spikestats",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0xAE4B54,
        signatures = setOf("baace0920be433094133183417b0773e30147b34555d68e94b45c727a29ed149"),
        targets = listOf(AppTarget(version = "1.0.554", versionCode = 54, minSdk = 24)),
    )

    val SQCOM = Compatibility(
        name = "SQCOM",
        packageName = "com.sqcom.shangqing",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x4880F8,
        signatures = setOf(
            "a931de7526cdbb08051147215c8283266f53a54ac26ac1b41d1e9d943a6a5b59",
        ),
        targets = listOf(AppTarget(version = "1.1.0", versionCode = 1001000, minSdk = 26)),
    )

    val STEEZY = Compatibility(
        name = "STEEZY",
        packageName = "co.steezy.app",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0E7AFE,
        signatures = setOf(
            "72222080cdb4e8e9ef66d0ac120b85c52ef223815bae6c1a07d2b11cd373722e",
        ),
        targets = listOf(AppTarget(version = "5.23.0", versionCode = 299, minSdk = 24)),
    )

    val STORYWISE = Compatibility(
        name = "Storywise",
        packageName = "com.storywise.storywise",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xD9543D,
        signatures = setOf(
            "a8434fb26c0ef24c8bffe4cca13ad81322adfb580854db3a7adf7ee783a60512",
        ),
        targets = listOf(
            AppTarget(version = "1.0.3", versionCode = 34, minSdk = 24),
            AppTarget(version = "1.0.5", versionCode = 38, minSdk = 24),
        ),
    )

    val SYGIC = Compatibility(
        name = "Sygic",
        packageName = "com.sygic.aura",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1E90FF,
        signatures = setOf(
            "982d28261c4cbcc2ff8c9ce397d66af80150a0f4e684aed8eef328c0af169019",
        ),
        targets = listOf(
            AppTarget(version = "26.7.2-123554", versionCode = 272607020, minSdk = 26),
            AppTarget(version = "26.8.1-124997", versionCode = 272608010, minSdk = 26),
        ),
    )

    val SYMFONIUM = Compatibility(
        name = "Symfonium",
        packageName = "app.symfonik.music.player",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE22728,
        signatures = setOf(
            "dc5cf52ed4390dbe5c35418dcb5e67d466058fba53f26c9dbe2e42f6ea029e62",
        ),
        targets = listOf(
            AppTarget(version = "15.1.0", versionCode = 127812, minSdk = 26),
            AppTarget(version = "16.0.0", minSdk = 26),
            AppTarget(version = "15.1.0 TV", versionCode = 227812, minSdk = 26),
            AppTarget(version = "16.0.0 TV", versionCode = 227964, minSdk = 26),
        ),
    )

    val TERABOX = Compatibility(
        name = "TeraBox",
        packageName = "com.dubox.drive",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x226DF6,
        signatures = setOf(
            "b75fd2b70084d7e0813b8f74dd74b62ab79b2aa0ce1372331a1841bd88eed993",
        ),
        targets = listOf(
            AppTarget(version = "4.31.0", versionCode = 714, minSdk = 23),
            AppTarget(version = "4.32.5", versionCode = 716, minSdk = 23),
        ),
    )

    val THREEWAY = Compatibility(
        name = "3way",
        packageName = "app.threesome.dating",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0xFF5B66,
        signatures = setOf(
            "5f7a94bcfa985d974a41a58899a6b5f1481d266fd82d7dae904d83d9e3f60415",
        ),
        targets = listOf(AppTarget(version = "3.1.0", versionCode = 1053, minSdk = 26)),
    )

    val TORALABS_APK_EXTRACTOR = Compatibility(
        name = "Apk Extractor",
        packageName = "com.toralabs.apkextractor",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0063B3,
        signatures = setOf(
            "2313780964665e41bea67ef127d11eb74630c63b1fa1c071e4c6620ff35e7f60",
        ),
        targets = listOf(AppTarget(version = "6.0.2", versionCode = 60, minSdk = 21)),
    )

    val TRADINGVIEW = Compatibility(
        name = "TradingView",
        packageName = "com.tradingview.tradingviewapp",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x131722,
        signatures = setOf(
            "44f047fc6b34b0ba0c491f825bb4e43770d2bc941220d290a70f3a8467aed601",
        ),
        targets = listOf(
            AppTarget(version = "1.20.87.2.1002610", versionCode = 1002610, minSdk = 26),
            AppTarget(version = "1.20.89.0.1002655", versionCode = 1002655, minSdk = 29),
        ),
    )

    val TRAINLINE = Compatibility(
        name = "Trainline",
        packageName = "com.thetrainline",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A88F,
        signatures = setOf(
            "4e1540c4fea723e6bca69abefb7f1b32b36836e7a0e1ff198960b98cc65e0896",
        ),
        targets = listOf(
            AppTarget(version = "443.0.0.186294", versionCode = 1286294, minSdk = 26),
            AppTarget(version = "445.0.0.187228", versionCode = 1287228, minSdk = 26),
        ),
    )

    val TRANSPARENT_CLOCK = Compatibility(
        name = "Transparent clock & weather",
        packageName = "com.droid27.transparentclockweather",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0050A1,
        signatures = setOf(
            "297e4716a4c6bc8814cd699dc0bf0bb9834fca22719676856d004b658339181f",
        ),
        targets = listOf(AppTarget(version = "9.19.0", versionCode = 1433, minSdk = 24)),
    )

    val TUNNELDOOM_VPN = Compatibility(
        name = "TunnelDOOM VPN",
        packageName = "com.tunneldoom.http",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf(
            "12704504f5711f22d78ee436f38baeb90557c2fa72c4dfb281c766f59800461d",
        ),
        targets = listOf(
            AppTarget(version = "4.3.8", versionCode = 438, minSdk = 24),
            AppTarget(version = "4.4.1", versionCode = 441, minSdk = 24),
        ),
    )

    val ULTIMEA = Compatibility(
        name = "ULTIMEA",
        packageName = "com.dynanic.ultimea",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x4A1C9B,
        signatures = setOf(
            "36987ec86e2b19ec63ff1cb1108de901d43d6ea74844a7f68f76fab74e5f73e7",
        ),
        targets = listOf(
            AppTarget(version = "1.4.4", versionCode = 495, minSdk = 26),
            AppTarget(version = "1.4.5", versionCode = 520, minSdk = 26),
        ),
    )

    val ULTIMATE_GUITAR = Compatibility(
        name = "Ultimate Guitar",
        packageName = "com.ultimateguitar.tabs",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x141417,
        signatures = setOf(
            "47448c666caa451f8e5febb3b69262081f4d495405bda9a4f22d079febbfaef8",
        ),
        targets = listOf(AppTarget(version = "7.3.38", versionCode = 4009339, minSdk = 29)),
    )

    val UTORRENT = Compatibility(
        name = "µTorrent",
        packageName = "com.utorrent.client",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x0A191F,
        signatures = setOf(
            "9f45df3b66b8cbba1edb84c8a87d6fbc9a8edd822fcc1b0fd4a8ab27fdd16a97",
        ),
        targets = listOf(AppTarget(version = "8.3.20", versionCode = 7733, minSdk = 24)),
    )

    val VIDEO_EDITOR = Compatibility(
        name = "Video Editor",
        packageName = "videoeditor.videomaker.videoeditorforyoutube",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xFF9800,
        signatures = setOf(
            "97c78f212f647fc96059ef8b81f239bc047be8f285ae59486a53a5e1ed09349a",
        ),
        targets = listOf(AppTarget(version = "1.631.200.I", versionCode = 200, minSdk = 26)),
    )

    val VIDEO_MP3_CONVERTER = Compatibility(
        name = "Video MP3 Converter",
        packageName = "com.fundevs.app.mediaconverter",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        signatures = setOf(
            "f487cb84eefaf8dbd507bf5d31827969901608319c8790d670144f8bab6b9802",
        ),
        targets = listOf(
            AppTarget(version = "2.8.1", versionCode = 321, minSdk = 21),
            AppTarget(version = "2.8.2", minSdk = 21),
        ),
    )

    val U_DICTIONARY = Compatibility(
        name = "U Dictionary",
        packageName = "com.youdao.hindict",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE8442F,
        signatures = setOf(
            "544b87c75e50d264962b1379931af73c85a75f7416ec3672d4afb261e553eb6c",
        ),
        targets = listOf(AppTarget(version = "6.7.7", versionCode = 405, minSdk = 24)),
    )

    val UPTCL = Compatibility(
        name = "UPTCL",
        packageName = "com.ufoneselfcare",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF58220,
        signatures = setOf(
            "9ea10f551f0670ad451dd99fbdfafe7d45dda2addce3f2bdd1bec9d50ee99539",
        ),
        targets = listOf(
            AppTarget(version = "11.0.42", versionCode = 224, minSdk = 23),
            AppTarget(version = "11.0.41", versionCode = 220, minSdk = 23),
        ),
    )

    val VIBER = Compatibility(
        name = "Viber",
        packageName = "com.viber.voip",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x7360F2,
        signatures = setOf(
            "6e9857865c0d4568e02ef76dc838ed282a3d24b12c7027b3926190d99b42fe09",
        ),
        targets = listOf(
            AppTarget(version = "29.11.2.0", versionCode = 1291102, minSdk = 23),
            AppTarget(version = "29.9.0.0", versionCode = 1290900, minSdk = 23),
        ),
    )

    val VLLO = Compatibility(
        name = "VLLO",
        packageName = "com.darinsoft.vimo",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF02050,
        signatures = setOf(
            "eb63e8cb2226e33c60d969edca722f782774fbe1927d260018282b8da9074b5b",
        ),
        targets = listOf(
            AppTarget(version = "14.0.2", versionCode = 140002, minSdk = 29),
        ),
    )

    val VOCAT = Compatibility(
        name = "VoCat - My Own Vocabulary",
        packageName = "kr.co.devstory.vocat",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x2D363F,
        signatures = setOf("a0e89e1d2a45c1897186beccee98a7e6a9a1aaae335e20d97b80ad3f208b2820"),
        targets = listOf(
            AppTarget(version = "5.2.4", versionCode = 339, minSdk = 24),
            AppTarget(version = "5.3.2", versionCode = 350, minSdk = 24),
        ),
    )

    val VOLUME_BOOSTER = Compatibility(
        name = "Volume Booster for Android",
        packageName = "com.abrar.volumeboost",
        apkFileType = ApkFileType.APKS,
        signatures = setOf(
            "684cd4985bf76f31d1b1821e2a854d8e49f6fbf5625b7243b7fda2bf8e6be3a2",
        ),
        targets = listOf(
            AppTarget(version = "13.3.12", versionCode = 878, minSdk = 26),
        ),
    )

    val ZIPOAPPS_APPS = arrayOf(
        COLOR_WIDGETS,
        DRAWING_PAD_LITE,
        EDGE_LIGHTING_BORDERLIGHT,
        FONTS_AA,
        MUSIC_CUTTER,
        PIXEL_4D,
        SIMPLE_CALENDAR,
        SIMPLE_CAMERA,
        SIMPLE_CONTACTS,
        SIMPLE_FILE_MANAGER,
        SIMPLE_FLASHLIGHT,
        SIMPLE_GALLERY,
        SIMPLE_MUSIC_PLAYER,
        SIMPLE_VOICE_RECORDER,
        VOLUME_BOOSTER,
    )

    val VPNIFY = Compatibility(
        name = "vpnify",
        packageName = "com.vpn.free.hotspot.secure.vpnify",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x0A84FF,
        signatures = setOf("6a0e2299884977821273e9b69252bc9f53aad9621dd911336b569872cb2b5707"),
        targets = listOf(
            AppTarget(version = "2.3.2", minSdk = 24),
            AppTarget(version = "2.3.3", minSdk = 24),
        ),
    )

    val VPN_SUPER = Compatibility(
        name = "VPN Super Unlimited Proxy",
        packageName = "com.free.vpn.super.hotspot.open",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x007DFF,
        signatures = setOf(
            "bc875fdc241ce53e99e5353cf1cf188e0fb56492d2482cce2f53da60b332348a",
        ),
        targets = listOf(
            AppTarget(version = "2.36.0", versionCode = 23600, minSdk = 29),
            AppTarget(version = "2.38.0", versionCode = 23800, minSdk = 29),
        ),
    )

    val WALLMAA = Compatibility(
        name = "Wallmaa",
        packageName = "com.wallmaa.minimal.wallpapers",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf("2da8b29136b6eb1735c32d87d56722bbd374ad8781119914bd7443adb64b0b0d"),
        targets = listOf(AppTarget(version = "1.0.4", versionCode = 25, minSdk = 24)),
    )

    val WALP = Compatibility(
        name = "WalP",
        packageName = "com.stresscodes.wallp",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xA346FC,
        signatures = setOf("dbb4adaa10cdf28ae38d36ffe3b11f5f6d30506c79f0e59e702a113b0e93a361"),
        targets = listOf(AppTarget(version = "10.2.6", versionCode = 174, minSdk = 32)),
    )

    val WALPY = Compatibility(
        name = "Walpy - Wallpapers",
        packageName = "com.feresr.walpy",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf("7803f0ba465a6a9ec88aa23a28b6bde7b900f714546708739ba06474364eb05a"),
        targets = listOf(AppTarget(version = "3.1.7", versionCode = 317, minSdk = 24)),
    )

    val WATCH_IT = Compatibility(
        name = "WATCH IT",
        packageName = "com.watchit.vod",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xE0AF32,
        signatures = setOf("bc5f2a6254cb58ce31b43b4d1efb1b257c3ed0576f32568ca30bc4536cbdd01a"),
        targets = listOf(AppTarget(version = "5.30.0", versionCode = 1037, minSdk = 21)),
    )

    val WATTPAD = Compatibility(
        name = "Wattpad",
        packageName = "wp.wattpad",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFF500A,
        signatures = setOf(
            "012de45837d20561255a02bbc22334c1f681d01b366fe31bef418baf535903ef",
            "f7ba978c6edac0fd7152784f358a3331c27653f7c221bb13ff9cad83aa03b8e1",
        ),
        targets = listOf(
            AppTarget(version = "11.45.0", versionCode = 3846, minSdk = 24),
            AppTarget(version = "11.46.0", versionCode = 3847, minSdk = 24),
        ),
    )

    val WEATHER24 = Compatibility(
        name = "weather24",
        packageName = "com.wetter.androidclient",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFBBF31,
        signatures = setOf("0d4facb5aedccec85e26512473ca51d63d8b415059d4ce8b0a387e0ba8b32f04"),
        targets = listOf(AppTarget(version = "2.78.2", versionCode = 1515278200, minSdk = 24)),
    )

    val WEEKLY_CALENDAR = Compatibility(
        name = "Weekly Calendar",
        packageName = "net.brilliantseasons.weeklycalendar_notes",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x485870,
        signatures = setOf("42d2a4f0468ba93535e9de150346f8ca4d9b1183d45b843cbd57e9ea724a4f1b"),
        targets = listOf(AppTarget(version = "1.31", versionCode = 39, minSdk = 28)),
    )

    val WIDGET_PRO = Compatibility(
        name = "Widget Pro",
        packageName = "com.ayman.widget",
        apkFileType = ApkFileType.APKS_REQUIRED,
        signatures = setOf("9b95aee94b0d6494905a5b82c0a0855a73f427e319e721b094d45aec5309ec85"),
        targets = listOf(AppTarget(version = "4.0.2", versionCode = 146, minSdk = 24)),
    )

    val WONDER_WEEKS = Compatibility(
        name = "The Wonder Weeks - Baby Leaps",
        packageName = "org.twisevictory.apps.ex",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xF0B429,
        signatures = setOf("6b1b2d4f4413f31968919a47d6670fc0526f432e46d34bde9d9fcdb096f1a783"),
        targets = listOf(
            AppTarget(version = "14.0.3", versionCode = 1630, minSdk = 24),
            AppTarget(version = "14.1.0", versionCode = 2031, minSdk = 24),
        ),
    )

    val WHAT3WORDS = Compatibility(
        name = "what3words",
        packageName = "com.what3words.android",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x0A3049,
        signatures = setOf(
            "5a18dc1e9dc2d3f3c752555fe5ec840ee11d7ac236cfe2b4c8b24669caa63412",
        ),
        targets = listOf(
            AppTarget(version = "5.11", versionCode = 30662, minSdk = 25),
            AppTarget(version = "5.12", versionCode = 30679, minSdk = 25),
        ),
    )

    val WORD_FINDER = Compatibility(
        name = "Word Finder",
        packageName = "com.uluza.wordmachine.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xE3CFA7,
        signatures = setOf("1c234bee3611389c3a4f22c8838aa7014c36ffad0c530db87b7c379d7a2353e5"),
        targets = listOf(AppTarget(version = "2.4.1+fdc365c4", versionCode = 40000001, minSdk = 24)),
    )

    val WRITE_IT = Compatibility(
        name = "Write It! - Learn Languages",
        packageName = "com.jernung.writeit.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x42A5F5,
        signatures = setOf("6e0b1e86b7fccf5923919e2be9a58f25b29566f8daf224b8f75997b2d8e1f64b"),
        targets = listOf(
            AppTarget(version = "2026.11.7", versionCode = 20261107, minSdk = 24),
            AppTarget(version = "2026.12.5", versionCode = 20261205, minSdk = 24),
        ),
    )

    val XPLORE = Compatibility(
        name = "X-plore File Manager",
        packageName = "com.lonelycatgames.Xplore",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFFDD00,
        signatures = setOf(
            "d46cd5fa44ae52141346da0e2c21d0cea7c6e0587b1ee5ad121d909031efec57",
        ),
        targets = listOf(
            AppTarget(version = "4.56.06", versionCode = 45606, minSdk = 29),
            AppTarget(version = "4.54.00", versionCode = 45400, minSdk = 26),
        ),
    )

    val YANOSIK = Compatibility(
        name = "Yanosik",
        packageName = "pl.neptis.yanosik.mobi.android",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x00A99D,
        signatures = setOf(
            "5447ddeefa77b9897fd3755c225899a0cbfb61a959f04fc949870808aceb52e6",
        ),
        targets = listOf(AppTarget(version = "26.10.0", versionCode = 6012223, minSdk = 28)),
    )

    val XTREAM_PLAYER = Compatibility(
        name = "Xtream Player",
        packageName = "me.aap.fermatamod.dear.google.why.bingo2.rec",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x7392A6,
        signatures = setOf(
            "54eff60e74a11da72c81ddf4001c548f66f316747e164310539256e965e3e429",
        ),
        targets = listOf(
            AppTarget(version = "2.0.10", versionCode = 625, minSdk = 28),
            AppTarget(version = "2.6.22", versionCode = 864, minSdk = 28),
        ),
    )

    val YI_IOT = Compatibility(
        name = "Yi iot",
        packageName = "com.yunyi.smartcamera",
        apkFileType = ApkFileType.XAPK_REQUIRED,
        appIconColor = 0x38D880,
        signatures = setOf(
            "176126c3eff9d5e80d90cdc01afd3ca32c5125ec6df71f71fae83dfeca4f4283",
        ),
        targets = listOf(
            AppTarget(version = "5.2.2_20261124", versionCode = 3804, minSdk = 24),
            AppTarget(version = "5.2.3_20261208", versionCode = 3805, minSdk = 24),
        ),
    )

    val YUKA = Compatibility(
        name = "Yuka",
        packageName = "io.yuka.android",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x6AC259,
        signatures = setOf(
            "a7e3c4a612680186937b02e7b89574d5fd62798b8cb668973992fa89f6198fcb",
        ),
        targets = listOf(AppTarget(version = "5.9.1", versionCode = 882, minSdk = 24)),
    )

    val ZARCHIVER = Compatibility(
        name = "ZArchiver",
        packageName = "ru.zdevs.zarchiver",
        apkFileType = ApkFileType.APK,
        signatures = setOf("7727f2807764c3499b9a2c3ff804505dd7468b117feb005804efc78659544db2"),
        targets = listOf(AppTarget(version = "1.0.10", versionCode = 101035, minSdk = 14)),
    )

    val ZFONT = Compatibility(
        name = "zFont 3 - Emoji & Font Changer",
        packageName = "com.htetznaing.zfont2",
        apkFileType = ApkFileType.APKS,
        signatures = setOf("01bc57167a131b7fe889075d993d1b77797d3c99382b167a1170ab05678fa043"),
        targets = listOf(
            AppTarget(version = "3.9.2.2", versionCode = 93, minSdk = 23),
            AppTarget(version = "3.9.2.5-sideload", versionCode = 96, minSdk = 24),
        ),
    )

    val ZERO_CLEANER = Compatibility(
        name = "Zero Cleaner: clear cache",
        packageName = "com.redsoft.zerocleaner",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x9B2A35,
        signatures = setOf("c9989cb30014e4e3cc58781ec5151369aadab6b326aeab0ebb60cdc8f5ce7b1d"),
        targets = listOf(AppTarget(version = "26.11.1", versionCode = 49, minSdk = 26)),
    )

    val USA_VPN = Compatibility(
        name = "USA VPN",
        packageName = "vpn.usa_tap2free",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x413C6B,
        signatures = setOf(
            "b52d663c4612475b293ca0ec4ca84e00da9c77d55a28cc655ba2dd4bf33ae9fb",
        ),
        targets = listOf(AppTarget(version = "1.176", versionCode = 176, minSdk = 24)),
    )

    val VPN_INDIA = Compatibility(
        name = "VPN India",
        packageName = "india.vpn_tap2free",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x479C1E,
        signatures = setOf(
            "efa80db96fc21e9c6345584d3fab947c4cde2838937463d6fdd402c9458898c0",
        ),
        targets = listOf(AppTarget(version = "1.175", versionCode = 175, minSdk = 24)),
    )

    val GROUND_NEWS = Compatibility(
        name = "Ground News",
        packageName = "com.checkitt",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x111111,
        signatures = setOf("2d064f962bf658ca5a445219e9fb3e1afbc4fcf9592148d011f8b638ec9e6507"),
        targets = listOf(
            AppTarget(version = "5.3.0", versionCode = 1239, minSdk = 24),
            AppTarget(version = "5.4.0", versionCode = 1248, minSdk = 24),
        ),
    )

    val GRAMMARLY = Compatibility(
        name = "Grammarly",
        packageName = "com.grammarly.android.keyboard",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x027E6F,
        signatures = setOf("e89da9a7a69d24a9934f2cdf9637a5ab3425e01786c8f3c75fdc2514c016f14b"),
        targets = listOf(AppTarget(version = "2.128.0", versionCode = 20128000, minSdk = 29)),
    )

    val GRAPH_MESSENGER = Compatibility(
        name = "Graph Messenger",
        packageName = "ir.ilmili.telegraph",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xB6D790,
        signatures = setOf("e7d5ad736aeecd2fe237679e4deaf2a40bb32fc07837fe48778a5b41c0418862"),
        targets = listOf(
            AppTarget(version = "13.4.6.3", versionCode = 74241, minSdk = 23),
            AppTarget(version = "13.2.2.2", versionCode = 73051, minSdk = 23),
        ),
    )

    val NEXTDOOR = Compatibility(
        name = "Nextdoor",
        packageName = "com.nextdoor",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1B8751,
        signatures = setOf(
            "6b0039757b3666404626f2d606ee17b56ad47770f5aebad2d7b7326882190dbd",
            "8c9c1bb5ffab26c1d2e7b0132ed74d58b11898b336c090133d8968e50192a448",
        ),
        targets = listOf(
            AppTarget(version = "5.41.7", versionCode = 1255074, minSdk = 26),
            AppTarget(version = "5.42.5", versionCode = 1255393, minSdk = 26),
        ),
    )

    val MAGIC_POSER = Compatibility(
        name = "Magic Poser",
        packageName = "com.magicposernew",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x9AE2FF,
        signatures = setOf("1e101132b6b3882107bfe0c58477162afb87ea0c60553a4daabb29720c2377b0"),
        targets = listOf(AppTarget(version = "3.1", versionCode = 623, minSdk = 28)),
    )

    val BUBBLE_LEVEL = Compatibility(
        name = "Bubble Level",
        packageName = "net.androgames.level",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xCCDA0B,
        signatures = setOf("7afb234fdd5dac943bbc53d302fde74193a93b7030be93bbab378ae7c84419ca"),
        targets = listOf(AppTarget(version = "12.0.1", versionCode = 12001, minSdk = 24)),
    )

    val IPTV_SMART_PLAYER = Compatibility(
        name = "IPTV Smart Player",
        packageName = "com.iptv.smart.player",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x000000,
        signatures = setOf("02be9735a2924e55e7e4ddae08fd002dd5ce04ab7609fac3a8727093ed16692a"),
        targets = listOf(AppTarget(version = "3.1.1", versionCode = 59, minSdk = 29)),
    )

    val SMART_VOICE_RECORDER = Compatibility(
        name = "Smart Voice Recorder",
        packageName = "com.andrwq.recorder",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x272727,
        signatures = setOf("dcdfc193ea3da7231081b2c9951df8e79574b40646a50cac4268fd1314ccd30d"),
        targets = listOf(AppTarget(version = "14.1", versionCode = 65, minSdk = 29)),
    )

    val METRONOME_BEATS = Compatibility(
        name = "Metronome Beats",
        packageName = "com.andymstone.metronome",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x8BBF4F,
        signatures = setOf("4f5250a5e86f7fbb2a08cc61d1f368ddce6d4113bb410bc63a2a00fc8d79ec7d"),
        targets = listOf(AppTarget(version = "7.7.2", versionCode = 191, minSdk = 23)),
    )

    val RDIO_SCANNER = Compatibility(
        name = "Rdio Scanner",
        packageName = "solutions.saubeo.rdioScanner",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1F33D7,
        signatures = setOf("b5e7ddcf1ed5de3b51eee7dffeee88b4ff2aadb4db4663b5608d35a1c5ee962e"),
        targets = listOf(AppTarget(version = "1.15.5", versionCode = 231, minSdk = 24)),
    )

    val PRECISEQ = Compatibility(
        name = "PrecisEQ",
        packageName = "com.yokodev.preciseqpro",
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0x1B1B1B,
        signatures = setOf("9e99cb87c674aff06b8b5ee9c38e643c5f1429dfa0c3584ca0c99fa82da77b81"),
        targets = listOf(AppTarget(version = "0.9.6", versionCode = 53, minSdk = 30)),
    )
}
