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
package app.hxreborn.extension.shared.glass;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingValue;
import app.hxreborn.extension.shared.patchesmenu.SettingsMenu;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;

public final class NavigationBarPage {

    public static final String TITLE = "Navigation bar";

    public static final String SUMMARY = "Glass, labels and size";

    private static final String NOTE = "Changes here apply after a restart. You will be asked once when you leave.";

    private static final String GLASS_GROUP = "Glass";

    private static final String LABELS_GROUP = "Labels";

    private static final String LABELS_TITLE = "Show labels";

    private static final String LABELS_DESCRIPTION = "Shows the tab names under the icons.";

    private static final String SIZE_GROUP = "Size";

    private static final String DEFAULTS_GROUP = "Defaults";

    private static final String RESET_TITLE = "Reset navigation bar";

    private static final String RESET_DESCRIPTION = "Restores blur, opacity, border, labels and size to their "
            + "defaults. Other patches keep their settings.";

    private static final String RESET_QUESTION = "Reset navigation bar settings?";

    private static final String RESET_ICON_SUFFIX = "reset";

    private static final int NOTE_START_PADDING_DP = 4;

    private static final int NOTE_TOP_PADDING_DP = 8;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int PREVIEW_BOTTOM_GAP_DP = 8;

    private static final int LIST_FADE_EDGE_DP = 24;

    private final Context context;

    private final SettingsMenu menu;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final GlassPreview preview;

    private final List<SliderSetting> glassSettings = new ArrayList<>();

    private final List<FloatingBarSetting> sizeSettings = FloatingBarSetting.sizeSettings();

    private final LinearLayout settingsColumn;

    private NavigationBarPage(Builder builder) {
        this.context = builder.preview.getContext();
        this.menu = builder.menu;
        this.style = builder.style;
        this.rows = builder.rows;
        this.preview = builder.preview;
        this.glassSettings.addAll(builder.glassSettings);
        this.glassSettings.add(FloatingBarSetting.EDGE);
        this.settingsColumn = MenuLayout.createColumn(this.context);
    }

    View create() {
        LinearLayout page = MenuLayout.createColumn(this.context);
        page.setBackgroundColor(this.style.screenBackground);
        page.setOnApplyWindowInsetsListener(NavigationBarPage::applySystemBarInsets);
        page.addView(this.style.appBar(TITLE, this.menu::closePage));
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        previewParams.setMargins(inset, 0, inset, this.style.dp(PREVIEW_BOTTOM_GAP_DP));
        page.addView(this.preview, previewParams);
        this.settingsColumn.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        showSettings();
        ScrollView scroll = new ScrollView(this.context);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(this.style.dp(LIST_FADE_EDGE_DP));
        scroll.addView(this.settingsColumn,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        MenuLayout.addWeightedContent(page, scroll);
        return page;
    }

    private void showSettings() {
        this.settingsColumn.removeAllViews();
        TextView note = this.style.text(NOTE, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        note.setPadding(this.style.dp(NOTE_START_PADDING_DP), this.style.dp(NOTE_TOP_PADDING_DP), 0, 0);
        this.settingsColumn.addView(note);
        addSliders(GLASS_GROUP, this.glassSettings);
        LinearLayout labelsCard = this.rows.card();
        this.rows.switchRow(labelsCard, LabelsSetting.iconName(), LABELS_TITLE, LABELS_DESCRIPTION,
                LabelsSetting.isShown(this.context),
                setting(LabelsSetting.key(), () -> LabelsSetting.isShown(this.context)), (shown) -> {
                    LabelsSetting.setShown(this.context, shown);
                    this.preview.update();
                });
        this.settingsColumn.addView(this.rows.sectionHeader(LABELS_GROUP));
        this.settingsColumn.addView(labelsCard);
        addSliders(SIZE_GROUP, this.sizeSettings);
        LinearLayout defaults = this.rows.card();
        this.rows.actionRow(defaults, FloatingBarSetting.iconPrefix() + RESET_ICON_SUFFIX, RESET_TITLE,
                RESET_DESCRIPTION, this::confirmReset);
        this.settingsColumn.addView(this.rows.sectionHeader(DEFAULTS_GROUP));
        this.settingsColumn.addView(defaults);
    }

    private void addSliders(String group, List<? extends SliderSetting> sliders) {
        LinearLayout card = this.rows.card();
        for (SliderSetting slider : sliders) {
            this.rows.sliderRow(card, slider, setting(slider.key(), () -> slider.read(this.context)),
                    this.preview::update);
        }
        this.settingsColumn.addView(this.rows.sectionHeader(group));
        this.settingsColumn.addView(card);
    }

    private RestartSetting setting(String key, SettingValue value) {
        return this.menu.setting(key, RestartPolicy.ON_LEAVE, value);
    }

    private void confirmReset() {
        this.menu.confirm(MenuConfirmation.reset(RESET_QUESTION, null, this::reset));
    }

    private void reset() {
        for (SliderSetting slider : this.glassSettings) {
            slider.write(this.context, slider.defaultValue());
        }
        for (SliderSetting slider : this.sizeSettings) {
            slider.write(this.context, slider.defaultValue());
        }
        LabelsSetting.reset(this.context);
        showSettings();
        this.preview.update();
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

    public static final class Builder {

        final SettingsMenu menu;

        final List<SliderSetting> glassSettings = new ArrayList<>();

        SettingsStyle style;

        SettingsRows rows;

        GlassPreview preview;

        public Builder(SettingsMenu menu) {
            this.menu = Objects.requireNonNull(menu, "menu");
        }

        public Builder style(SettingsStyle style) {
            this.style = style;
            return this;
        }

        public Builder rows(SettingsRows rows) {
            this.rows = rows;
            return this;
        }

        public Builder preview(GlassPreview preview) {
            this.preview = preview;
            return this;
        }

        public Builder glassSettings(List<? extends SliderSetting> glassSettings) {
            this.glassSettings.addAll(glassSettings);
            return this;
        }

        public void open() {
            Objects.requireNonNull(this.style, "style");
            Objects.requireNonNull(this.rows, "rows");
            Objects.requireNonNull(this.preview, "preview");
            this.menu.openPage(new NavigationBarPage(this).create());
        }

    }

}
