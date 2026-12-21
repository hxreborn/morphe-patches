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

import java.util.HashSet;
import java.util.Set;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class ChatGptReplyViews {

    private static final Set<String> EXPANDED_REPLIES = new HashSet<>();

    private static final String CONTROL_SEPARATOR = "  ";

    private final View root;

    private final TextView body;

    private final View rating;

    private final TextView name;

    private final View timestamp;

    private final int timestampTopMargin;

    private final String expandLabel;

    private final String collapseLabel;

    private CharSequence senderName = "";

    private int quoteVisibility = View.GONE;

    private ChatGptReplyViews(View root, TextView body, View rating, TextView name, View timestamp) {
        this.root = root;
        this.body = body;
        this.rating = rating;
        this.name = name;
        this.timestamp = timestamp;
        this.timestampTopMargin = ((ViewGroup.MarginLayoutParams) timestamp.getLayoutParams()).topMargin;
        this.expandLabel = MenuStrings.text(name.getContext(), "hx_viber_expand_chatgpt_reply", "Expand");
        this.collapseLabel = MenuStrings.text(name.getContext(), "hx_viber_collapse_chatgpt_reply", "Collapse");
        name.setMovementMethod(LinkMovementMethod.getInstance());
    }

    static ChatGptReplyViews find(View root) {
        TextView body = root.findViewById(CompactChatGptReplies.bodyId());
        View rating = root.findViewById(CompactChatGptReplies.ratingId());
        TextView name = root.findViewById(CompactChatGptReplies.nameId());
        View timestamp = root.findViewById(CompactChatGptReplies.timestampId());
        if (body == null || rating == null || name == null || timestamp == null) {
            return null;
        }
        return new ChatGptReplyViews(root, body, rating, name, timestamp);
    }

    void bind() {
        CharSequence shownName = this.name.getText();
        if (!(shownName instanceof Spanned)
                || ((Spanned) shownName).getSpans(0, shownName.length(), ReplyToggleSpan.class).length == 0) {
            this.senderName = shownName;
        }
        View quote = this.root.findViewById(CompactChatGptReplies.quoteId());
        this.quoteVisibility = (quote != null) ? quote.getVisibility() : View.GONE;
        show(EXPANDED_REPLIES.contains(replyKey()));
    }

    void toggle() {
        String key = replyKey();
        boolean expanded = !EXPANDED_REPLIES.remove(key);
        if (expanded) {
            EXPANDED_REPLIES.add(key);
        }
        show(expanded);
    }

    private String replyKey() {
        return this.body.getText().toString();
    }

    private void show(boolean expanded) {
        int contentVisibility = expanded ? View.VISIBLE : View.GONE;
        this.body.setVisibility(contentVisibility);
        this.rating.setVisibility(contentVisibility);
        View quote = this.root.findViewById(CompactChatGptReplies.quoteId());
        if (quote != null) {
            quote.setVisibility(expanded ? this.quoteVisibility : View.GONE);
        }
        this.name.setText(nameWithControl(expanded));
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) this.timestamp.getLayoutParams();
        params.topMargin = expanded ? this.timestampTopMargin : timestampOnNameLine();
        this.timestamp.setLayoutParams(params);
    }

    private CharSequence nameWithControl(boolean expanded) {
        String label = expanded ? this.collapseLabel : this.expandLabel;
        SpannableStringBuilder text = new SpannableStringBuilder(this.senderName).append(CONTROL_SEPARATOR);
        int start = text.length();
        text.append(label);
        text.setSpan(new ReplyToggleSpan(this), start, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    private int timestampOnNameLine() {
        int unspecified = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        this.name.measure(unspecified, unspecified);
        this.timestamp.measure(unspecified, unspecified);
        return -(this.name.getMeasuredHeight() + this.timestamp.getMeasuredHeight()) / 2;
    }

}
