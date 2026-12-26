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
package app.hxreborn.extension.keepa.wishlist;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import android.content.Context;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.text.format.DateUtils;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class SyncText {

    private static final String SEPARATOR = ", ";

    private static final String SENTENCE_SEPARATOR = ". ";

    private final Context context;

    SyncText(Context context) {
        this.context = context;
    }

    String products(Wishlist list) {
        String site = AmazonSite.name(list.domain);
        return (list.products > 0)
                ? site + SEPARATOR + text("hx_keepa_wishlist_products", "products: %1$d", list.products) : site;
    }

    String percent(int percent) {
        return text("hx_keepa_wishlist_percent", "%1$d%%", percent);
    }

    String reading(int products) {
        return text("hx_keepa_wishlist_reading", "Reading the list, products: %1$d", products);
    }

    String adding(int added, int total) {
        return text("hx_keepa_wishlist_adding", "Adding to Keepa, %1$d of %2$d", added, total);
    }

    String time(long time) {
        if (DateUtils.isToday(time)) {
            return text("hx_keepa_wishlist_today", "Today %1$s",
                    DateFormat.getTimeFormat(this.context).format(new Date(time)));
        }
        return DateUtils.formatDateTime(this.context, time, DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_ABBREV_ALL);
    }

    String result(SyncResult result) {
        String counts = counts(result);
        String reason = reason(result.status);
        if (reason.isEmpty()) {
            return counts.isEmpty() ? text("hx_keepa_wishlist_no_changes", "No changes") : counts;
        }
        return counts.isEmpty() ? reason : counts + SENTENCE_SEPARATOR + reason;
    }

    private String counts(SyncResult result) {
        List<String> parts = new ArrayList<>();
        if (result.added > 0) {
            parts.add(text("hx_keepa_wishlist_added", "%1$d added", result.added));
        }
        if (result.removed > 0) {
            parts.add(text("hx_keepa_wishlist_removed", "%1$d removed", result.removed));
        }
        if (result.unknown > 0) {
            parts.add(text("hx_keepa_wishlist_unknown", "%1$d not on Keepa", result.unknown));
        }
        if (result.left > 0) {
            parts.add(text("hx_keepa_wishlist_left", "%1$d left", result.left));
        }
        return TextUtils.join(SEPARATOR, parts);
    }

    String linkRefusal(SyncStatus status) {
        if (status == SyncStatus.LIST_EMPTY || status == SyncStatus.AMAZON_SIGN_IN) {
            return text("hx_keepa_wishlist_link_unreadable",
                    "This list cannot be read. If it is private, sign in to Amazon in Browse and choose it there");
        }
        return reason(status);
    }

    private String reason(SyncStatus status) {
        switch (status) {
            case LIMIT_REACHED:
                return text("hx_keepa_wishlist_limit_reached", "Keepa tracking limit reached");
            case RATE_LIMITED:
                return text("hx_keepa_wishlist_rate_limited", "Keepa asks to wait. Try again later");
            case AMAZON_SIGN_IN:
                return text("hx_keepa_wishlist_sign_in", "Amazon asks you to sign in. Nothing changed");
            case AMAZON_CAPTCHA:
                return text("hx_keepa_wishlist_captcha", "Amazon shows a captcha. Nothing changed");
            case LIST_EMPTY:
                return text("hx_keepa_wishlist_empty", "The list is empty or private. Nothing changed");
            case LIST_UNREADABLE:
                return text("hx_keepa_wishlist_unreadable", "Amazon did not show the full list. Nothing changed");
            case KEEPA_SIGNED_OUT:
                return text("hx_keepa_wishlist_keepa_signed_out", "Sign in to Keepa first");
            case KEEPA_FAILED:
                return text("hx_keepa_wishlist_keepa_failed", "Keepa did not answer. Try again");
            case STOPPED:
                return text("hx_keepa_wishlist_stopped", "Stopped");
            default:
                return "";
        }
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.context, name, english, arguments);
    }

}
