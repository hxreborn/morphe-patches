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
package app.hxreborn.extension.pepper.layout;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.pepper.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.LargeTopAppBar;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@SuppressWarnings("unused")
public final class CardDensityPage {

    private static final String TITLE = "Compact deal cards";

    private static final String ICON = "hx_pepper_ic_view_agenda";

    private static final String PREVIEW_GROUP = "Preview";

    private static final String DENSITY_GROUP = "Card density";

    private static final String NOTE = "Changes here apply after a restart. You will be asked once when you leave.";

    private static final String SAVE_FAILED = "Couldn't save settings. Try again.";

    private static final int ROW_MIN_HEIGHT_DP = 64;

    private static final int ROW_PADDING_DP = 16;

    private static final int RADIO_GAP_DP = 16;

    private static final int DETAIL_TOP_MARGIN_DP = 2;

    private static final int NOTE_TOP_MARGIN_DP = 16;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private final Activity activity;

    private final PatchesSettingsDialogBase menu;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final RestartSetting setting;

    private final Runnable refreshMenu;

    private final CardDensityPreview preview;

    private final LinearLayout choices;

    private CardDensityPage(PatchesSettingsDialogBase menu, RestartSetting setting, Runnable refreshMenu) {
        this.activity = menu.activity();
        this.menu = menu;
        this.style = menu.style();
        this.rows = menu.rows();
        this.setting = setting;
        this.refreshMenu = refreshMenu;
        this.preview = new CardDensityPreview(this.activity, this.style);
        this.choices = this.rows.card();
    }

    public static void addRow(LinearLayout card, PatchesSettingsDialogBase menu, Runnable refreshMenu) {
        Activity activity = menu.activity();
        CardDensity density = CardDensity.read(activity);
        RestartSetting setting = menu.setting(PatchSettings.DEAL_CARD_DENSITY, RestartPolicy.ON_LEAVE,
                () -> CardDensity.read(activity).key);
        menu.rows().patchStates().report(TITLE, density != CardDensity.DEFAULT);
        menu.rows()
            .pageRow(card, ICON, TITLE, density.label,
                    () -> menu.openPage(new CardDensityPage(menu, setting, refreshMenu).create()));
    }

    private View create() {
        LinearLayout column = MenuLayout.createColumn(this.activity);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        column.addView(this.rows.sectionHeader(PREVIEW_GROUP));
        column.addView(this.preview.view());
        column.addView(this.rows.sectionHeader(DENSITY_GROUP));
        column.addView(this.choices);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = this.style.dp(NOTE_TOP_MARGIN_DP);
        column.addView(this.rows.note(NOTE), noteParams);
        showSelection(CardDensity.read(this.activity));
        LargeTopAppBar appBar = this.style.largeTopAppBar(TITLE, this.menu::closePage, null);
        ScrollView scroll = new ScrollView(this.activity);
        this.style.fadeScrollEdges(scroll);
        scroll.addView(appBar.wrapWithLargeTitle(column),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        appBar.collapseOnScroll(scroll);
        LinearLayout page = MenuLayout.createColumn(this.activity);
        page.setBackgroundColor(this.style.screenBackground);
        page.setOnApplyWindowInsetsListener(CardDensityPage::applySystemBarInsets);
        page.addView(appBar.pinnedRow());
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    private void showSelection(CardDensity selected) {
        this.choices.removeAllViews();
        View selectedRow = null;
        for (CardDensity density : CardDensity.values()) {
            View row = radioRow(density, density == selected);
            this.rows.addRow(this.choices, row);
            if (density == selected) {
                selectedRow = row;
            }
        }
        if (selectedRow != null && selectedRow.getBackground() instanceof RippleDrawable ripple
                && ripple.getDrawable(0) instanceof GradientDrawable surface) {
            surface.setColor(this.style.secondaryContainer);
        }
        this.preview.show(selected);
    }

    private View radioRow(CardDensity density, boolean selected) {
        LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        int padding = this.style.dp(ROW_PADDING_DP);
        row.setPaddingRelative(padding, 0, padding, 0);
        RadioButton radio = new RadioButton(this.activity);
        radio.setChecked(selected);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        radio.setButtonTintList(new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { this.style.accent, this.style.secondaryText }));
        LinearLayout.LayoutParams radioParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        radioParams.setMarginEnd(this.style.dp(RADIO_GAP_DP));
        row.addView(radio, radioParams);
        LinearLayout labels = new LinearLayout(this.activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.text(density.label, SettingsStyle.ROW_TITLE_SP, this.style.primaryText, null));
        TextView detail = this.style.text(density.detail, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        detailParams.topMargin = this.style.dp(DETAIL_TOP_MARGIN_DP);
        labels.addView(detail, detailParams);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setContentDescription(density.label + ", " + density.detail);
        row.setSelected(selected);
        row.setOnClickListener((view) -> select(density));
        return row;
    }

    private void select(CardDensity density) {
        if (density == CardDensity.read(this.activity)) {
            return;
        }
        if (!density.save(this.activity)) {
            Toast.makeText(this.activity, SAVE_FAILED, Toast.LENGTH_SHORT).show();
            return;
        }
        showSelection(density);
        this.refreshMenu.run();
        this.setting.changed();
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
