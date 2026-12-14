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
package app.hxreborn.extension.deepseek.paste;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import android.annotation.TargetApi;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.view.ContentInfo;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
@TargetApi(Build.VERSION_CODES.S)
public final class PastedTextAttachment {

    private static final String CLIP_LABEL = "pasted text";

    private static final InputLimit INPUT_LIMIT = new InputLimit();

    private PastedTextAttachment() {
    }

    public static void recordInputLimit(Integer limit) {
        INPUT_LIMIT.record(limit);
    }

    public static ContentInfo attachLongText(ContentInfo content) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !PatchSettings.attachLongPastedText()) {
            return content;
        }
        if (content.getSource() != ContentInfo.SOURCE_CLIPBOARD) {
            return content;
        }
        ClipData clip = content.getClip();
        if (clip.getItemCount() != 1) {
            return content;
        }
        ClipData.Item item = clip.getItemAt(0);
        CharSequence text = item.getText();
        Context context = PatchSettings.applicationContext();
        if (item.getUri() != null || text == null || context == null || !PastedTextFiles.isLong(text.length())
                || !INPUT_LIMIT.allows(text.length())) {
            return content;
        }
        return attach(context, content, text);
    }

    private static ContentInfo attach(Context context, ContentInfo content, CharSequence text) {
        File file = null;
        try {
            file = PastedTextFiles.write(PastedTextFiles.directory(context), text, System.currentTimeMillis());
            Uri uri = PastedTextFiles.uri(context, file.getName());
            ContentResolver resolver = context.getContentResolver();
            try (InputStream opened = resolver.openInputStream(uri)) {
                if (opened == null) {
                    throw new IOException("The pasted text file does not open");
                }
            }
            ClipData converted = ClipData.newUri(resolver, CLIP_LABEL, uri);
            return new ContentInfo.Builder(content).setClip(converted).build();
        } catch (IOException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Attaching the pasted text failed", ex);
            if (file != null) {
                file.delete();
            }
            return content;
        }
    }

}
