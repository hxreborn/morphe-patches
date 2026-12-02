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
package app.hxreborn.extension.terabox.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MaterialDialogStyle;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.terabox.AppliedPatches;
import app.hxreborn.extension.terabox.AppliedPatches.AppliedPatch;
import app.hxreborn.extension.terabox.BuildConfig;
import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.navigation.NavigationTab;
import app.hxreborn.extension.terabox.navigation.StartPage;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final int APP_BAR_HEIGHT_DP = 64;

    private static final int APP_BAR_START_PADDING_DP = 4;

    private static final int BACK_TOUCH_TARGET_DP = 48;

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int TITLE_START_PADDING_DP = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int CONFIRMATION_MAX_WIDTH_DP = 360;

    private static final int CONFIRMATION_SIDE_MARGIN_DP = 24;

    private static final String START_PAGE_DESCRIPTION = "Chooses the tab shown at launch.";

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        this(activity, new SettingsStyle(activity));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style) {
        this(activity, style, new SettingsRows(activity, style));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style, SettingsRows rows) {
        super(activity, createMenuDialog(activity, 0));
        this.activity = activity;
        configureRestart("TeraBox must restart to apply the change.", PatchSettings.LOG_TAG, this::restartApp);
        this.style = style;
        this.rows = rows;
        this.dialog = dialog();
        this.dialog.getContext().getTheme().setTo(activity.getTheme());
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll = new ScrollView(activity);
    }

    void show() {
        LinearLayout screen = new LinearLayout(this.activity);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        screen.addView(appBar());
        refreshContent(this.scroll);
        screen.addView(this.scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        this.dialog.setContentView(screen);
        Window window = this.dialog.getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            styleWindow(window);
        }
        this.dialog.show();
    }

    private View appBar() {
        LinearLayout bar = new LinearLayout(this.activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(this.style.dp(APP_BAR_START_PADDING_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0);
        bar.setMinimumHeight(this.style.dp(APP_BAR_HEIGHT_DP));
        ImageView back = new ImageView(this.activity);
        back.setImageDrawable(this.style.backIcon(this.style.primaryText));
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = this.style.dp(BACK_ICON_INSET_DP);
        back.setPadding(inset, inset, inset, inset);
        back.setContentDescription("Back");
        back.setBackground(this.style.ripple(BACK_TOUCH_TARGET_DP / 2));
        back.setOnClickListener((view) -> this.dialog.dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(this.style.dp(BACK_TOUCH_TARGET_DP),
                this.style.dp(BACK_TOUCH_TARGET_DP)));
        TextView title = this.style.text(PatchesMenu.SETTINGS_ROW_TITLE, SettingsStyle.BAR_TITLE_SP,
                this.style.primaryText, this.style.medium);
        title.setPadding(this.style.dp(TITLE_START_PADDING_DP), 0, 0, 0);
        SettingsStyle.markHeading(title);
        bar.addView(title);
        return bar;
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        LinearLayout navigation = this.rows.card();
        if (AppliedPatches.startPage()) {
            this.rows.choiceRow(navigation, "hx_terabox_ic_start_page", AppliedPatches.startPageName(),
                    START_PAGE_DESCRIPTION, StartPage.saved().label,
                    setting(StartPage.KEY, RestartPolicy.REQUIRED, StartPage::saved), this::chooseStartPage);
        }
        if (AppliedPatches.hideNavigationButtons()) {
            for (NavigationTab tab : NavigationTab.values()) {
                this.rows.switchRow(navigation, tab.icon, tab.title(), tab.description(), tab.isHidden(),
                        setting(tab.key(), RestartPolicy.REQUIRED, tab::isHidden), tab::setHidden);
            }
        }
        addSection(column, "Navigation", navigation);
        LinearLayout home = this.rows.card();
        addSwitch(home, AppliedPatches.hideHomeShortcuts(), AppliedPatches.hideHomeShortcutsName(),
                AppliedPatches.HIDE_HOME_SHORTCUTS, AppliedPatches.hideHomeShortcutsDescription(),
                "hx_terabox_ic_shortcuts", RestartPolicy.REQUIRED);
        addSwitch(home, AppliedPatches.removeRecentPanel(), AppliedPatches.removeRecentPanelName(),
                AppliedPatches.REMOVE_RECENT_PANEL, AppliedPatches.removeRecentPanelDescription(),
                "hx_terabox_ic_recent", RestartPolicy.LIVE);
        addSection(column, "Home", home);
        LinearLayout backup = this.rows.card();
        addSwitch(backup, AppliedPatches.showBackupCount(), AppliedPatches.showBackupCountName(),
                AppliedPatches.SHOW_BACKUP_COUNT, "Shows remaining backup files.", "hx_terabox_ic_backup",
                RestartPolicy.REQUIRED);
        addSection(column, "Backup", backup);
        LinearLayout files = this.rows.card();
        addSwitch(files, AppliedPatches.sortByOriginalDate(), AppliedPatches.sortByOriginalDateName(),
                AppliedPatches.SORT_BY_ORIGINAL_DATE, AppliedPatches.sortByOriginalDateDescription(),
                "hx_terabox_ic_sort", RestartPolicy.REQUIRED);
        addSection(column, "Files", files);
        LinearLayout videos = this.rows.card();
        addSwitch(videos, AppliedPatches.hideVideoRecommendations(), AppliedPatches.hideVideoRecommendationsName(),
                AppliedPatches.HIDE_VIDEO_RECOMMENDATIONS, AppliedPatches.hideVideoRecommendationsDescription(),
                "hx_terabox_ic_video", RestartPolicy.LIVE);
        addSwitch(videos, AppliedPatches.unlockPremium(), AppliedPatches.unlockPremiumName(),
                AppliedPatches.UNLOCK_PREMIUM, AppliedPatches.unlockPremiumDescription(), "hx_terabox_ic_premium",
                RestartPolicy.LIVE);
        addSection(column, "Videos", videos);
        LinearLayout ads = this.rows.card();
        addSwitch(ads, AppliedPatches.hideAds(), AppliedPatches.hideAdsName(), AppliedPatches.HIDE_ADS,
                AppliedPatches.hideAdsDescription(), "hx_terabox_ic_ads", RestartPolicy.LIVE);
        addSwitch(ads, AppliedPatches.hidePromotions(), AppliedPatches.hidePromotionsName(),
                AppliedPatches.HIDE_PROMOTIONS, AppliedPatches.hidePromotionsDescription(), "hx_terabox_ic_promotions",
                RestartPolicy.LIVE);
        addSection(column, "Ads", ads);
        column.addView(this.rows.resetButton(() -> confirmReset(PatchSettings::resetToDefaults,
                () -> refreshContent(this.scroll), this::requestRestartIfPending)));
        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, "hx_terabox_ic_info", "hx_terabox_ic_patches", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);
        LinearLayout applied = this.rows.card();
        for (AppliedPatch patch : AppliedPatches.applied()) {
            this.rows.expandableRow(applied, patch.icon, patch.name, patch.description);
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private void addSwitch(LinearLayout card, boolean applied, String title, String key, String description,
            String icon, RestartPolicy policy) {
        if (!applied) {
            return;
        }
        this.rows.switchRow(card, icon, title, description, PatchSettings.isEnabled(key),
                setting(key, policy, () -> PatchSettings.isEnabled(key)),
                (enabled) -> PatchSettings.setEnabled(key, enabled));
    }

    private void chooseStartPage(RestartSetting setting) {
        StartPage current = StartPage.saved();
        StartPage[] pages = StartPage.values();
        String[] labels = new String[pages.length];
        for (int index = 0; index < pages.length; index++) {
            labels[index] = pages[index].label;
        }
        AlertDialog chooser = new AlertDialog.Builder(this.activity).setTitle(AppliedPatches.startPageName())
            .setSingleChoiceItems(labels, current.ordinal(), (dialog, which) -> {
                dialog.dismiss();
                if (pages[which] != current) {
                    StartPage.save(pages[which]);
                    refreshContent(this.scroll);
                    setting.changed();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
        styleConfirmation(chooser);
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        super.styleConfirmation(confirmation);
        Window window = confirmation.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(this.style.rounded(this.style.cardSurface, SettingsStyle.CARD_RADIUS_DP));
            int available = this.activity.getResources().getDisplayMetrics().widthPixels
                    - 2 * this.style.dp(CONFIRMATION_SIDE_MARGIN_DP);
            window.setLayout(Math.min(this.style.dp(CONFIRMATION_MAX_WIDTH_DP), available),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            styleConfirmationText(window.getDecorView());
        }
        MaterialDialogStyle.tintChoices(confirmation, this.style);
    }

    private void styleConfirmationText(View view) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(this.style.primaryText);
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                styleConfirmationText(group.getChildAt(index));
            }
        }
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                android.content.Context.MODE_PRIVATE), PatchSettings.LOG_TAG);
    }

    @SuppressWarnings("deprecation")
    private void styleWindow(Window window) {
        window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        int flags = this.activity.getWindow().getDecorView().getSystemUiVisibility();
        window.getDecorView().setSystemUiVisibility(flags);
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
