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
package app.hxreborn.extension.viber.chats;

import java.util.HashSet;
import java.util.Set;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class ChatGptReplies {

    private static final Set<String> SHOWN_REPLIES = new HashSet<>();

    private ChatGptReplies() {
    }

    public static void collapse(TextView body, boolean mediaReply) {
        if (mediaReply || !PatchSettings.disableAiFeatures()) {
            return;
        }
        CharSequence reply = body.getText();
        String replyText = reply.toString();
        if (replyText.isEmpty() || SHOWN_REPLIES.contains(replyText)) {
            return;
        }
        SpannableString showLink = new SpannableString(
                MenuStrings.text(body.getContext(), "hx_viber_show_chatgpt_reply", "Show reply"));
        showLink.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                SHOWN_REPLIES.add(replyText);
                body.setText(reply);
            }
        }, 0, showLink.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        body.setText(showLink);
    }

}
