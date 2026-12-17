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

import java.util.List;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class ParagraphCard {

    private static final float TITLE_SP = 16f;

    private static final int CARD_RADIUS_DP = 20;

    private static final int CARD_PADDING_DP = 16;

    private static final int PARAGRAPH_GAP_DP = 10;

    private static final int HEADING_EXTRA_GAP_DP = 8;

    private ParagraphCard() {
    }

    static View create(SettingsStyle style, Context context, List<TextParagraph> paragraphs) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(style.rounded(style.cardSurface, CARD_RADIUS_DP));
        int padding = style.dp(CARD_PADDING_DP);
        card.setPadding(padding, padding, padding, padding);
        for (TextParagraph paragraph : paragraphs) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (card.getChildCount() > 0) {
                params.topMargin = style.dp(gapDp(paragraph.style));
            }
            card.addView(text(style, paragraph), params);
        }
        return card;
    }

    private static int gapDp(ParagraphStyle paragraphStyle) {
        switch (paragraphStyle) {
            case HEADING:
                return PARAGRAPH_GAP_DP + HEADING_EXTRA_GAP_DP;
            case LINK:
                return 0;
            default:
                return PARAGRAPH_GAP_DP;
        }
    }

    private static TextView text(SettingsStyle style, TextParagraph paragraph) {
        switch (paragraph.style) {
            case TITLE:
                TextView title = style.text(paragraph.text, TITLE_SP, style.primaryText, style.medium);
                SettingsStyle.markHeading(title);
                return title;
            case HEADING:
                TextView heading = style.text(paragraph.text, SettingsStyle.BODY_SP, style.primaryText, style.medium);
                SettingsStyle.markHeading(heading);
                return heading;
            default:
                return style.text(paragraph.text, SettingsStyle.BODY_SP, style.secondaryText, null);
        }
    }

}
