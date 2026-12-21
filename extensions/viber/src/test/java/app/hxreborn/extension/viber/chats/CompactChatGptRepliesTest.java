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
package app.hxreborn.extension.viber.chats;

import android.app.Activity;
import android.text.Spanned;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        shadows = { AiPreferencesTest.EnabledSettings.class, CompactChatGptRepliesTest.ReplyViewIds.class },
        instrumentedPackages = "app.hxreborn.extension.viber")
public class CompactChatGptRepliesTest {

    private static final int[] GRADIENT = { 0xFF7360F2, 0xFFE8A6F2 };

    private static final int BODY_ID = 0x7f0b0001;

    private static final int QUOTE_ID = 0x7f0b0002;

    private static final int RATING_ID = 0x7f0b0003;

    private static final int NAME_ID = 0x7f0b0004;

    private static final int TIMESTAMP_ID = 0x7f0b0005;

    private static final String SENDER = "ChatGPT";

    @After
    public void resetSetting() {
        AiPreferencesTest.EnabledSettings.compactReplies = false;
    }

    @Test
    public void keepsGradientWhenSettingOff() {
        Assert.assertSame(GRADIENT, CompactChatGptReplies.balloonColors(GRADIENT));
    }

    @Test
    public void dropsGradientWhenSettingOn() {
        AiPreferencesTest.EnabledSettings.compactReplies = true;
        Assert.assertNull(CompactChatGptReplies.balloonColors(GRADIENT));
    }

    @Test
    public void ignoresRootThatIsNotView() {
        AiPreferencesTest.EnabledSettings.compactReplies = true;
        CompactChatGptReplies.bind(new Object());
        CompactChatGptReplies.bind(null);
    }

    @Test
    public void collapsesReplyToNameLineWithExpandLink() {
        AiPreferencesTest.EnabledSettings.compactReplies = true;
        View root = reply("Collapsed reply");
        CompactChatGptReplies.bind(root);
        Assert.assertEquals(View.GONE, root.findViewById(BODY_ID).getVisibility());
        Assert.assertEquals(View.GONE, root.findViewById(RATING_ID).getVisibility());
        Assert.assertEquals(View.GONE, root.findViewById(QUOTE_ID).getVisibility());
        Assert.assertEquals(SENDER + "  Expand", name(root).getText().toString());
    }

    @Test
    public void tappingExpandShowsReplyAndQuoteAndKeepsThemOnRebind() {
        AiPreferencesTest.EnabledSettings.compactReplies = true;
        View root = reply("Expanded reply");
        CompactChatGptReplies.bind(root);
        clickControl(root);
        Assert.assertEquals(View.VISIBLE, root.findViewById(BODY_ID).getVisibility());
        Assert.assertEquals(View.VISIBLE, root.findViewById(RATING_ID).getVisibility());
        Assert.assertEquals(View.VISIBLE, root.findViewById(QUOTE_ID).getVisibility());
        Assert.assertEquals(SENDER + "  Collapse", name(root).getText().toString());
        root.findViewById(QUOTE_ID).setVisibility(View.VISIBLE);
        CompactChatGptReplies.bind(root);
        Assert.assertEquals(View.VISIBLE, root.findViewById(BODY_ID).getVisibility());
        Assert.assertEquals(SENDER + "  Collapse", name(root).getText().toString());
    }

    @Test
    public void tappingCollapseHidesReplyAgain() {
        AiPreferencesTest.EnabledSettings.compactReplies = true;
        View root = reply("Collapsed again reply");
        CompactChatGptReplies.bind(root);
        clickControl(root);
        clickControl(root);
        Assert.assertEquals(View.GONE, root.findViewById(BODY_ID).getVisibility());
        Assert.assertEquals(SENDER + "  Expand", name(root).getText().toString());
    }

    @Test
    public void leavesReplyWhenSettingOff() {
        View root = reply("Untouched reply");
        CompactChatGptReplies.bind(root);
        Assert.assertEquals(View.VISIBLE, root.findViewById(BODY_ID).getVisibility());
        Assert.assertEquals(SENDER, name(root).getText().toString());
    }

    @Test
    public void leavesUnregisteredRowUntouched() {
        AiPreferencesTest.EnabledSettings.compactReplies = true;
        FrameLayout root = new FrameLayout(Robolectric.buildActivity(Activity.class).get());
        TextView body = new TextView(root.getContext());
        body.setId(BODY_ID);
        root.addView(body);
        CompactChatGptReplies.bind(root);
        Assert.assertEquals(View.VISIBLE, body.getVisibility());
    }

    private static View reply(String text) {
        Activity activity = Robolectric.buildActivity(Activity.class).get();
        FrameLayout root = new FrameLayout(activity);
        TextView body = new TextView(activity);
        body.setId(BODY_ID);
        body.setText(text);
        TextView name = new TextView(activity);
        name.setId(NAME_ID);
        name.setText(SENDER);
        TextView timestamp = new TextView(activity);
        timestamp.setId(TIMESTAMP_ID);
        timestamp.setText("4:13 AM");
        View quote = new View(activity);
        quote.setId(QUOTE_ID);
        View rating = new View(activity);
        rating.setId(RATING_ID);
        for (View child : new View[] { name, quote, body, rating, timestamp }) {
            root.addView(child, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT));
        }
        CompactChatGptReplies.register(root);
        return root;
    }

    private static TextView name(View root) {
        return root.findViewById(NAME_ID);
    }

    private static void clickControl(View root) {
        TextView name = name(root);
        Spanned text = (Spanned) name.getText();
        text.getSpans(0, text.length(), ReplyToggleSpan.class)[0].onClick(name);
    }

    @Implements(value = CompactChatGptReplies.class, isInAndroidSdk = false)
    @SuppressWarnings("unused")
    public static class ReplyViewIds {

        @Implementation
        protected static int bodyId() {
            return BODY_ID;
        }

        @Implementation
        protected static int quoteId() {
            return QUOTE_ID;
        }

        @Implementation
        protected static int ratingId() {
            return RATING_ID;
        }

        @Implementation
        protected static int nameId() {
            return NAME_ID;
        }

        @Implementation
        protected static int timestampId() {
            return TIMESTAMP_ID;
        }

    }

}
