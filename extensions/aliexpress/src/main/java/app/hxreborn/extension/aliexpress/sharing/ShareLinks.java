/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.aliexpress.sharing;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hxreborn.extension.aliexpress.PatchSettings;

@SuppressWarnings("unused")
public final class ShareLinks {

    private static final Pattern PRODUCT_LINK = Pattern
        .compile("(?:https?:)?//(?:[\\w-]+\\.)*aliexpress\\.[a-z.]+/(?:[^/?#]+/)*(?:item|i)/(?:[^/?#]+/)?(\\d+)\\.html"
                + "(?:[?#].*)?");

    private ShareLinks() {
    }

    public static String sanitizeIfEnabled(String serverLink, ShareContent content) {
        return PatchSettings.sanitizeSharingLinks() ? sanitize(serverLink, content) : serverLink;
    }

    static String sanitize(String serverLink, ShareContent content) {
        String openedLink = content.patch_getContentUrl();
        String productLink = productLink(openedLink);
        if (productLink == null) {
            return serverLink;
        }
        content.patch_setContent(replaceLinks(content.patch_getContent(), productLink, serverLink, openedLink));
        content.patch_setOriginalContent(
                replaceLinks(content.patch_getOriginalContent(), productLink, serverLink, openedLink));
        return productLink;
    }

    static String productLink(String link) {
        if (link == null) {
            return null;
        }
        Matcher matcher = PRODUCT_LINK.matcher(link);
        return matcher.matches() ? "https://www.aliexpress.com/item/" + matcher.group(1) + ".html" : null;
    }

    private static String replaceLinks(String text, String productLink, String... links) {
        if (text == null) {
            return null;
        }
        String replaced = text;
        for (String link : links) {
            if (link != null && !link.isEmpty()) {
                replaced = replaced.replace(link, productLink);
            }
        }
        return replaced;
    }

}
