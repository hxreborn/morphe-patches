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
package app.hxreborn.extension.localsend.send;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.widget.Toast;

import app.hxreborn.extension.localsend.PatchSettings;

public final class SendClipboardActivity extends Activity {

    private boolean handled;

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus || this.handled) {
            return;
        }
        this.handled = true;
        sendClipboard();
        finish();
    }

    private void sendClipboard() {
        SendStrings strings = new SendStrings(this);
        if (!PatchSettings.sendClipboardShortcut(this)) {
            Toast.makeText(this, strings.shortcutOff(), Toast.LENGTH_SHORT).show();
            return;
        }
        CharSequence text = clipboardText();
        if (text == null || text.length() == 0) {
            Toast.makeText(this, strings.clipboardEmpty(), Toast.LENGTH_SHORT).show();
        } else {
            SharedText.sendToApp(this, text);
        }
    }

    private CharSequence clipboardText() {
        ClipData clip = getSystemService(ClipboardManager.class).getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) {
            return null;
        }
        return clip.getItemAt(0).coerceToText(this);
    }

}
