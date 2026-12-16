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
package app.hxreborn.extension.deepseek.statistics;

import java.util.List;

import android.util.Log;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import app.hxreborn.extension.deepseek.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class FragmentTextTest {

    private static final String PRIVATE_MARKER = "private-marker-4821";

    private static final String REPLY = "[{\"type\":\"THINK\",\"content\":\"hmm\"},"
            + "{\"type\":\"SEARCH\",\"content\":\"ignored\"},{\"type\":\"RESPONSE\",\"content\":\"Hello\"}]";

    @Test
    public void countReplyTextAndReasoningSeparately() {
        FragmentCharacters counted = FragmentText.characters(REPLY, false);

        Assert.assertEquals(5, counted.text);
        Assert.assertEquals(3, counted.reasoning);
    }

    @Test
    public void countRequestTextForYourMessage() {
        FragmentCharacters counted = FragmentText.characters("[{\"type\":\"REQUEST\",\"content\":\"Hi there\"}]", true);

        Assert.assertEquals(8, counted.text);
        Assert.assertEquals(0, counted.reasoning);
    }

    @Test
    public void ignoreRequestFragmentsInReplies() {
        FragmentCharacters counted = FragmentText.characters("[{\"type\":\"REQUEST\",\"content\":\"Hi\"}]", false);

        Assert.assertEquals(0, counted.text);
    }

    @Test
    public void useTemplateResponseWhenNoResponseExists() {
        FragmentCharacters counted = FragmentText.characters("[{\"type\":\"TEMPLATE_RESPONSE\",\"content\":\"Sorry\"}]",
                false);

        Assert.assertEquals(5, counted.text);
    }

    @Test
    public void preferResponseOverTemplateResponse() {
        FragmentCharacters counted = FragmentText.characters(
                "[{\"type\":\"TEMPLATE_RESPONSE\",\"content\":\"Sorry\"},{\"type\":\"RESPONSE\",\"content\":\"Yes\"}]",
                false);

        Assert.assertEquals(3, counted.text);
    }

    @Test
    public void countSurrogatePairsOnce() {
        FragmentCharacters counted = FragmentText
            .characters("[{\"type\":\"RESPONSE\",\"content\":\"a\\ud83d\\ude00b\"}]", false);

        Assert.assertEquals(3, counted.text);
    }

    @Test
    public void countMalformedJsonAsZero() {
        Assert.assertEquals(0, FragmentText.characters("[{\"type\":", false).text);
    }

    @Test
    public void logAFixedWarningWithoutThePayloadForMalformedJson() {
        FragmentText.characters("[{\"type\":\"" + PRIVATE_MARKER, false);

        List<ShadowLog.LogItem> warnings = ShadowLog.getLogsForTag(PatchSettings.LOG_TAG);
        Assert.assertEquals(1, warnings.size());
        Assert.assertEquals(Log.WARN, warnings.get(0).type);
        Assert.assertEquals("Reading chat fragments failed", warnings.get(0).msg);
        Assert.assertNull(warnings.get(0).throwable);
    }

    @Test
    public void countNullFragmentsAsZero() {
        Assert.assertEquals(0, FragmentText.characters(null, false).text);
    }

    @Test
    public void countNonArrayJsonAsZero() {
        Assert.assertEquals(0, FragmentText.characters("{\"type\":\"RESPONSE\"}", false).text);
    }

    @Test
    public void skipFragmentsWithoutStringContent() {
        FragmentCharacters counted = FragmentText.characters(
                "[{\"type\":\"RESPONSE\",\"content\":null},{\"type\":\"RESPONSE\"},3,{\"type\":\"RESPONSE\",\"content\":\"ok\"}]",
                false);

        Assert.assertEquals(2, counted.text);
    }

}
