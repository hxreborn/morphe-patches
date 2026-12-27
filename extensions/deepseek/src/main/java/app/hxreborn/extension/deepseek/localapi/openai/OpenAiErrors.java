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
package app.hxreborn.extension.deepseek.localapi.openai;

import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.server.HttpResponse;
import app.hxreborn.extension.deepseek.localapi.server.HttpStatus;

public final class OpenAiErrors {

    private static final String INVALID_REQUEST_TYPE = "invalid_request_error";

    private static final String AUTHENTICATION_TYPE = "authentication_error";

    private static final String PERMISSION_TYPE = "permission_error";

    private static final String RATE_LIMIT_TYPE = "rate_limit_error";

    private static final String API_TYPE = "api_error";

    private static final String INVALID_KEY_CODE = "invalid_api_key";

    private static final String SIGNED_OUT_MESSAGE = "DeepSeek is signed out on this phone. Open DeepSeek and sign in.";

    private static final String VERIFICATION_MESSAGE = "DeepSeek asks for a captcha, so Local API is paused. Open "
            + "DeepSeek on the phone, send a message, solve the captcha, then switch Local API off and on.";

    private static final long SECOND_MS = 1000L;

    private static final long DEFAULT_RETRY_AFTER_MS = 30_000L;

    private OpenAiErrors() {
    }

    public static HttpResponse missingKey() {
        return unauthorized("No API key was sent. Send the header Authorization: Bearer followed by the key from "
                + "DeepSeek's Local API page.");
    }

    public static HttpResponse wrongKey() {
        return unauthorized("The API key is wrong. Copy it again from DeepSeek's Local API page.");
    }

    public static HttpResponse foreignHost() {
        return response(new ErrorShape(HttpStatus.FORBIDDEN, PERMISSION_TYPE, "foreign_host"),
                "The Host header must name 127.0.0.1.");
    }

    public static HttpResponse crossOrigin() {
        return response(new ErrorShape(HttpStatus.FORBIDDEN, PERMISSION_TYPE, "cross_origin"),
                "Requests from web pages are not allowed.");
    }

    static HttpResponse unknownPath() {
        return response(new ErrorShape(HttpStatus.NOT_FOUND, INVALID_REQUEST_TYPE, "unknown_url"),
                "This path does not exist. Use GET /v1/models or POST /v1/chat/completions.");
    }

    static HttpResponse wrongMethod(String allowedMethods) {
        return response(new ErrorShape(HttpStatus.METHOD_NOT_ALLOWED, INVALID_REQUEST_TYPE, "method_not_allowed"),
                "This path only accepts " + allowedMethods + ".")
            .withHeader("Allow", allowedMethods);
    }

    static HttpResponse unsupportedMediaType() {
        return response(
                new ErrorShape(HttpStatus.UNSUPPORTED_MEDIA_TYPE, INVALID_REQUEST_TYPE, "unsupported_media_type"),
                "The Content-Type must be application/json.");
    }

    static HttpResponse failure(ChatFailure failure) {
        HttpResponse response = response(shapeOf(failure.kind), messageOf(failure));
        if (!canRetryHelp(failure.kind)) {
            response = response.withHeader("x-should-retry", "false");
        }
        long retryAfterMs = retryAfterMs(failure, response.status);
        if (retryAfterMs <= 0L) {
            return response;
        }
        long wholeSeconds = retryAfterMs / SECOND_MS;
        long retryAfterSeconds = (retryAfterMs % SECOND_MS != 0L) ? wholeSeconds + 1L : wholeSeconds;
        return response.withHeader("Retry-After", Long.toString(retryAfterSeconds));
    }

    static String failureJson(ChatFailure failure) {
        return json(shapeOf(failure.kind), messageOf(failure));
    }

    private static boolean canRetryHelp(FailureKind kind) {
        return !needsUser(kind) && kind != FailureKind.TIMEOUT;
    }

    private static boolean needsUser(FailureKind kind) {
        return kind == FailureKind.SIGNED_OUT || kind == FailureKind.VERIFICATION_NEEDED;
    }

    private static long retryAfterMs(ChatFailure failure, int status) {
        if (needsUser(failure.kind)) {
            return 0L;
        }
        boolean temporary = status == HttpStatus.TOO_MANY_REQUESTS || status == HttpStatus.UNAVAILABLE;
        return (failure.retryAfterMs <= 0L && temporary) ? DEFAULT_RETRY_AFTER_MS : failure.retryAfterMs;
    }

    private static HttpResponse unauthorized(String message) {
        return response(new ErrorShape(HttpStatus.UNAUTHORIZED, AUTHENTICATION_TYPE, INVALID_KEY_CODE), message)
            .withHeader("WWW-Authenticate", "Bearer");
    }

    private static String messageOf(ChatFailure failure) {
        switch (failure.kind) {
            case SIGNED_OUT:
                return SIGNED_OUT_MESSAGE;
            case VERIFICATION_NEEDED:
                return VERIFICATION_MESSAGE;
            default:
                return failure.getMessage();
        }
    }

    private static HttpResponse response(ErrorShape shape, String message) {
        return HttpResponse.json(shape.status, json(shape, message));
    }

    private static String json(ErrorShape shape, String message) {
        JSONObject error = new JsonFields().with("message", (message != null) ? message : "The request failed.")
            .with("type", shape.type)
            .with("param", JSONObject.NULL)
            .with("code", shape.code)
            .json();
        return new JsonFields().with("error", error).json().toString();
    }

    private static ErrorShape shapeOf(FailureKind kind) {
        switch (kind) {
            case INVALID_REQUEST:
                return new ErrorShape(HttpStatus.BAD_REQUEST, INVALID_REQUEST_TYPE, "invalid_request");
            case UNKNOWN_MODEL:
                return new ErrorShape(HttpStatus.NOT_FOUND, INVALID_REQUEST_TYPE, "model_not_found");
            case SIGNED_OUT:
                return new ErrorShape(HttpStatus.UNAVAILABLE, API_TYPE, "deepseek_signed_out");
            case VERIFICATION_NEEDED:
                return new ErrorShape(HttpStatus.UNAVAILABLE, API_TYPE, "deepseek_verification_needed");
            case NO_NETWORK:
                return new ErrorShape(HttpStatus.UNAVAILABLE, API_TYPE, "no_network");
            case RATE_LIMITED:
                return new ErrorShape(HttpStatus.TOO_MANY_REQUESTS, RATE_LIMIT_TYPE, "rate_limit_exceeded");
            case UPSTREAM_BUSY:
                return new ErrorShape(HttpStatus.UNAVAILABLE, API_TYPE, "server_busy");
            case QUEUE_FULL:
                return new ErrorShape(HttpStatus.TOO_MANY_REQUESTS, RATE_LIMIT_TYPE, "queue_full");
            case TIMEOUT:
                return new ErrorShape(HttpStatus.GATEWAY_TIMEOUT, API_TYPE, "timeout");
            case CANCELLED:
                return new ErrorShape(HttpStatus.UNAVAILABLE, API_TYPE, "cancelled");
            case UPSTREAM_ERROR:
                return new ErrorShape(HttpStatus.BAD_GATEWAY, API_TYPE, "upstream_error");
            case UNAVAILABLE:
            default:
                return new ErrorShape(HttpStatus.UNAVAILABLE, API_TYPE, "unavailable");
        }
    }

}
