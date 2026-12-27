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
package app.hxreborn.extension.deepseek.localapi.server;

public final class HttpStatus {

    public static final int OK = 200;

    public static final int BAD_REQUEST = 400;

    public static final int UNAUTHORIZED = 401;

    public static final int FORBIDDEN = 403;

    public static final int NOT_FOUND = 404;

    public static final int METHOD_NOT_ALLOWED = 405;

    public static final int REQUEST_TIMEOUT = 408;

    public static final int LENGTH_REQUIRED = 411;

    public static final int CONTENT_TOO_LARGE = 413;

    public static final int UNSUPPORTED_MEDIA_TYPE = 415;

    public static final int EXPECTATION_FAILED = 417;

    public static final int TOO_MANY_REQUESTS = 429;

    public static final int HEADERS_TOO_LARGE = 431;

    public static final int INTERNAL_ERROR = 500;

    public static final int NOT_IMPLEMENTED = 501;

    public static final int BAD_GATEWAY = 502;

    public static final int UNAVAILABLE = 503;

    public static final int GATEWAY_TIMEOUT = 504;

    public static final int VERSION_NOT_SUPPORTED = 505;

    private HttpStatus() {
    }

    static String reason(int status) {
        switch (status) {
            case OK:
                return "OK";
            case BAD_REQUEST:
                return "Bad Request";
            case UNAUTHORIZED:
                return "Unauthorized";
            case FORBIDDEN:
                return "Forbidden";
            case NOT_FOUND:
                return "Not Found";
            case METHOD_NOT_ALLOWED:
                return "Method Not Allowed";
            case REQUEST_TIMEOUT:
                return "Request Timeout";
            case LENGTH_REQUIRED:
                return "Length Required";
            case CONTENT_TOO_LARGE:
                return "Content Too Large";
            case UNSUPPORTED_MEDIA_TYPE:
                return "Unsupported Media Type";
            case EXPECTATION_FAILED:
                return "Expectation Failed";
            case TOO_MANY_REQUESTS:
                return "Too Many Requests";
            case HEADERS_TOO_LARGE:
                return "Request Header Fields Too Large";
            case INTERNAL_ERROR:
                return "Internal Server Error";
            case NOT_IMPLEMENTED:
                return "Not Implemented";
            case BAD_GATEWAY:
                return "Bad Gateway";
            case UNAVAILABLE:
                return "Service Unavailable";
            case GATEWAY_TIMEOUT:
                return "Gateway Timeout";
            case VERSION_NOT_SUPPORTED:
                return "HTTP Version Not Supported";
            default:
                return "";
        }
    }

}
