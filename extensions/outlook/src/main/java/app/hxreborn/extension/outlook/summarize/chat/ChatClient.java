/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.outlook.summarize.chat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import app.hxreborn.extension.outlook.BuildConfig;
import app.hxreborn.extension.outlook.settings.PatchSettings;
import app.hxreborn.extension.outlook.summarize.message.PlainText;
import app.hxreborn.extension.outlook.summarize.provider.KeyState;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderEndpoint;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;

final class ChatClient implements ChatCall {

    static final int MAX_SUCCESS_BODY_BYTES = 2 * 1024 * 1024;

    static final int MAX_STREAM_BODY_BYTES = 16 * 1024 * 1024;

    static final int MAX_EVENT_LINE_BYTES = 1024 * 1024;

    static final int MAX_EVENT_DATA_CHARS = MAX_EVENT_LINE_BYTES;

    static final int MAX_ERROR_BODY_BYTES = 32 * 1024;

    static final int MAX_MODEL_LIST_BYTES = 4 * 1024 * 1024;

    static final int MAX_ANSWER_CHARS = 32_000;

    static final int MODEL_LIST_TIMEOUT_MS = 10_000;

    static final String REDACTED_KEY = "[API key]";

    static final String REDACTED_QUERY_VALUE = "<redacted>";

    private static final int CONNECT_TIMEOUT_MS = 15_000;

    private static final int READ_TIMEOUT_MS = 120_000;

    private static final int PROVIDER_MESSAGE_MAX_CHARS = 300;

    private static final int READ_BUFFER_BYTES = 8 * 1024;

    private static final int MAX_RETRY_AFTER_DIGITS = 9;

    private static final int HTTP_SUCCESS_MIN = 200;

    private static final int HTTP_SUCCESS_MAX = 299;

    private static final int HTTP_REDIRECT_MIN = 300;

    private static final int HTTP_REDIRECT_MAX = 399;

    private static final int HTTP_UNAUTHORIZED = 401;

    private static final int HTTP_PAYMENT_REQUIRED = 402;

    private static final int HTTP_FORBIDDEN = 403;

    private static final int HTTP_NOT_FOUND = 404;

    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    private static final byte LINE_FEED = '\n';

    private static final byte CARRIAGE_RETURN = '\r';

    private static final char END_OF_INPUT = 0;

    private static final String JSON_TYPE = "application/json";

    private static final String EVENT_STREAM_TYPE = "text/event-stream";

    private static final String STREAM_ACCEPT = EVENT_STREAM_TYPE + ", " + JSON_TYPE;

    private static final String DATA_NAME = "data";

    private static final String DATA_FIELD = DATA_NAME + ":";

    private static final String DONE_MARKER = "[DONE]";

    private static final String BYTE_ORDER_MARK = "\uFEFF";

    private static final String HOST_HEADER = "Host";

    private static final String SESSION_HEADER = "x-opencode-session";

    private static final String USER_AGENT = "hxreborn-outlook-summary/" + BuildConfig.BUNDLE_VERSION;

    private static final int MIN_HIDDEN_QUERY_VALUE_CHARS = 8;

    private static final String INSUFFICIENT_QUOTA = "insufficient_quota";

    private static final String CLOSER_THREAD_NAME = "hxOutlookSummaryClose";

    private static final List<String> RECORDED_RESPONSE_HEADERS = Arrays.asList("Content-Type", "Content-Length",
            "Retry-After");

    private static final long NANOS_PER_MILLI = 1_000_000L;

    private final ProviderConfig config;

    private final int connectTimeoutMs;

    private final int readTimeoutMs;

    private final Executor closer;

    private final AddressResolver resolver;

    private final ConnectionOpener opener;

    private final Object connectionLock = new Object();

    private boolean cancelled;

    private HttpURLConnection activeConnection;

    private Exchange exchange;

    private long exchangeStartedAt;

