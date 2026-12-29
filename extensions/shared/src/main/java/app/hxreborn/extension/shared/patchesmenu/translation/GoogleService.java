/*
 * Copyright 2026 Morphe.
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from MorpheApp/morphe-manager:
 * https://github.com/MorpheApp/morphe-manager/commit/158e4305bad40e2424e165a9df6d3a767cb88f72
 * Commit 158e4305bad40e2424e165a9df6d3a767cb88f72 (2026-12-27),
 * app/src/main/java/app/morphe/manager/domain/translation/ContentTranslator.kt
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.shared.patchesmenu.translation;

enum GoogleService {

    DICTIONARY("https://clients5.google.com/translate_a/t?client=dict-chrome-ex&sl=en&tl="),

    GTX("https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&dt=t&tl=");

    final String urlPrefix;

    GoogleService(String urlPrefix) {
        this.urlPrefix = urlPrefix;
    }

}
