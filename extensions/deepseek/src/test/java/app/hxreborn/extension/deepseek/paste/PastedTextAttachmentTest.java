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
package app.hxreborn.extension.deepseek.paste;

import java.io.File;

import android.content.ClipData;
import android.net.Uri;
import android.os.Build;
import android.view.ContentInfo;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = Build.VERSION_CODES.S,
        shadows = PastedTextAttachmentTest.AppliedAttachLongPastedText.class)
public final class PastedTextAttachmentTest {

    private static final int LONG_LENGTH = 12000;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        PastedTextAttachment.recordInputLimit(2621440);
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void keepTheClipWhenTheSwitchIsOff() {
        PatchSettings.setEnabled(PatchSettings.ATTACH_LONG_PASTED_TEXT, false);
        ContentInfo content = textContent(LONG_LENGTH, ContentInfo.SOURCE_CLIPBOARD);

        Assert.assertSame(content, PastedTextAttachment.attachLongText(content));
    }

    @Test
    public void keepShortText() {
        ContentInfo content = textContent(9999, ContentInfo.SOURCE_CLIPBOARD);

        Assert.assertSame(content, PastedTextAttachment.attachLongText(content));
    }

    @Test
    public void keepTextThatDoesNotComeFromTheClipboard() {
        ContentInfo content = textContent(LONG_LENGTH, ContentInfo.SOURCE_INPUT_METHOD);

        Assert.assertSame(content, PastedTextAttachment.attachLongText(content));
    }

    @Test
    public void keepClipsThatCarryAUri() {
        ClipData clip = ClipData.newRawUri("image", Uri.parse("content://media/external/images/1"));
        ContentInfo content = new ContentInfo.Builder(clip, ContentInfo.SOURCE_CLIPBOARD).build();

        Assert.assertSame(content, PastedTextAttachment.attachLongText(content));
    }

    @Test
    public void keepClipsWithSeveralItems() {
        ClipData clip = ClipData.newPlainText("text", repeat(LONG_LENGTH));
        clip.addItem(new ClipData.Item(repeat(LONG_LENGTH)));
        ContentInfo content = new ContentInfo.Builder(clip, ContentInfo.SOURCE_CLIPBOARD).build();

        Assert.assertSame(content, PastedTextAttachment.attachLongText(content));
    }

    @Test
    public void convertLongClipboardTextIntoAFileClip() {
        ContentInfo content = textContent(LONG_LENGTH, ContentInfo.SOURCE_CLIPBOARD);

        ContentInfo converted = PastedTextAttachment.attachLongText(content);

        Assert.assertNotSame(content, converted);
        Assert.assertEquals(ContentInfo.SOURCE_CLIPBOARD, converted.getSource());
        Assert.assertEquals(1, converted.getClip().getItemCount());
        Uri uri = converted.getClip().getItemAt(0).getUri();
        Assert.assertEquals("tmp_images", uri.getPathSegments().get(0));
        Assert.assertTrue(PastedTextFiles.isOwn(uri.getLastPathSegment()));
        Assert.assertTrue(
                new File(PastedTextFiles.directory(RuntimeEnvironment.getApplication()), uri.getLastPathSegment())
                    .isFile());
    }

    @Test
    public void addressTheFileThroughTheHostProviderTempImagesPath() {
        Uri uri = PastedTextFiles.uri(RuntimeEnvironment.getApplication(), "pasted-text-1.txt");

        Assert.assertEquals("content", uri.getScheme());
        Assert.assertEquals(RuntimeEnvironment.getApplication().getPackageName() + ".provider", uri.getAuthority());
        Assert.assertEquals("/tmp_images/pasted-text-1.txt", uri.getPath());
    }

    private static ContentInfo textContent(int length, int source) {
        ClipData clip = ClipData.newPlainText("text", repeat(length));
        return new ContentInfo.Builder(clip, source).build();
    }

    private static String repeat(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            text.append('a');
        }
        return text.toString();
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedAttachLongPastedText {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return (AppliedPatches.ATTACH_LONG_PASTED_TEXT.equals(key)) ? key : null;
        }

    }

}