    ChatClient(ProviderConfig config) {
        this(config, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
    }

    ChatClient(ProviderConfig config, int connectTimeoutMs, int readTimeoutMs) {
        this(config, connectTimeoutMs, readTimeoutMs, (task) -> new Thread(task, CLOSER_THREAD_NAME).start());
    }

    ChatClient(ProviderConfig config, int connectTimeoutMs, int readTimeoutMs, Executor closer) {
        this(config, connectTimeoutMs, readTimeoutMs, closer, InetAddress::getAllByName);
    }

    ChatClient(ProviderConfig config, int connectTimeoutMs, int readTimeoutMs, Executor closer,
            AddressResolver resolver) {
        this(config, connectTimeoutMs, readTimeoutMs, closer, resolver,
                (target) -> target.openConnection(Proxy.NO_PROXY));
    }

    ChatClient(ProviderConfig config, int connectTimeoutMs, int readTimeoutMs, Executor closer,
            AddressResolver resolver, ConnectionOpener opener) {
        this.config = config;
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
        this.closer = closer;
        this.resolver = resolver;
        this.opener = opener;
    }

    @Override
    public void cancel() {
        HttpURLConnection connection;
        synchronized (this.connectionLock) {
            this.cancelled = true;
            connection = this.activeConnection;
        }
        if (connection != null) {
            this.closer.execute(connection::disconnect);
        }
    }

    @Override
    public ChatReply complete(List<ChatMessage> messages) {
        return send(messages, new ReplyAssembler(null), false);
    }

    @Override
    public ChatReply stream(List<ChatMessage> messages, ChatProgressListener progress) {
        return send(messages, new ReplyAssembler(untilCancelled(progress)), true);
    }

    @Override
    public ProviderConfig config() {
        return this.config;
    }

    @Override
    public void recordExchange(Exchange target) {
        this.exchange = target;
    }

    @Override
    public ModelList listModels() {
        ChatFailure blocked = failureBeforeConnecting(false);
        if (blocked != null) {
            return ModelList.failure(ChatReply.failure(blocked));
        }
        URL url = toUrl(ProviderEndpoint.modelsUrl(this.config.baseUrl()));
        if (url == null) {
            return ModelList.failure(ChatReply.failure(ChatFailure.INVALID_URL));
        }
        beginExchange("GET", url, null);
        HttpURLConnection connection = null;
        try {
            List<URL> targets = connectionUrls(url);
            if (targets.isEmpty()) {
                discardExchange();
                return ModelList.failure(ChatReply.failure(ChatFailure.CLEARTEXT_NOT_ALLOWED));
            }
            for (int index = 0;; index++) {
                connection = openConnection(targets.get(index), url);
                if (!register(connection)) {
                    return ModelList.failure(ChatReply.failure(ChatFailure.CANCELLED));
                }
                ChatReply refused = configureRequest(connection, "GET", JSON_TYPE,
                        Math.min(this.connectTimeoutMs, MODEL_LIST_TIMEOUT_MS),
                        Math.min(this.readTimeoutMs, MODEL_LIST_TIMEOUT_MS));
                if (refused != null) {
                    return ModelList.failure(refused);
                }
                if (isCancelled()) {
                    return ModelList.failure(ChatReply.failure(ChatFailure.CANCELLED));
                }
                if (connect(connection, index + 1 < targets.size())) {
                    return fetchModels(connection);
                }
                unregister();
                connection.disconnect();
                connection = null;
            }
        } catch (IOException | SecurityException ex) {
            return ModelList.failure(transportFailure(ex, url, "Model list request"));
        } finally {
            finishExchange();
            if (connection != null) {
                unregister();
                connection.disconnect();
            }
        }
    }

    static String stringValue(Object value) {
        return (value instanceof String) ? (String) value : "";
    }

    private ChatReply send(List<ChatMessage> messages, ReplyAssembler assembler, boolean streamed) {
        ChatFailure blocked = failureBeforeConnecting(true);
        if (blocked != null) {
            return ChatReply.failure(blocked);
        }
        URL url = toUrl(ProviderEndpoint.requestUrl(this.config.baseUrl()));
        if (url == null) {
            return ChatReply.failure(ChatFailure.INVALID_URL);
        }
        byte[] body = requestBody(messages, streamed);
        if (body == null) {
            return ChatReply.failure(ChatFailure.NOT_CONFIGURED);
        }
        beginExchange("POST", url, body);
        HttpURLConnection connection = null;
        try {
            List<URL> targets = connectionUrls(url);
            if (targets.isEmpty()) {
                discardExchange();
                return ChatReply.failure(ChatFailure.CLEARTEXT_NOT_ALLOWED);
            }
            for (int index = 0;; index++) {
                connection = openConnection(targets.get(index), url);
                if (!register(connection)) {
                    return ChatReply.failure(ChatFailure.CANCELLED);
                }
                ChatReply refused = prepareChat(connection, streamed);
                if (refused != null) {
                    return refused;
                }
                connection.setFixedLengthStreamingMode(body.length);
                if (isCancelled()) {
                    return ChatReply.failure(ChatFailure.CANCELLED);
                }
                if (connect(connection, index + 1 < targets.size())) {
                    return postChat(connection, body, assembler);
                }
                unregister();
                connection.disconnect();
                connection = null;
            }
        } catch (IOException | SecurityException ex) {
            return assembler.failed(transportFailure(ex, url, "Chat request"));
        } finally {
            finishExchange();
            if (connection != null) {
                unregister();
                connection.disconnect();
            }
        }
    }

    private boolean connect(HttpURLConnection connection, boolean hasFallback) throws IOException {
        try {
            connection.connect();
            return true;
        } catch (IOException ex) {
            if (!hasFallback || isCancelled()) {
                throw ex;
            }
            Log.w(PatchSettings.LOG_TAG, "Provider address refused the connection, trying the next address");
            return false;
        }
    }

    private ChatReply transportFailure(Exception ex, URL url, String request) {
        if (ex instanceof SecurityException) {
            Log.w(PatchSettings.LOG_TAG, request + " was not permitted");
            return ChatReply.failure(ChatFailure.UNREACHABLE);
        }
        if (isCancelled()) {
            return ChatReply.failure(ChatFailure.CANCELLED);
        }
        if (ex instanceof SocketTimeoutException) {
            Log.w(PatchSettings.LOG_TAG, request + " timed out");
            return ChatReply.failure(ChatFailure.TIMEOUT);
        }
        if (ex instanceof UnknownHostException) {
            Log.w(PatchSettings.LOG_TAG, request + " could not find the provider host");
            return ChatReply.hostNotFound(url.getHost());
        }
        Log.w(PatchSettings.LOG_TAG, request + " failed to reach the provider");
        return ChatReply.failure(ChatFailure.UNREACHABLE);
    }

    private ChatProgressListener untilCancelled(ChatProgressListener progress) {
        if (progress == null) {
            return null;
        }
        return new ChatProgressListener() {
            @Override
            public void onThinking(String delta) {
                synchronized (ChatClient.this.connectionLock) {
                    if (!ChatClient.this.cancelled) {
                        progress.onThinking(delta);
                    }
                }
            }

            @Override
            public void onAnswer(String delta) {
                synchronized (ChatClient.this.connectionLock) {
                    if (!ChatClient.this.cancelled) {
                        progress.onAnswer(delta);
                    }
                }
            }
        };
    }

    private ChatFailure failureBeforeConnecting(boolean needsModel) {
        if (isCancelled()) {
            return ChatFailure.CANCELLED;
        }
        boolean configured = needsModel ? this.config.isConfigured() : !this.config.baseUrl().isEmpty();
        if (!configured) {
            return ChatFailure.NOT_CONFIGURED;
        }
        if (this.config.keyState() == KeyState.UNREADABLE) {
            return ChatFailure.KEY_UNREADABLE;
        }
        if (!ProviderSettings.isPrintableAscii(this.config.apiKey())) {
            return ChatFailure.INVALID_KEY;
        }
        return null;
    }

    private void beginExchange(String method, URL url, byte[] body) {
        if (this.exchange == null) {
            return;
        }
        this.exchange.method = method;
        this.exchange.hideValues(queryValues(url));
        this.exchange.url = Exchange.redact(withoutQueryValues(url), this.config.apiKey());
        this.exchange.setRequestBody((body != null) ? new String(body, StandardCharsets.UTF_8) : "",
                this.config.apiKey());
        this.exchangeStartedAt = System.nanoTime();
    }

    private void discardExchange() {
        if (this.exchange != null) {
            this.exchange.method = "";
        }
    }

    private void recordRequestHeader(String line) {
        if (this.exchange != null) {
            this.exchange.requestHeaders.add(line);
        }
    }

    private void recordStatus(HttpURLConnection connection, int status) throws IOException {
        if (this.exchange == null) {
            return;
        }
        this.exchange.status = status;
        String message = connection.getResponseMessage();
        this.exchange.statusMessage = (message != null) ? this.exchange.redactSecrets(message, this.config.apiKey())
                : "";
        for (String name : RECORDED_RESPONSE_HEADERS) {
            String value = connection.getHeaderField(name);
            if (value != null) {
                this.exchange.responseHeaders
                    .add(name + ": " + this.exchange.redactSecrets(value, this.config.apiKey()));
            }
        }
    }

    private void recordResponseBody(byte[] bytes) {
        if (this.exchange != null) {
            this.exchange.setResponseBody(new String(bytes, StandardCharsets.UTF_8), this.config.apiKey());
        }
    }

    private void finishExchange() {
        if (this.exchange != null && this.exchange.wasSent()) {
            this.exchange.durationMs = (System.nanoTime() - this.exchangeStartedAt) / NANOS_PER_MILLI;
        }
    }

    private boolean isCancelled() {
        synchronized (this.connectionLock) {
            return this.cancelled;
        }
    }

    private boolean register(HttpURLConnection connection) {
        synchronized (this.connectionLock) {
            if (this.cancelled) {
                return false;
            }
            this.activeConnection = connection;
            return true;
        }
    }

    private void unregister() {
        synchronized (this.connectionLock) {
            this.activeConnection = null;
        }
    }

    private static URL toUrl(String target) {
        if (target == null) {
            return null;
        }
        try {
            return new URL(target);
        } catch (MalformedURLException ex) {
            Log.w(PatchSettings.LOG_TAG, "Provider base URL is not a valid URL");
            return null;
        }
    }

    private HttpURLConnection openConnection(URL target, URL url) throws IOException {
        if (!ProviderEndpoint.HTTP.equals(url.getProtocol())) {
            return (HttpURLConnection) url.openConnection();
        }
        HttpURLConnection connection = (HttpURLConnection) this.opener.open(target);
        connection.setRequestProperty(HOST_HEADER, (url.getPort() < 0) ? url.getHost() : url.getAuthority());
        return connection;
    }

    private List<URL> connectionUrls(URL url) throws IOException {
        if (!ProviderEndpoint.HTTP.equals(url.getProtocol())) {
            return Collections.singletonList(url);
        }
        InetAddress[] addresses = this.resolver.resolve(ProviderEndpoint.hostForLookup(url.getHost()));
        if (addresses == null) {
            return Collections.emptyList();
        }
        List<URL> targets = new ArrayList<>();
        for (InetAddress address : addresses) {
            if (!ProviderEndpoint.isPrivateAddress(address)) {
                return Collections.emptyList();
            }
            targets.add(new URL(url.getProtocol(), address.getHostAddress(), url.getPort(), url.getFile()));
        }
        return targets;
    }

    private static List<String> queryValues(URL url) {
        List<String> values = new ArrayList<>();
        String query = url.getQuery();
        if (query == null) {
            return values;
        }
        for (String parameter : query.split("&")) {
            String value = parameter.substring(parameter.indexOf('=') + 1);
            if (value.length() < MIN_HIDDEN_QUERY_VALUE_CHARS) {
                continue;
            }
            values.add(value);
            try {
                String decoded = URLDecoder.decode(value, StandardCharsets.UTF_8.name());
                if (!decoded.equals(value)) {
                    values.add(decoded);
                }
            } catch (UnsupportedEncodingException | IllegalArgumentException ex) {
                Log.w(PatchSettings.LOG_TAG, "Provider URL query value is not URL-encoded");
            }
        }
        return values;
    }

    private static String withoutQueryValues(URL url) {
        String text = url.toString();
        int query = text.indexOf('?');
        if (query < 0) {
            return text;
        }
        StringBuilder redacted = new StringBuilder(text.substring(0, query + 1));
        String[] parameters = text.substring(query + 1).split("&", -1);
        for (int index = 0; index < parameters.length; index++) {
            if (index > 0) {
                redacted.append('&');
            }
            int equals = parameters[index].indexOf('=');
            redacted.append((equals < 0) ? parameters[index]
                    : parameters[index].substring(0, equals + 1) + REDACTED_QUERY_VALUE);
        }
        return redacted.toString();
    }

    private byte[] requestBody(List<ChatMessage> messages, boolean streamed) {
        try {
            JSONArray array = new JSONArray();
            for (ChatMessage message : messages) {
                array.put(new JSONObject().put("role", message.role).put("content", message.content));
            }
            JSONObject root = new JSONObject().put("model", this.config.model())
                .put("messages", array)
                .put("stream", streamed);
            return root.toString().getBytes(StandardCharsets.UTF_8);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Chat request body could not be built");
            return null;
        }
    }

    private ChatReply configureRequest(HttpURLConnection connection, String method, String accept, int connectTimeoutMs,
            int readTimeoutMs) throws IOException {
        if (this.exchange != null) {
            this.exchange.requestHeaders.clear();
        }
        connection.setConnectTimeout(connectTimeoutMs);
        connection.setReadTimeout(readTimeoutMs);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod(method);
        connection.setRequestProperty("Accept", accept);
        recordRequestHeader("Accept: " + accept);
        if (ProviderEndpoint.isOpencode(this.config.baseUrl())) {
            connection.setRequestProperty("User-Agent", USER_AGENT);
            recordRequestHeader("User-Agent: " + USER_AGENT);
        }
        if (!this.config.apiKey().isEmpty()) {
            recordRequestHeader(Exchange.HIDDEN_AUTHORIZATION);
            try {
                connection.setRequestProperty("Authorization", "Bearer " + this.config.apiKey());
            } catch (IllegalArgumentException ex) {
                Log.w(PatchSettings.LOG_TAG, "API key is not a valid header value");
                return ChatReply.failure(ChatFailure.INVALID_KEY);
            }
        }
        return null;
    }

    private ChatReply prepareChat(HttpURLConnection connection, boolean streamed) throws IOException {
        ChatReply refused = configureRequest(connection, "POST", streamed ? STREAM_ACCEPT : JSON_TYPE,
                this.connectTimeoutMs, this.readTimeoutMs);
        if (refused != null) {
            return refused;
        }
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", JSON_TYPE);
        recordRequestHeader("Content-Type: " + JSON_TYPE);
        if (ProviderEndpoint.isOpencode(this.config.baseUrl()) && !this.config.sessionId().isEmpty()) {
            connection.setRequestProperty(SESSION_HEADER, this.config.sessionId());
            recordRequestHeader(SESSION_HEADER + ": " + this.config.sessionId());
        }
        return null;
    }

    private ChatReply postChat(HttpURLConnection connection, byte[] body, ReplyAssembler assembler) throws IOException {
        try (OutputStream output = connection.getOutputStream()) {
            output.write(body);
        }
        int status = connection.getResponseCode();
        recordStatus(connection, status);
        if (status >= HTTP_SUCCESS_MIN && status <= HTTP_SUCCESS_MAX) {
            if (isEventStream(connection.getContentType())) {
                ChatReply streamed = readEventStream(status, connection, assembler);
                if (streamed.isSuccess() && this.exchange != null) {
                    this.exchange.setResponseBody(streamed.text(), this.config.apiKey());
                }
                return streamed;
            }
            return successReply(status, connection, assembler);
        }
        if (status >= HTTP_REDIRECT_MIN && status <= HTTP_REDIRECT_MAX) {
            return ChatReply.failure(ChatFailure.REDIRECT, status, "");
        }
        return errorReply(status, connection);
    }

    private ModelList fetchModels(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        recordStatus(connection, status);
        if (status >= HTTP_SUCCESS_MIN && status <= HTTP_SUCCESS_MAX) {
            byte[] bytes = readSuccessBody(connection, MAX_MODEL_LIST_BYTES);
            if (bytes == null) {
                return ModelList.failure(ChatReply.failure(ChatFailure.TOO_LARGE, status, ""));
            }
            return parseModels(status, new String(bytes, StandardCharsets.UTF_8));
        }
        if (status >= HTTP_REDIRECT_MIN && status <= HTTP_REDIRECT_MAX) {
            return ModelList.failure(ChatReply.failure(ChatFailure.REDIRECT, status, ""));
        }
        return ModelList.failure(errorReply(status, connection));
    }

    private ModelList parseModels(int status, String body) {
        if (!JsonDepth.isWithinLimit(body)) {
            Log.w(PatchSettings.LOG_TAG, "Model list is nested too deeply");
            return ModelList.failure(ChatReply.failure(ChatFailure.MALFORMED_REPLY, status, ""));
        }
        Object root;
        try {
            root = new JSONTokener(body).nextValue();
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Model list is not valid JSON");
            return ModelList.failure(ChatReply.failure(ChatFailure.MALFORMED_REPLY, status, ""));
        }
        if (root instanceof JSONObject) {
            Object error = ((JSONObject) root).opt("error");
            if (isError(error)) {
                return ModelList.failure(providerErrorInSuccess(status, error));
            }
        }
        ModelList found = ModelList.parse(root);
        if (found == null) {
            return ModelList.failure(ChatReply.failure(ChatFailure.MALFORMED_REPLY, status, ""));
        }
        return found;
    }

    private ChatReply successReply(int status, HttpURLConnection connection, ReplyAssembler assembler)
            throws IOException {
        byte[] bytes = readSuccessBody(connection, MAX_SUCCESS_BODY_BYTES);
        if (bytes == null) {
            return ChatReply.failure(ChatFailure.TOO_LARGE, status, "");
        }
        return parseSuccess(status, new String(bytes, StandardCharsets.UTF_8), assembler);
    }

    private byte[] readSuccessBody(HttpURLConnection connection, int maxBytes) throws IOException {
        if (connection.getContentLength() > maxBytes) {
            return null;
        }
        byte[] bytes = readAtMost(connection.getInputStream(), maxBytes + 1);
        recordResponseBody(bytes);
        return (bytes.length > maxBytes) ? null : bytes;
    }

    private ChatReply readEventStream(int status, HttpURLConnection connection, ReplyAssembler assembler)
            throws IOException {
        try (InputStream input = connection.getInputStream()) {
            ByteArrayOutputStream line = new ByteArrayOutputStream();
            StringBuilder event = new StringBuilder();
            boolean streamStart = true;
            byte[] buffer = new byte[READ_BUFFER_BYTES];
            boolean afterCarriageReturn = false;
            int total = 0;
            while (true) {
                int count = input.read(buffer);
                if (count < 0) {
                    break;
                }
                boolean overBudget = count > MAX_STREAM_BODY_BYTES - total;
                int usable = overBudget ? MAX_STREAM_BODY_BYTES - total : count;
                total += usable;
                int index = 0;
                while (index < usable) {
                    byte current = buffer[index];
                    if (current != LINE_FEED && current != CARRIAGE_RETURN) {
                        int runEnd = index + 1;
                        while (runEnd < usable && buffer[runEnd] != LINE_FEED && buffer[runEnd] != CARRIAGE_RETURN) {
                            runEnd++;
                        }
                        if (line.size() + (runEnd - index) > MAX_EVENT_LINE_BYTES) {
                            return assembler.failed(ChatReply.failure(ChatFailure.TOO_LARGE, status, ""));
                        }
                        line.write(buffer, index, runEnd - index);
                        afterCarriageReturn = false;
                        index = runEnd;
                        continue;
                    }
                    boolean lineFeedOfPair = afterCarriageReturn && current == LINE_FEED;
                    afterCarriageReturn = current == CARRIAGE_RETURN;
                    index++;
                    if (lineFeedOfPair) {
                        continue;
                    }
                    if (isCancelled()) {
                        return assembler.failed(ChatReply.failure(ChatFailure.CANCELLED));
                    }
                    ChatReply ended = readEventLine(status, lineText(line, streamStart), event, assembler);
                    streamStart = false;
                    line.reset();
                    if (ended != null) {
                        return isCancelled() ? assembler.failed(ChatReply.failure(ChatFailure.CANCELLED)) : ended;
                    }
                }
                if (isCancelled()) {
                    return assembler.failed(ChatReply.failure(ChatFailure.CANCELLED));
                }
                if (overBudget) {
                    return assembler.failed(ChatReply.failure(ChatFailure.TOO_LARGE, status, ""));
                }
            }
            ChatReply ended = (line.size() > 0) ? readEventLine(status, lineText(line, streamStart), event, assembler)
                    : null;
            if (ended == null) {
                ended = dispatchEvent(status, event, assembler);
            }
            if (isCancelled()) {
                return assembler.failed(ChatReply.failure(ChatFailure.CANCELLED));
            }
            if (ended != null) {
                return ended;
            }
            return assembler.hasFinishReason() ? assembler.reply()
                    : assembler.failed(ChatReply.failure(ChatFailure.UNREACHABLE));
        }
    }

    private ChatReply readEventLine(int status, String line, StringBuilder event, ReplyAssembler assembler) {
        if (line.isEmpty()) {
            return dispatchEvent(status, event, assembler);
        }
        String data = dataValue(line);
        if (data == null) {
            return null;
        }
        if (event.length() == 0) {
            if (DONE_MARKER.equals(data.trim())) {
                return assembler.reply();
            }
            JSONObject chunk = completeChunk(data);
            if (chunk != null) {
                return readChunk(status, chunk, assembler);
            }
        }
        if (event.length() + data.length() >= MAX_EVENT_DATA_CHARS) {
            return assembler.failed(ChatReply.failure(ChatFailure.TOO_LARGE, status, ""));
        }
        event.append(data).append('\n');
        return null;
    }

    private ChatReply dispatchEvent(int status, StringBuilder event, ReplyAssembler assembler) {
        if (event.length() == 0) {
            return null;
        }
        String data = event.substring(0, event.length() - 1).trim();
        event.setLength(0);
        if (data.isEmpty()) {
            return null;
        }
        if (DONE_MARKER.equals(data)) {
            return assembler.reply();
        }
        if (!JsonDepth.isWithinLimit(data)) {
            Log.w(PatchSettings.LOG_TAG, "Provider stream chunk is nested too deeply");
            return assembler.failed(ChatReply.failure(ChatFailure.MALFORMED_REPLY, status, ""));
        }
        JSONObject chunk;
        try {
            chunk = new JSONObject(data);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Provider stream chunk is not valid JSON");
            return assembler.failed(ChatReply.failure(ChatFailure.MALFORMED_REPLY, status, ""));
        }
        return readChunk(status, chunk, assembler);
    }

    private ChatReply readChunk(int status, JSONObject chunk, ReplyAssembler assembler) {
        Object error = chunk.opt("error");
        if (isError(error)) {
            return assembler.failed(providerErrorInSuccess(status, error));
        }
        if (this.exchange != null) {
            this.exchange.setUsage(chunk.optJSONObject("usage"));
        }
        JSONArray choices = chunk.optJSONArray("choices");
        JSONObject first = (choices != null) ? choices.optJSONObject(0) : null;
        if (first == null) {
            return null;
        }
        Object choiceError = first.opt("error");
        if (isError(choiceError)) {
            return assembler.failed(providerErrorInSuccess(status, choiceError));
        }
        JSONObject delta = first.optJSONObject("delta");
        assembler.add((delta != null) ? delta : first.optJSONObject("message"));
        assembler.finishWith(stringValue(first.opt("finish_reason")));
        if (assembler.finishedWithError()) {
            return assembler.failed(ChatReply.failure(ChatFailure.PROVIDER_ERROR, status, ""));
        }
        return assembler.isAnswerFull() ? assembler.reply() : null;
    }

    private ChatReply errorReply(int status, HttpURLConnection connection) {
        byte[] bytes;
        try {
            bytes = readAtMost(connection.getErrorStream(), MAX_ERROR_BODY_BYTES);
        } catch (IOException ex) {
            if (isCancelled()) {
                return ChatReply.failure(ChatFailure.CANCELLED);
            }
            Log.w(PatchSettings.LOG_TAG, "Provider error body could not be read");
            bytes = new byte[0];
        }
        recordResponseBody(bytes);
        Object error = errorValue(new String(bytes, StandardCharsets.UTF_8));
        String message = providerMessage(error);
        if (status == HTTP_PAYMENT_REQUIRED || isInsufficientQuota(error)) {
            return ChatReply.failure(ChatFailure.NO_CREDIT, status, message);
        }
        if (this.config.apiKey().isEmpty() && (status == HTTP_UNAUTHORIZED || status == HTTP_FORBIDDEN)) {
            return ChatReply.failure(ChatFailure.KEY_REQUIRED, status, message);
        }
        switch (status) {
            case HTTP_UNAUTHORIZED:
                return ChatReply.failure(ChatFailure.UNAUTHORIZED, status, message);
            case HTTP_FORBIDDEN:
                return ChatReply.failure(ChatFailure.FORBIDDEN, status, message);
            case HTTP_NOT_FOUND:
                return ChatReply.failure(ChatFailure.NOT_FOUND, status, message);
            case HTTP_TOO_MANY_REQUESTS:
                return ChatReply.rateLimited(status, message,
                        retryAfterSeconds(connection.getHeaderField("Retry-After")));
            default:
                return ChatReply.failure(ChatFailure.PROVIDER_ERROR, status, message);
        }
    }

    private static byte[] readAtMost(InputStream stream, int maxBytes) throws IOException {
        if (stream == null) {
            return new byte[0];
        }
        try (InputStream input = stream) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[READ_BUFFER_BYTES];
            int remaining = maxBytes;
            while (remaining > 0) {
                int count = input.read(buffer, 0, Math.min(buffer.length, remaining));
                if (count < 0) {
                    break;
                }
                output.write(buffer, 0, count);
                remaining -= count;
            }
            return output.toByteArray();
        }
    }

