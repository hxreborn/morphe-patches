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
package app.hxreborn.extension.proton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.RequiresApi;

import app.hxreborn.extension.shared.patchesmenu.ChoiceAction;
import app.hxreborn.extension.shared.patchesmenu.MenuConfirmation;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase implements SettingsScreen {

    public static final int CARD_PADDING_DP = 16;

    public static final int ROW_TITLE_SP = 16;

    public static final int ROW_SUMMARY_SP = 14;

    public static final float DISABLED_ROW_ALPHA = 0.5f;

    static final int BACK_TOUCH_TARGET_DP = 48;

    private static final int SCREEN_INSET_DP = 16;

    private static final int SCREEN_TOP_PADDING_DP = 0;

    private static final int SCREEN_BOTTOM_PADDING_DP = 24;

    private static final int APP_BAR_START_PADDING_DP = 4;

    private static final int APP_BAR_VERTICAL_PADDING_DP = 8;

    private static final int APP_BAR_TITLE_SP = 22;

    private static final int APP_BAR_TITLE_START_DP = 4;

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int CARD_RADIUS_DP = 16;

    private static final int DIVIDER_DP = 1;

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int CHEVRON_SIZE_DP = 24;

    private static final int ROW_CONTROL_START_MARGIN_DP = 16;

    private static final int SWATCH_SIZE_DP = 26;

    private static final int FIELD_VERTICAL_PADDING_DP = 4;

    private static final int FIELD_LABEL_WIDTH_DP = 120;

    private static final int SECTION_LABEL_INSET_DP = 4;

    private static final int SECTION_LABEL_TOP_DP = 20;

    private static final int SECTION_LABEL_BOTTOM_DP = 12;

    private static final int SECTION_LABEL_SP = 16;

    private static final int FIELD_TEXT_SP = 14;

    private int screenBackgroundColor;

    private int cardBackgroundColor;

    private int textNormColor;

    private int textWeakColor;

    private int iconDisabledColor;

    private ScrollView content;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(PatchesTheme.withNightMode(base));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(createContent());
    }

    @Override
    protected void initializeSettings() {
        final int backgroundNormColor = PatchesTheme.backgroundNorm(this);
        this.screenBackgroundColor = (AmoledTheme.isEnabled() && PatchesTheme.isDark(backgroundNormColor)) ? Color.BLACK
                : backgroundNormColor;
        this.cardBackgroundColor = PatchesTheme.backgroundSecondary(this);
        this.textNormColor = PatchesTheme.textNorm(this);
        this.textWeakColor = PatchesTheme.textWeak(this);
        this.iconDisabledColor = PatchesTheme.iconDisabled(this);

    }

    @Override
    protected SettingsStyle createStyle() {
        return new SettingsStyle(this, this.screenBackgroundColor, this.cardBackgroundColor, this.textNormColor,
                this.textWeakColor);
    }

    @Override
    protected boolean showScreenOnCreate() {
        return false;
    }

    @Override
    protected boolean styleSystemBarsOnCreate() {
        return false;
    }

    @Override
    protected View createContent() {
        return new PatchesSettingsPanel(this).createContent();
    }

    @Override
    protected boolean resetToDefaults() {
        return preferencesForRestart().edit().clear().commit();
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    @Override
    protected String logTag() {
        return "hxProton";
    }

    @Override
    protected String restartMessage() {
        CharSequence appName = getApplicationInfo().loadLabel(getPackageManager());
        return appName + " must restart to apply the change.";
    }

    @Override
    protected void showConfirmation(MenuConfirmation confirmation) {
        PatchesDialog.showConfirmation(this, confirmation);
    }

    @Override
    protected void onResume() {
        super.onResume();
        recreateContent();
    }

    ScrollView prepareScreen(LinearLayout screen) {
        screen.setBackgroundColor(this.screenBackgroundColor);
        screen.setPadding(0, systemBarHeight("status_bar_height", 24), 0, systemBarHeight("navigation_bar_height", 0));
        screen.addView(header());
        this.content = new ScrollView(this);
        return this.content;
    }

    @Override
    public void recreateContent() {
        if (this.content == null) {
            return;
        }

        this.content.removeAllViews();
        final LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(SCREEN_INSET_DP), dp(SCREEN_TOP_PADDING_DP), dp(SCREEN_INSET_DP),
                dp(SCREEN_BOTTOM_PADDING_DP));

        final AppSettings appSettings = AppSettingsBinding.current();
        final List<View> accountRows = new ArrayList<>();
        appSettings.accountRows(this, accountRows);
        addSection(column, "Accounts", accountRows);

        final List<View> generalRows = new ArrayList<>();
        appSettings.generalRows(this, generalRows);
        addUpgradePromotionRows(this, generalRows);
        addSection(column, "General", generalRows);

        final List<View> layoutRows = new ArrayList<>();
        addNavigationRows(this, layoutRows);
        appSettings.layoutRows(this, layoutRows);
        addSection(column, "Layout", layoutRows);

        final List<View> appearanceRows = new ArrayList<>();
        addAccentColorRows(this, appearanceRows);
        if (AmoledTheme.isPatched()) {
            appearanceRows.add(switchRow(AppliedPatches.amoledDarkThemeName(),
                    AppliedPatches.amoledDarkThemeDescription(), AmoledTheme.isEnabled(),
                    setting(AmoledTheme.KEY, RestartPolicy.REQUIRED, AmoledTheme::isEnabled), (enabled) -> {
                        AmoledTheme.setEnabled(enabled);
                        recreateContent();
                    }));
            if (AmoledTheme.isEnabled()) {
                appearanceRows.add(switchRow("Dim raised surfaces", "Dims bars, cards, buttons and sheets.",
                        AmoledTheme.isDimRaisedSurfacesEnabled(),
                        setting(AmoledTheme.DIM_RAISED_SURFACES_KEY, RestartPolicy.REQUIRED,
                                () -> PatchSettings.isEnabled(AmoledTheme.DIM_RAISED_SURFACES_KEY, false)),
                        (enabled) -> AmoledTheme.setDimRaisedSurfacesEnabled(enabled)));
            }
        }
        if (MaterialSwitches.isPatched()) {
            appearanceRows.add(switchRow(AppliedPatches.materialSwitchesName(),
                    AppliedPatches.materialSwitchesDescription(), MaterialSwitches.isEnabled(),
                    setting(MaterialSwitches.KEY, RestartPolicy.REQUIRED, MaterialSwitches::isEnabled),
                    (enabled) -> MaterialSwitches.setEnabled(enabled)));
        }
        addLoadingIndicatorRows(this, appearanceRows);
        addSection(column, "Appearance", appearanceRows);

        addSection(column, "About", Collections.singletonList(appFields()));

        this.content.addView(column,
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    public static void addUpgradePromotionRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addNavigationRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addAccentColorRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    public static void addLoadingIndicatorRows(PatchesSettingsActivity activity, List<View> rows) {
    }

    private View sectionLabel(String text) {
        final TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(this.textWeakColor);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, SECTION_LABEL_SP);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            label.setAccessibilityHeading(true);
        }
        label.setPadding(dp(SECTION_LABEL_INSET_DP), dp(SECTION_LABEL_TOP_DP), dp(SECTION_LABEL_INSET_DP),
                dp(SECTION_LABEL_BOTTOM_DP));
        return label;
    }

    @Override
    @RequiresApi(Build.VERSION_CODES.O)
    public View sliderRow(String title, int min, int max, int value, boolean enabled, RestartSetting change,
            ValueChangeListener onChange) {
        return new SliderRow(this).create(title, min, max, value, enabled, change, onChange);
    }

    @Override
    public View restartRow() {
        final LinearLayout restart = new LinearLayout(this);
        restart.setGravity(Gravity.CENTER_VERTICAL);
        restart.setPadding(dp(CARD_PADDING_DP), 0, dp(CARD_PADDING_DP), 0);
        final TextView explanation = new TextView(this);
        explanation.setText("Restart to apply changes.");
        explanation.setTextSize(TypedValue.COMPLEX_UNIT_SP, ROW_SUMMARY_SP);
        explanation.setTextColor(this.textWeakColor);
        restart.addView(explanation, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView action = new TextView(this);
        action.setText("Restart");
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, ROW_SUMMARY_SP);
        action.setTextColor(AccentColor.getAccentColor(isDarkTheme()));
        restart.addView(PatchesDialog.configureActionButton(this, action, this::restartWithSavedPreferences));
        return restart;
    }

    @Override
    public View layoutSwitchRow(String title, String summary, final String key, RestartPolicy policy) {
        return switchRow(title, summary, PatchSettings.isEnabled(key, false),
                setting(key, policy, () -> PatchSettings.isEnabled(key, false)),
                (checked) -> PatchSettings.setEnabled(key, checked));
    }

    @Override
    public View switchRow(String title, String summary, boolean checked, RestartSetting change,
            final CheckedChangeListener onChange) {
        return switchRow(title, summary, checked, change, onChange, true);
    }

    public View switchRow(String title, String summary, boolean checked, RestartSetting change,
            final CheckedChangeListener onChange, boolean enabled) {
        final LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP));
        row.setMinimumHeight(dp(ROW_MIN_HEIGHT_DP));
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(this.textNormColor);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ROW_TITLE_SP);
        text.addView(titleView);

        final TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        summaryView.setTextColor(this.textWeakColor);
        summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ROW_SUMMARY_SP);
        text.addView(summaryView);
        row.addView(text);

        final Switch control = new Switch(this);
        control.setContentDescription(title + ". " + summary);
        control.setChecked(checked);
        control.setEnabled(enabled);
        final LinearLayout.LayoutParams controlParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        controlParams.setMarginStart(dp(ROW_CONTROL_START_MARGIN_DP));
        control.setLayoutParams(controlParams);
        styleSwitch(control);
        control.setOnCheckedChangeListener((button, isChecked) -> {
            onChange.onCheckedChanged(isChecked);
            change.changed();
        });
        row.addView(control);

        row.setOnClickListener((ignored) -> control.performClick());
        PatchesTheme.makeClickable(row);
        row.setEnabled(enabled);
        if (!enabled) {
            row.setAlpha(DISABLED_ROW_ALPHA);
        }
        return row;
    }

    public int textNormColor() {
        return this.textNormColor;
    }

    public int textWeakColor() {
        return this.textWeakColor;
    }

    public boolean isDarkTheme() {
        return PatchesTheme.isDark(this.cardBackgroundColor);
    }

    private void styleSwitch(Switch control) {
        SwitchStyle.apply(control, AccentColor.getAccentColor(isDarkTheme()));
    }

    private View header() {
        final LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(APP_BAR_START_PADDING_DP), dp(APP_BAR_VERTICAL_PADDING_DP), dp(SCREEN_INSET_DP),
                dp(APP_BAR_VERTICAL_PADDING_DP));

        final ImageView back = new ImageView(this);
        back.setImageDrawable(PatchesTheme.drawable(this, PatchesTheme.backArrowDrawable()));
        back.setColorFilter(this.textNormColor);
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        back.setPadding(dp(BACK_ICON_INSET_DP), dp(BACK_ICON_INSET_DP), dp(BACK_ICON_INSET_DP), dp(BACK_ICON_INSET_DP));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(BACK_TOUCH_TARGET_DP), dp(BACK_TOUCH_TARGET_DP)));
        back.setClickable(true);
        back.setFocusable(true);
        back.setContentDescription("Back");
        PatchesTheme.makeClickable(back);
        back.setOnClickListener((ignored) -> finish());
        header.addView(back);

        final TextView title = new TextView(this);
        title.setText(PatchesMenu.SETTINGS_ROW_TITLE);
        title.setTextColor(this.textNormColor);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, APP_BAR_TITLE_SP);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setPadding(dp(APP_BAR_TITLE_START_DP), 0, 0, 0);
        header.addView(title);
        return header;
    }

    private void addSection(LinearLayout column, String title, List<View> rows) {
        if (rows.isEmpty()) {
            return;
        }

        column.addView(sectionLabel(title));
        final LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(PatchesTheme.createRoundedRectangle(this, this.cardBackgroundColor, CARD_RADIUS_DP));
        card.setClipToOutline(true);
        for (int index = 0; index < rows.size(); index++) {
            if (index != 0) {
                final View divider = new View(this);
                divider.setBackgroundColor(this.screenBackgroundColor);
                card.addView(divider,
                        new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(DIVIDER_DP)));
            }
            card.addView(rows.get(index));
        }
        column.addView(card);
    }

    @Override
    public View choiceRow(String title, String summary, RestartSetting change, ChoiceAction action) {
        return row(title, summary, () -> action.show(change));
    }

    View choiceRow(String title, String summary, Integer swatchColor, RestartSetting change, ChoiceAction action) {
        return row(title, summary, swatchColor, () -> action.show(change));
    }

    @Override
    public View row(String title, String summary, final Runnable onClick) {
        return row(title, summary, null, onClick);
    }

    View row(String title, String summary, Integer swatchColor, final Runnable onClick) {
        final LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP));
        row.setMinimumHeight(dp(ROW_MIN_HEIGHT_DP));
        row.setClickable(true);
        row.setFocusable(true);
        row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(this.textNormColor);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ROW_TITLE_SP);
        text.addView(titleView);

        if (summary != null) {
            final TextView summaryView = new TextView(this);
            summaryView.setText(summary);
            summaryView.setTextColor(this.textWeakColor);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ROW_SUMMARY_SP);
            text.addView(summaryView);
        }
        row.addView(text);

        if (swatchColor != null) {
            final LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(dp(SWATCH_SIZE_DP),
                    dp(SWATCH_SIZE_DP));
            swatchParams.setMarginStart(dp(ROW_CONTROL_START_MARGIN_DP));
            final View swatchView = new View(this);
            swatchView.setBackground(PatchesTheme.createCircle(swatchColor));
            row.addView(swatchView, swatchParams);
        }

        final ImageView chevron = new ImageView(this);
        chevron.setImageDrawable(PatchesTheme.drawable(this, PatchesTheme.chevronRightDrawable()));
        chevron.setColorFilter(this.iconDisabledColor);
        chevron.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        final LinearLayout.LayoutParams chevronParams = new LinearLayout.LayoutParams(dp(CHEVRON_SIZE_DP),
                dp(CHEVRON_SIZE_DP));
        chevronParams.setMarginStart(dp(ROW_CONTROL_START_MARGIN_DP));
        chevron.setLayoutParams(chevronParams);
        row.addView(chevron);

        row.setOnClickListener((ignored) -> onClick.run());
        PatchesTheme.makeClickable(row);
        return row;
    }

    @SuppressLint("DiscouragedApi")
    private int systemBarHeight(String name, int fallbackDp) {
        final int identifier = getResources().getIdentifier(name, "dimen", "android");
        return (identifier > 0) ? getResources().getDimensionPixelSize(identifier) : dp(fallbackDp);
    }

    @SuppressWarnings("deprecation")
    private String appVersionWithCode() {
        try {
            final PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            return packageInfo.versionName + " (" + packageInfo.versionCode + ")";
        } catch (Throwable ex) {
            return "unknown";
        }
    }

    private LinearLayout fieldColumn() {
        final LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP), dp(CARD_PADDING_DP));
        fields.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return fields;
    }

    private View appFields() {
        final LinearLayout fields = fieldColumn();
        fields.addView(field("App version", appVersionWithCode()));
        fields.addView(field("Patch bundle", PatchesMenu.bundleVersion()));

        final List<String> applied = AppliedPatches.names();
        for (int index = 0; index < applied.size(); index++) {
            fields.addView(field((index != 0) ? "" : "Applied patches", applied.get(index)));
        }
        return fields;
    }

    private View field(String label, String value) {
        final LinearLayout field = new LinearLayout(this);
        field.setOrientation(LinearLayout.HORIZONTAL);
        field.setPadding(0, dp(FIELD_VERTICAL_PADDING_DP), 0, dp(FIELD_VERTICAL_PADDING_DP));
        field.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        final TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(this.textWeakColor);
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, FIELD_TEXT_SP);
        labelView.setLayoutParams(
                new LinearLayout.LayoutParams(dp(FIELD_LABEL_WIDTH_DP), ViewGroup.LayoutParams.WRAP_CONTENT));
        field.addView(labelView);

        final TextView valueView = new TextView(this);
        valueView.setText((value == null || value.isEmpty()) ? "unknown" : value);
        valueView.setTextColor(this.textNormColor);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, FIELD_TEXT_SP);
        valueView.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        field.addView(valueView);
        return field;
    }

    @Override
    public Activity activity() {
        return this;
    }

    public int dp(int value) {
        return PatchesTheme.dpToPx(this, value);
    }

}
