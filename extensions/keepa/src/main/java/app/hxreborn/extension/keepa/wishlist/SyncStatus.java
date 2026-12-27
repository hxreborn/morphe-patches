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

enum SyncStatus {

    DONE, LIMIT_REACHED, RATE_LIMITED, AMAZON_SIGN_IN, AMAZON_CAPTCHA, LIST_EMPTY, LIST_UNREADABLE, KEEPA_SIGNED_OUT,
    KEEPA_FAILED, STOPPED;

    boolean isComplete() {
        return this == DONE || this == LIMIT_REACHED || this == LIST_EMPTY;
    }

    boolean opensAmazon() {
        return this == AMAZON_SIGN_IN || this == AMAZON_CAPTCHA || this == LIST_EMPTY;
    }

}