    private ChatReply parseSuccess(int status, String body, ReplyAssembler assembler) {
        if (!JsonDepth.isWithinLimit(body)) {
            Log.w(PatchSettings.LOG_TAG, "Provider reply is nested too deeply");
            return ChatReply.failure(ChatFailure.MALFORMED_REPLY, status, "");
        }
        JSONObject root;
        try {
            root = new JSONObject(body);
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Provider reply is not valid JSON");
            return ChatReply.failure(ChatFailure.MALFORMED_REPLY, status, "");
        }
        Object error = root.opt("error");
        if (isError(error)) {
            return providerErrorInSuccess(status, error);
        }
        JSONArray choices = root.optJSONArray("choices");
        JSONObject first = (choices != null) ? choices.optJSONObject(0) : null;
        if (first == null) {
            return ChatReply.failure(ChatFailure.EMPTY_REPLY);
        }
        Object choiceError = first.opt("error");
        if (isError(choiceError)) {
            return providerErrorInSuccess(status, choiceError);
        }
        assembler.add(first.optJSONObject("message"));
        assembler.finishWith(stringValue(first.opt("finish_reason")));
        if (this.exchange != null) {
            this.exchange.setUsage(root.optJSONObject("usage"));
        }
        if (isCancelled()) {
            return assembler.failed(ChatReply.failure(ChatFailure.CANCELLED));
        }
        if (assembler.finishedWithError()) {
            return assembler.failed(ChatReply.failure(ChatFailure.PROVIDER_ERROR, status, ""));
        }
        return assembler.reply();
    }

