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
package app.hxreborn.extension.deepseek.chat.continuechat;

import java.io.File;
import java.io.IOException;

import android.content.Context;
import android.net.Uri;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class ContinuedChatFilesTest {

    private static final String NAME = "Plan a trip-20261214-160000.txt";

    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void deleteTheFileBehindItsUri() throws IOException {
        File file = ContinuedChatFiles.write(context, NAME, "text");

        ContinuedChatFiles.delete(context, ContinuedChatFiles.uri(context, NAME));

        Assert.assertFalse(file.exists());
    }

    @Test
    public void leaveFilesOfOtherAttachmentsAlone() throws IOException {
        File file = ContinuedChatFiles.write(context, NAME, "text");

        ContinuedChatFiles.delete(context, null);
        ContinuedChatFiles.delete(context,
                Uri.parse("content://" + context.getPackageName() + ".provider/tmp_images/" + Uri.encode(NAME)));
        ContinuedChatFiles.delete(context, Uri.parse("content://media/tmp_images/continued-chats/" + Uri.encode(NAME)));

        Assert.assertTrue(file.exists());
    }

    @Test
    public void deleteFilesLeftByAnEarlierProcess() throws IOException {
        ContinuedChatFiles.write(context, NAME, "text");

        ContinuedChatFiles.deleteAll(context);

        Assert.assertEquals(0, ContinuedChatFiles.directory(context).list().length);
    }

}
