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
package app.hxreborn.extension.outlook.summarize.chat;

public enum ChatFailure {

    NOT_CONFIGURED,

    INVALID_URL,

    KEY_UNREADABLE,

    INVALID_KEY,

    CLEARTEXT_NOT_ALLOWED,

    REDIRECT,

    KEY_REQUIRED,

    UNAUTHORIZED,

    FORBIDDEN,

    NO_CREDIT,

    RATE_LIMITED,

    NOT_FOUND,

    PROVIDER_ERROR,

    TIMEOUT,

    UNREACHABLE,

    HOST_NOT_FOUND,

    TOO_LARGE,

    MALFORMED_REPLY,

    OUT_OF_TOKENS,

    EMPTY_REPLY,

    CANCELLED

}
