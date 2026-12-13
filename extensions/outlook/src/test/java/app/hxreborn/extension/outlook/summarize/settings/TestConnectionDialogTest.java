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
package app.hxreborn.extension.outlook.summarize.settings;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import hx.testing.ViewTexts;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.chat.ChatBackend;
import app.hxreborn.extension.outlook.summarize.chat.ChatFixtures;
import app.hxreborn.extension.outlook.summarize.chat.LocalChatServer;
import app.hxreborn.extension.outlook.summarize.chat.QueuedBackgroundExecutor;
import app.hxreborn.extension.outlook.summarize.chat.RecordingChatCalls;
import app.hxreborn.extension.outlook.summarize.chat.RequestKind;
import app.hxreborn.extension.outlook.summarize.provider.ProviderFixtures;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class TestConnectionDialogTest {

    private static final String QUERY_SECRET = "query-secret-0123";

    private static final String MODEL = "model-a";

    private static final String API_KEY = "sk-test-0123456789";

    private static final String SEND_MESSAGE = "Send test message";

    private static final String DURATION = "(\\d+ ms|\\d+\\.\\d s)";

    private static final String SHOW_DETAILS = "Request and response";

    private static final String REJECTED_KEY = "The provider rejected the API key. Check it in hxreborn patches.";

    private LocalChatServer server;

    private SharedPreferences preferences;

    private ProviderSettings settings;

    private QueuedBackgroundExecutor backgroundExecutor;

    private AlertDialog dialog;

    private SettingsStyle style;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalChatServer();
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences(ProviderFixtures.PREFERENCES_NAME, Context.MODE_PRIVATE);
        this.settings = ProviderFixtures.readableSettings(this.preferences);
        this.backgroundExecutor = new QueuedBackgroundExecutor();
        this.settings.setBaseUrl(this.server.baseUrl());
        this.settings.setModel(MODEL);
        ChatFixtures.requestLog().clear();
    }

    @After
    public void stopServer() {
        this.server.close();
        this.preferences.edit().clear().commit();
        ChatFixtures.requestLog().clear();
    }

    @Test
    public void listedModelIsReportedAsCompactRows() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(200, models(MODEL, "model-b"));

        // when
        open(realClient());

        // then
        assertTrue(value("Server").matches("HTTP 200 in " + DURATION));
        assertEquals("Not checked", value("API key"));
        assertEquals("2 available", value("Models"));
        assertEquals("Available", value(MODEL));
        for (String text : texts()) {
            assertFalse(text.contains("\u00b7"));
        }
        assertEquals("GET /v1/models HTTP/1.1", this.server.requestLine());
        assertEquals(1, this.server.requestCount());
    }

    @Test
    public void checkShowsARunningAddressRowFirst() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));

        // when
        openWithoutSettling(realClient());

        // then
        assertEquals("", value("Server"));
        assertTrue(hasProgress());
    }

    @Test
    public void missingModelIsReportedWithWhatToDo() throws JSONException {
        // given
        this.server.respondWith(200, models("model-b"));

        // when
        open(realClient());

        // then
        assertEquals("Not offered by this provider\nCheck the model name.", value(MODEL));
        assertEquals("1 available", value("Models"));
    }

    @Test
    public void publicListWithoutAKeySaysNotChecked() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));

        // when
        open(realClient());

        // then
        assertEquals("Not checked", value("API key"));
    }

    @Test
    public void rejectedKeyShowsTheStatusAndTheFailureText() {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(401, "{\"error\":{\"message\":\"Invalid key\"}}");

        // when
        open(realClient());

        // then
        assertEquals("Rejected (401)\n" + REJECTED_KEY, value("API key"));
        assertTrue(value("Server").startsWith("HTTP 401 in "));
    }

    @Test
    public void deniedModelListIsReportedOnTheModelsRowUntilATestMessageAcceptsTheKey() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(403, "{\"error\":{\"message\":\"Missing scope model.read\"}}");
        open(realClient());
        String keyBefore = value("API key");
        String models = value("Models");
        this.server.respondWith(200, completion("OK").toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertEquals("Not checked", keyBefore);
        assertEquals("Rejected (403)\nThe API key has no access to this model or endpoint.", models);
        assertEquals("Accepted", value("API key"));
        assertEquals(models, value("Models"));
    }

    @Test
    public void keyAcceptedByATestMessageMovesAModelListRejectionToTheModelsRow() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(401, "{\"error\":{\"message\":\"Invalid key\"}}");
        open(realClient());
        String keyBefore = value("API key");
        this.server.respondWith(200, completion("OK").toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertEquals("Rejected (401)\n" + REJECTED_KEY, keyBefore);
        assertEquals("Accepted", value("API key"));
        assertEquals("Rejected (401)", value("Models"));
    }

    @Test
    public void unreachableAddressSaysNoResponseWithTheFailureLine() throws IOException {
        // given
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            closedPort = socket.getLocalPort();
        }
        this.settings.setBaseUrl("http://127.0.0.1:" + closedPort + "/v1");

        // when
        open(realClient());

        // then
        assertEquals("No response\nCould not reach the provider. Check your connection and the base URL.",
                value("Server"));
        assertFalse(texts().contains("Models"));
    }

    @Test
    public void providerWithoutAModelListOffersTheTestMessage() {
        // given
        this.server.respondWith(404, "");

        // when
        open(realClient());

        // then
        assertEquals("No list at this address", value("Models"));
        assertTrue(texts().contains(SEND_MESSAGE));
    }

    @Test
    public void keyAcceptedByATestMessageIsShownWithoutAModelList() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(404, "");
        open(realClient());
        this.server.respondWith(200, completion("OK").toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertEquals("Accepted", value("API key"));
        assertEquals("No list at this address", value("Models"));
    }

    @Test
    public void keyRejectedByATestMessageReplacesTheModelListRejection() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(401, "{\"error\":{\"message\":\"Invalid key\"}}");
        open(realClient());
        this.server.respondWith(403, "{\"error\":{\"message\":\"No access\"}}");

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertEquals("Rejected (403)", value("API key"));
        assertEquals("Rejected (401)", value("Models"));
    }

    @Test
    public void keyRejectedAgainByATestMessageKeepsTheHintOnTheReply() {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(401, "{\"error\":{\"message\":\"Invalid key\"}}");
        open(realClient());
        this.server.respondWith(401, "{\"error\":{\"message\":\"Invalid key\"}}");

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertEquals("Rejected (401)", value("API key"));
        assertEquals("Rejected (401)", value("Models"));
        assertTrue(value("Reply"), value("Reply").endsWith(REJECTED_KEY));
    }

    @Test
    public void testMessageShowsOneReplyRow() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        JSONObject usage = new JSONObject().put("prompt_tokens", 12)
            .put("completion_tokens", 3)
            .put("total_tokens", 15);
        this.server.respondWith(200, completion("OK").put("usage", usage).toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        String reply = value("Reply");
        assertTrue(reply, reply.matches("OK in " + DURATION + "\n15 tokens"));
        assertTrue(texts().contains("Send again"));
        assertFalse(sendButton().isShown());
        assertTrue(this.server.requestBody().contains(TestConnectionDialog.TEST_REQUEST));
        assertEquals(Arrays.asList(RequestKind.TEST_MESSAGE, RequestKind.CONNECTION_CHECK), ChatFixtures.loggedKinds());
    }

    @Test
    public void sendIsAFilledButtonAndCloseIsATextButton() {
        // when
        open(realClient());

        // then
        TextView send = (TextView) sendButton();
        TextView close = this.dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        assertEquals(SettingsStyle.contentColorOn(this.style.primaryContainer), send.getCurrentTextColor());
        assertEquals(this.style.accent, close.getCurrentTextColor());
        assertEquals(View.VISIBLE, close.getVisibility());
        assertEquals(View.GONE, this.dialog.getButton(AlertDialog.BUTTON_POSITIVE).getVisibility());
    }

    @Test
    public void successfulTestMessageMarksTheKeyAccepted() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        String before = value("API key");
        this.server.respondWith(200, completion("OK").toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertEquals("Not checked", before);
        assertEquals("Accepted", value("API key"));
        assertEquals("Available", value(MODEL));
    }

    @Test
    public void unsetModelIsLabelledModel() throws JSONException {
        // given
        this.settings.setModel("");
        this.server.respondWith(200, models(MODEL));

        // when
        open(realClient());

        // then
        assertTrue(value("Model").startsWith("Not set\n"));
    }

    @Test
    public void replyTokensNameTheThinkingShare() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        JSONObject usage = new JSONObject().put("prompt_tokens", 18)
            .put("completion_tokens", 124)
            .put("total_tokens", 142)
            .put("completion_tokens_details", new JSONObject().put("reasoning_tokens", 121));
        this.server.respondWith(200, completion("OK").put("usage", usage).toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertTrue(value("Reply").endsWith("\n142 tokens, 121 for thinking"));
    }

    @Test
    public void replyTokensAddPromptAndCompletionWhenTheTotalIsMissing() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        JSONObject usage = new JSONObject().put("prompt_tokens", 12).put("completion_tokens", 3);
        this.server.respondWith(200, completion("OK").put("usage", usage).toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertTrue(value("Reply").endsWith("\n15 tokens"));
    }

    @Test
    public void laterRejectedTestMessageClearsTheAcceptedKeyUntilASuccess() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        this.server.respondWith(200, completion("OK").toString());
        click(SEND_MESSAGE);
        settle();
        String accepted = value("API key");
        this.server.respondWith(401, "{\"error\":{\"message\":\"Key revoked\"}}");

        // when
        click("Send again");
        settle();
        String rejected = value("API key");
        this.server.respondWith(200, completion("OK").toString());
        click("Send again");
        settle();

        // then
        assertEquals("Accepted", accepted);
        assertEquals("Rejected (401)", rejected);
        assertEquals("Accepted", value("API key"));
    }

    @Test
    public void transportFailureAfterAcceptanceKeepsTheKeyAccepted() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        this.server.respondWith(200, completion("OK").toString());
        click(SEND_MESSAGE);
        settle();
        this.server.close();

        // when
        click("Send again");
        settle();

        // then
        assertTrue(value("Reply").startsWith("No response"));
        assertEquals("Accepted", value("API key"));
    }

    @Test
    public void testMessageWithoutUsageShowsNoTokens() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        this.server.respondWith(200, completion("OK").toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertTrue(value("Reply").startsWith("OK in "));
        assertFalse(value("Reply").contains("tokens"));
    }

    @Test
    public void largeResponseBodyIsTruncatedAndSaysSo() throws JSONException {
        // given
        String[] many = new String[2_000];
        for (int index = 0; index < many.length; index++) {
            many[index] = "provider/model-number-" + index;
        }
        this.server.respondWith(200, models(many));

        // when
        open(realClient());
        click(SHOW_DETAILS);

        // then
        assertTrue(firstCodeBlock()
            .contains("Truncated. Showing the first " + ChatFixtures.EXCHANGE_MAX_BODY_CHARS + " of "));
    }

    @Test
    public void keyNeverAppearsInTheDialogOrTheCopiedText() {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWith(401, "{\"error\":{\"message\":\"Key " + API_KEY + " is not valid\"}}");
        open(realClient());
        boolean collapsed = !codeBlock().isShown();

        // when
        click(SHOW_DETAILS);
        String details = firstCodeBlock();
        clickNth("Copy", 0);
        String copied = clipboard();

        // then
        assertTrue(collapsed);
        assertTrue(codeBlock().isShown());
        for (String text : texts()) {
            assertFalse(text.contains(API_KEY));
        }
        assertTrue(details.contains("Authorization: Bearer <redacted>"));
        assertTrue(details.contains("HTTP 401"));
        assertEquals(details, copied);
        assertFalse(copied.contains(API_KEY));
        assertTrue(copied.contains(ChatFixtures.REDACTED_KEY));
        assertTrue(this.server.header("Authorization").contains(API_KEY));
    }

    @Test
    public void closingTheDialogCancelsTheRunningCheck() {
        // given
        RecordingChatCalls calls = new RecordingChatCalls();
        calls.duringNextRequest(() -> {
            this.dialog.dismiss();
            ShadowLooper.idleMainLooper();
        });

        // when
        open(ChatFixtures.backend(this.settings, calls, this.backgroundExecutor));

        // then
        assertEquals(1, calls.cancellations());
        assertFalse(texts().contains("Models"));
        assertFalse(texts().contains("API key"));
    }

    @Test
    public void reasonPhraseAndReplyNeverShowTheKey() throws JSONException {
        // given
        this.settings.setApiKey(API_KEY, this.settings.baseUrl());
        this.server.respondWithReason(200, "OK for " + API_KEY, models(MODEL));
        open(realClient());
        this.server.respondWithReason(200, "OK for " + API_KEY, completion("Your key is " + API_KEY).toString());

        // when
        click(SEND_MESSAGE);
        settle();
        clickNth(SHOW_DETAILS, 0);
        clickNth(SHOW_DETAILS, 1);
        clickNth("Copy", 0);
        String copiedCheck = clipboard();
        clickNth("Copy", 1);
        String copiedMessage = clipboard();

        // then
        for (String text : texts()) {
            assertFalse(text.contains(API_KEY));
        }
        assertTrue(value("Reply").startsWith("Your key is " + ChatFixtures.REDACTED_KEY));
        assertTrue(copiedCheck.contains("HTTP 200 OK for " + ChatFixtures.REDACTED_KEY));
        assertTrue(copiedMessage.contains("HTTP 200 OK for " + ChatFixtures.REDACTED_KEY));
        assertFalse(copiedMessage.contains(API_KEY));
    }

    @Test
    public void replyNeverShowsAnEchoedQueryValue() throws JSONException {
        // given
        this.settings.setBaseUrl(this.server.baseUrl() + "?token=" + QUERY_SECRET);
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        this.server.respondWith(200, completion("Token " + QUERY_SECRET).toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertTrue(value("Reply").startsWith("Token <redacted>"));
    }

    @Test
    public void modelMissingFromAPartialListIsNotCalledUnavailable() throws JSONException {
        // given
        this.server.respondWith(200, new JSONObject(models("model-b")).put("has_more", true).toString());

        // when
        open(realClient());

        // then
        assertEquals("Not in the first 1", value(MODEL));
    }

    @Test
    public void longReplyIsCutWithoutSplittingASurrogatePair() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));
        open(realClient());
        String kept = repeat(TestConnectionDialog.MAX_REPLY_CHARS - 1);
        this.server.respondWith(200, completion(kept + "\uD83D\uDE00 and more").toString());

        // when
        click(SEND_MESSAGE);
        settle();

        // then
        assertTrue(value("Reply").startsWith(kept + " in "));
    }

    @Test
    public void rejectionWithoutAKeyAsksForOne() {
        // given
        this.server.respondWith(401, "{\"error\":{\"message\":\"Missing key\"}}");

        // when
        open(realClient());

        // then
        assertEquals("Rejected (401)\nThis provider needs an API key. Enter one for this address.", value("API key"));
    }

    @Test
    public void resultQueuedBeforeDismissalLeavesTheViewsAlone() throws JSONException {
        // given
        this.server.respondWith(200, models(MODEL));
        openWithoutSettling(realClient());
        View content = this.dialog.getWindow().getDecorView();
        this.backgroundExecutor.runAll();

        // when
        this.dialog.dismiss();
        ShadowLooper.idleMainLooper();

        // then
        assertEquals(1, this.server.requestCount());
        assertFalse(ViewTexts.texts(content).contains("Models"));
    }

    private String value(String label) {
        for (View view : allViews(this.dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && label.equals(((TextView) view).getText().toString())
                    && view.getParent() instanceof LinearLayout) {
                LinearLayout texts = (LinearLayout) view.getParent();
                if (texts.getChildCount() == 2 && texts.getChildAt(0) == view) {
                    return ((TextView) texts.getChildAt(1)).getText().toString();
                }
            }
        }
        throw new AssertionError("No item " + label);
    }

    private View sendButton() {
        for (View view : allViews(this.dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && SEND_MESSAGE.equals(((TextView) view).getText().toString())) {
                return view;
            }
        }
        throw new AssertionError(SEND_MESSAGE);
    }

    private boolean hasProgress() {
        for (View view : allViews(this.dialog.getWindow().getDecorView())) {
            if (view instanceof ProgressBar) {
                return true;
            }
        }
        return false;
    }

    private static String repeat(int count) {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < count; index++) {
            text.append('a');
        }
        return text.toString();
    }

    private ChatBackend realClient() {
        return ChatFixtures.backend(this.settings, this.backgroundExecutor);
    }

    private void open(ChatBackend backend) {
        openWithoutSettling(backend);
        settle();
    }

    private void openWithoutSettling(ChatBackend backend) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        this.style = new SettingsStyle(activity, false, Color.WHITE, Color.WHITE, Color.GRAY, Color.BLACK, Color.DKGRAY,
                Color.BLUE, Color.LTGRAY, Typeface.DEFAULT) {
            @Override
            protected int backIconResource() {
                return 0;
            }
        };
        new TestConnectionDialog(activity, this.style, new SummaryStrings(activity), backend).show();
        this.dialog = ShadowAlertDialog.getLatestAlertDialog();
    }

    private void settle() {
        do {
            this.backgroundExecutor.runAll();
            ShadowLooper.idleMainLooper();
        } while (this.backgroundExecutor.pending() > 0);
    }

    private List<String> texts() {
        return ViewTexts.texts(this.dialog.getWindow().getDecorView());
    }

    private void click(String text) {
        clickNth(text, 0);
    }

    private void clickNth(String text, int wanted) {
        int seen = 0;
        for (View view : allViews(this.dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && text.equals(((TextView) view).getText().toString())) {
                View target = view;
                while (!target.isClickable() && target.getParent() instanceof View) {
                    target = (View) target.getParent();
                }
                if (target.isClickable()) {
                    if (seen == wanted) {
                        target.performClick();
                        return;
                    }
                    seen++;
                }
            }
        }
        throw new AssertionError("No clickable " + text);
    }

    private String firstCodeBlock() {
        return codeBlock().getText().toString();
    }

    private TextView codeBlock() {
        for (View view : allViews(this.dialog.getWindow().getDecorView())) {
            if (view instanceof TextView && ((TextView) view).getTypeface() == Typeface.MONOSPACE) {
                return (TextView) view;
            }
        }
        throw new AssertionError("No code block");
    }

    private static String clipboard() {
        ClipboardManager clipboard = (ClipboardManager) RuntimeEnvironment.getApplication()
            .getSystemService(Context.CLIPBOARD_SERVICE);
        return clipboard.getPrimaryClip().getItemAt(0).getText().toString();
    }

    private static boolean startsWithAny(List<String> texts, String prefix) {
        for (String text : texts) {
            if (text.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private static List<View> allViews(View root) {
        List<View> views = new ArrayList<>();
        views.add(root);
        for (int next = 0; next < views.size(); next++) {
            View view = views.get(next);
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int index = 0; index < group.getChildCount(); index++) {
                    views.add(group.getChildAt(index));
                }
            }
        }
        return views;
    }

    private static String models(String... ids) throws JSONException {
        JSONArray data = new JSONArray();
        for (String id : ids) {
            data.put(new JSONObject().put("id", id).put("object", "model"));
        }
        return new JSONObject().put("object", "list").put("data", data).toString();
    }

    private static JSONObject completion(String content) throws JSONException {
        JSONObject message = new JSONObject().put("role", "assistant").put("content", content);
        return new JSONObject().put("choices", new JSONArray().put(new JSONObject().put("message", message)));
    }

}
