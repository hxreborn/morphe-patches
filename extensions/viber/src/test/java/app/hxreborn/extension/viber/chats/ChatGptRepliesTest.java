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
import android.text.style.ClickableSpan;
import android.widget.TextView;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AiPreferencesTest.EnabledSettings.class,
        instrumentedPackages = "app.hxreborn.extension.viber")
public class ChatGptRepliesTest {

    private static final String SHOW_REPLY = "Show reply";

    private static final String REPLY = "Here is the answer";

    private static final String OTHER_REPLY = "Here is another answer";

    @After
    public void resetSetting() {
        AiPreferencesTest.EnabledSettings.enabled = true;
        AiPreferencesTest.EnabledSettings.compactReplies = false;
    }

    @Test
    public void replacesReplyWithShowLink() {
        TextView body = body(REPLY);
        ChatGptReplies.collapse(body, false);
        Assert.assertEquals(SHOW_REPLY, body.getText().toString());
    }

    @Test
    public void tappingShowLinkRestoresReplyAndKeepsItShownOnRebind() {
        TextView body = body(OTHER_REPLY);
        ChatGptReplies.collapse(body, false);
        Spanned link = (Spanned) body.getText();
        link.getSpans(0, link.length(), ClickableSpan.class)[0].onClick(body);
        Assert.assertEquals(OTHER_REPLY, body.getText().toString());
        ChatGptReplies.collapse(body, false);
        Assert.assertEquals(OTHER_REPLY, body.getText().toString());
    }

    @Test
    public void leavesMediaRepliesAndEmptyBodies() {
        TextView media = body("Photo caption");
        ChatGptReplies.collapse(media, true);
        Assert.assertEquals("Photo caption", media.getText().toString());
        TextView empty = body("");
        ChatGptReplies.collapse(empty, false);
        Assert.assertEquals("", empty.getText().toString());
    }

    @Test
    public void leavesReplyWhenSettingDisabled() {
        AiPreferencesTest.EnabledSettings.enabled = false;
        TextView body = body("Disabled setting reply");
        ChatGptReplies.collapse(body, false);
        Assert.assertEquals("Disabled setting reply", body.getText().toString());
    }

    @Test
    public void leavesReplyWhenCompactRepliesOn() {
        AiPreferencesTest.EnabledSettings.compactReplies = true;
        TextView body = body("Compact reply");
        ChatGptReplies.collapse(body, false);
        Assert.assertEquals("Compact reply", body.getText().toString());
    }

    private static TextView body(String text) {
        TextView body = new TextView(Robolectric.buildActivity(Activity.class).get());
        body.setText(text);
        return body;
    }

}
