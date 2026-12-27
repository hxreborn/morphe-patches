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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuMotion;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class AboutFooter {

    static final String MADE_BY = "Made by %1$s";

    static final String AUTHOR = "hxreborn";

    private static final float LABEL_SP = 14f;

    private static final int SIDE_MARGIN_DP = 32;

    private static final int AUTHOR_MIN_HEIGHT_DP = 64;

    private static final int AUTHOR_TOP_MARGIN_DP = 12;

    private static final int AVATAR_DP = 48;

    private static final int AVATAR_GAP_DP = 12;

    private final AboutContent content;

    private final SettingsStyle style;

    private AboutFooter(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
    }

    static void addTo(LinearLayout column, AboutContent content) {
        AboutFooter footer = new AboutFooter(content);
        column.addView(footer.author(), footer.params());
    }

    private View author() {
        Drawable avatar = new AuthorAvatar(AuthorPicture.decode(), MenuMotion.isEnabled(this.content.host.activity()));
        TextView label = this.style.text("", LABEL_SP, this.style.secondaryText, null);
        label.setText(emphasizeAuthor(this.content.text("hx_menu_made_by", MADE_BY, AUTHOR)));
        LinearLayout author = new LinearLayout(this.content.host.activity());
        author.setGravity(Gravity.CENTER);
        author.setMinimumHeight(this.style.dp(AUTHOR_MIN_HEIGHT_DP));
        author.setBackground(new RippleDrawable(
                ColorStateList.valueOf(SettingsStyle.colorWithAlpha(this.style.accent, SettingsStyle.PRESSED_ALPHA)),
                null, this.style.rounded(this.style.accent, AUTHOR_MIN_HEIGHT_DP / 2)));
        ImageView image = new ImageView(this.content.host.activity());
        image.setImageDrawable(avatar);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(this.style.dp(AVATAR_DP),
                this.style.dp(AVATAR_DP));
        imageParams.setMarginEnd(this.style.dp(AVATAR_GAP_DP));
        author.addView(image, imageParams);
        author.addView(label);
        author.setOnClickListener((view) -> AboutLinks.openUrl(this.content.host.activity(), AboutLinks.AUTHOR_URL));
        PressFeedback.scaleOnPress(author);
        return author;
    }

    private CharSequence emphasizeAuthor(String text) {
        SpannableString emphasized = new SpannableString(text);
        int start = text.indexOf(AUTHOR);
        if (start >= 0) {
            int end = start + AUTHOR.length();
            emphasized.setSpan(new ForegroundColorSpan(this.style.primaryText), start, end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            emphasized.setSpan(new StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return emphasized;
    }

    private LinearLayout.LayoutParams params() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(AUTHOR_TOP_MARGIN_DP);
        params.setMarginStart(this.style.dp(SIDE_MARGIN_DP));
        params.setMarginEnd(this.style.dp(SIDE_MARGIN_DP));
        return params;
    }

}