    private ChatReply providerErrorInSuccess(int status, Object error) {
        ChatFailure failure = isInsufficientQuota(error) ? ChatFailure.NO_CREDIT : ChatFailure.PROVIDER_ERROR;
        return ChatReply.failure(failure, status, providerMessage(error));
    }

    private static boolean isEventStream(String contentType) {
        return contentType != null && contentType.trim().toLowerCase(Locale.ROOT).startsWith(EVENT_STREAM_TYPE);
    }

    private static String lineText(ByteArrayOutputStream line, boolean streamStart) {
        String text = new String(line.toByteArray(), StandardCharsets.UTF_8);
        return (streamStart && text.startsWith(BYTE_ORDER_MARK)) ? text.substring(1) : text;
    }

    private static String dataValue(String line) {
        if (line.equals(DATA_NAME)) {
            return "";
        }
        if (!line.startsWith(DATA_FIELD)) {
            return null;
        }
        String value = line.substring(DATA_FIELD.length());
        return value.startsWith(" ") ? value.substring(1) : value;
    }

    private static JSONObject completeChunk(String data) {
        String trimmed = data.trim();
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}") || !JsonDepth.isWithinLimit(trimmed)) {
            return null;
        }
        try {
            JSONTokener tokener = new JSONTokener(trimmed);
            Object value = tokener.nextValue();
            return (value instanceof JSONObject && tokener.nextClean() == END_OF_INPUT) ? (JSONObject) value : null;
        } catch (JSONException ex) {
            return null;
        }
    }

    private static boolean isError(Object error) {
        return error instanceof JSONObject || (error instanceof String && !((String) error).trim().isEmpty());
    }

    private static Object errorValue(String body) {
        if (body.trim().isEmpty()) {
            return null;
        }
        if (!JsonDepth.isWithinLimit(body)) {
            Log.w(PatchSettings.LOG_TAG, "Provider error reply is nested too deeply");
            return null;
        }
        try {
            return new JSONObject(body).opt("error");
        } catch (JSONException ex) {
            Log.w(PatchSettings.LOG_TAG, "Provider error reply is not valid JSON");
            return null;
        }
    }

    private String providerMessage(Object error) {
        String message = "";
        if (error instanceof JSONObject) {
            message = stringValue(((JSONObject) error).opt("message"));
        } else if (error instanceof String) {
            message = (String) error;
        }
        message = (this.exchange != null) ? this.exchange.redactSecrets(message, this.config.apiKey())
                : Exchange.redact(message, this.config.apiKey());
        String line = message.replaceAll("\\s+", " ").trim();
        return PlainText.prefix(line, PROVIDER_MESSAGE_MAX_CHARS);
    }

    private static boolean isInsufficientQuota(Object error) {
        if (!(error instanceof JSONObject)) {
            return false;
        }
        JSONObject object = (JSONObject) error;
        return INSUFFICIENT_QUOTA.equals(stringValue(object.opt("code")))
                || INSUFFICIENT_QUOTA.equals(stringValue(object.opt("type")));
    }

    private static int retryAfterSeconds(String header) {
        if (header == null) {
            return 0;
        }
        String value = header.trim();
        if (value.isEmpty() || value.length() > MAX_RETRY_AFTER_DIGITS) {
            return 0;
        }
        for (int index = 0; index < value.length(); index++) {
            if (value.charAt(index) < '0' || value.charAt(index) > '9') {
                return 0;
            }
        }
        return Integer.parseInt(value);
    }

}
