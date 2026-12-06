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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class LinkTiles {

    static final String GITHUB = "GitHub";

    static final String CHANGELOG = "Changelog";

    static final String REPORT_BUG = "Report a bug";

    static final String KOFI = "Support on Ko-fi";

    private static final float LABEL_SP = 14f;

    private static final int TILE_MIN_HEIGHT_DP = 72;

    private static final int TILE_HORIZONTAL_PADDING_DP = 4;

    private static final int TILE_VERTICAL_PADDING_DP = 8;

    private static final int TILE_ICON_DP = 20;

    private static final int TILE_GAP_DP = 6;

    private static final int TILE_SPACING_DP = 2;

    private static final int OUTER_RADIUS_DP = 20;

    private static final int INNER_RADIUS_DP = 4;

    private static final int KOFI_MIN_HEIGHT_DP = 48;

    private static final int KOFI_TOP_MARGIN_DP = 8;

    private static final int KOFI_SIDE_MARGIN_DP = 32;

    private static final int KOFI_ICON_DP = 18;

    private static final int KOFI_GAP_DP = 8;

    private static final int KOFI_RADIUS_DP = 24;

    private final AboutContent content;

    private final SettingsStyle style;

    private final int pressed;

    LinkTiles(AboutContent content) {
        this.content = content;
        this.style = content.host.style();
        this.pressed = SettingsStyle.colorWithAlpha(this.style.primaryText, SettingsStyle.PRESSED_ALPHA);
    }

    View tiles() {
        LinearLayout tiles = new LinearLayout(this.content.host.activity());
        addTile(tiles, AboutIcons.code(this.style.primaryText), this.content.text("hx_menu_github", GITHUB),
                () -> AboutLinks.openUrl(this.content.host.activity(), AboutLinks.GITHUB_URL), true, false);
        addTile(tiles, AboutIcons.history(this.style.primaryText), this.content.text("hx_menu_changelog", CHANGELOG),
                () -> ChangelogPage.open(this.content), false, false);
        addTile(tiles, AboutIcons.bug(this.style.primaryText), this.content.text("hx_menu_report_bug", REPORT_BUG),
                () -> BugReportDialog.show(this.content), false, true);
        return tiles;
    }

    View kofi() {
        LinearLayout button = new LinearLayout(this.content.host.activity());
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(this.style.dp(KOFI_MIN_HEIGHT_DP));
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(SettingsStyle.colorWithAlpha(this.style.accent, SettingsStyle.PRESSED_ALPHA)),
                null, this.style.rounded(this.style.accent, KOFI_RADIUS_DP)));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(KOFI_ICON_DP),
                this.style.dp(KOFI_ICON_DP));
        iconParams.setMarginEnd(this.style.dp(KOFI_GAP_DP));
        ImageView icon = new ImageView(this.content.host.activity());
        icon.setImageDrawable(AboutIcons.heart(this.style.accent));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        button.addView(icon, iconParams);
        button.addView(this.style.text(this.content.text("hx_menu_kofi", KOFI), LABEL_SP, this.style.accent,
                this.style.medium));
        button.setOnClickListener((view) -> AboutLinks.openUrl(this.content.host.activity(), AboutLinks.KOFI_URL));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(KOFI_TOP_MARGIN_DP);
        params.setMarginStart(this.style.dp(KOFI_SIDE_MARGIN_DP));
        params.setMarginEnd(this.style.dp(KOFI_SIDE_MARGIN_DP));
        button.setLayoutParams(params);
        return button;
    }

    private void addTile(LinearLayout tiles, Drawable icon, String label, Runnable action, boolean first,
            boolean last) {
        LinearLayout tile = new LinearLayout(this.content.host.activity());
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setMinimumHeight(this.style.dp(TILE_MIN_HEIGHT_DP));
        tile.setPadding(this.style.dp(TILE_HORIZONTAL_PADDING_DP), this.style.dp(TILE_VERTICAL_PADDING_DP),
                this.style.dp(TILE_HORIZONTAL_PADDING_DP), this.style.dp(TILE_VERTICAL_PADDING_DP));
        tile.setBackground(new RippleDrawable(ColorStateList.valueOf(this.pressed), surface(first, last), null));
        ImageView image = new ImageView(this.content.host.activity());
        image.setImageDrawable(icon);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tile.addView(image, new LinearLayout.LayoutParams(this.style.dp(TILE_ICON_DP), this.style.dp(TILE_ICON_DP)));
        TextView text = this.style.text(label, LABEL_SP, this.style.primaryText, this.style.medium);
        text.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textParams.topMargin = this.style.dp(TILE_GAP_DP);
        tile.addView(text, textParams);
        tile.setOnClickListener((view) -> action.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        if (!first) {
            params.setMarginStart(this.style.dp(TILE_SPACING_DP));
        }
        tiles.addView(tile, params);
    }

    private GradientDrawable surface(boolean first, boolean last) {
        float outer = this.style.dp(OUTER_RADIUS_DP);
        float inner = this.style.dp(INNER_RADIUS_DP);
        float start = first ? outer : inner;
        float end = last ? outer : inner;
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(this.style.cardSurface);
        surface.setCornerRadii(new float[] { start, start, end, end, end, end, start, start });
        return surface;
    }

}
