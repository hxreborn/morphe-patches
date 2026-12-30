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

import android.annotation.SuppressLint;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.motion.FoldListener;
import app.hxreborn.extension.shared.patchesmenu.motion.FoldingView;

@SuppressLint("ViewConstructor")
final class PatchStatusRow extends LinearLayout {

    private static final float NAME_SP = 16f;

    private static final float DETAIL_SP = 14f;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int ROW_HORIZONTAL_PADDING_DP = 16;

    private static final int ROW_VERTICAL_PADDING_DP = 6;

    private static final int EXPANDED_VERTICAL_PADDING_DP = 10;

    private static final int STATE_START_MARGIN_DP = 16;

    private final AboutContent content;

    private final SettingsStyle style;

    private final CatalogEntry entry;

    private final String state;

    private final TextView name;

    private final FoldingView description;

    private FoldListener foldListener = (size, opacity) -> {
    };

    PatchStatusRow(AboutContent content, CatalogEntry entry, String state) {
        super(content.host.activity());
        this.content = content;
        this.style = content.host.style();
        this.entry = entry;
        this.state = state;
        setGravity(Gravity.CENTER_VERTICAL);
        setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        setVerticalPadding(this.style.dp(ROW_VERTICAL_PADDING_DP));
        this.name = this.style.text(content.patchName(entry), NAME_SP, this.style.primaryText, null);
        this.description = new FoldingView(
                this.style.text(content.patchDescription(entry), DETAIL_SP, this.style.secondaryText, null),
                this::unfold);
        LinearLayout labels = new LinearLayout(getContext());
        labels.setOrientation(VERTICAL);
        labels.addView(this.name);
        labels.addView(this.description);
        addView(labels, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (state != null) {
            LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMarginStart(this.style.dp(STATE_START_MARGIN_DP));
            addView(this.style.text(state, DETAIL_SP, this.style.secondaryText, null), params);
        }
        describe();
    }

    void setFoldListener(FoldListener foldListener) {
        this.foldListener = foldListener;
    }

    boolean isExpandable() {
        return !this.entry.description.isEmpty();
    }

    boolean isExpanded() {
        return this.description.isUnfolded();
    }

    void jumpTo(boolean expanded) {
        this.description.jumpTo(expanded);
        describe();
    }

    void springTo(boolean expanded, long delayMs) {
        this.description.springTo(expanded, delayMs);
        describe();
    }

    private void unfold(float size, float opacity) {
        int folded = this.style.dp(ROW_VERTICAL_PADDING_DP);
        if (size > 0f && this.name.getHeight() > 0) {
            folded = Math.max(folded, (getMinimumHeight() - this.name.getHeight()) / 2);
        }
        setVerticalPadding(folded + Math.round((this.style.dp(EXPANDED_VERTICAL_PADDING_DP) - folded) * size));
        this.foldListener.onFold(size, opacity);
    }

    private void setVerticalPadding(int vertical) {
        int horizontal = this.style.dp(ROW_HORIZONTAL_PADDING_DP);
        setPadding(horizontal, vertical, horizontal, vertical);
    }

    private void describe() {
        StringBuilder text = new StringBuilder(this.name.getText());
        if (this.state != null) {
            text.append(", ").append(this.state);
        }
        if (isExpandable()) {
            text.append(isExpanded()
                    ? ". " + this.content.text("hx_menu_expanded", "Expanded.") + " "
                            + this.content.patchDescription(this.entry)
                    : ". " + this.content.text("hx_menu_collapsed", "Collapsed."));
        }
        setContentDescription(text.toString());
    }

}
