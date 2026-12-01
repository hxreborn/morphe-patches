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
package app.hxreborn.extension.patreon.settings;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.patreon.BuildConfig;
import app.hxreborn.extension.patreon.PatchSettings;
import app.hxreborn.extension.patreon.feed.HomeFeedFilter;
import app.hxreborn.extension.patreon.feed.QuipsAndAutoplay;
import app.hxreborn.extension.patreon.navigation.HomeTab;
import app.hxreborn.extension.patreon.navigation.NavigationButtons;
import app.hxreborn.extension.patreon.promotions.AppPrompts;
import app.hxreborn.extension.patreon.promotions.UpgradePromotions;
import app.hxreborn.extension.patreon.search.SearchSuggestions;
import app.hxreborn.extension.patreon.tracking.Tracking;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsPanel;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity
        extends app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase {

    private static final int APP_BAR_HEIGHT_DP = 64;

    private static final int APP_BAR_START_PADDING_DP = 4;

    private static final int BACK_TOUCH_TARGET_DP = 48;

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int TITLE_START_PADDING_DP = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String QUIPS_ICON = "hx_patreon_ic_quips";

    private static final String TRACKING_ICON = "hx_patreon_ic_tracking";

    private static final String HOME_TAB_ICON = "hx_patreon_ic_home_tab";

    private static final String NAVIGATION_BUTTONS_ICON = "hx_patreon_ic_bottom_navigation";

    private static final String RECOMMENDED_ICON = "hx_patreon_ic_recommended";

    private static final String SEARCH_ICON = "hx_patreon_ic_search";

    private static final String PROMOTIONS_ICON = "hx_patreon_ic_promotions";

    private static final String PROMPTS_ICON = "hx_patreon_ic_prompts";

    private SettingsStyle style;

    private SettingsRows rows;

    @SuppressWarnings("deprecation")
    @SuppressLint("InlinedApi")
    @Override
    protected void styleSystemBars(Window window) {
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        window.getDecorView()
            .setSystemUiVisibility(this.style.dark ? 0
                    : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    @Override
    protected View createScreen() {
        View bar = appBar();
        ScrollView scroll = new ScrollView(this);
        scroll.addView(createContent(),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new PatchesSettingsPanel(this, this.style.screenBackground, bar, scroll).createContent();
    }

    private View appBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(this.style.dp(APP_BAR_START_PADDING_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0);
        bar.setMinimumHeight(this.style.dp(APP_BAR_HEIGHT_DP));

        ImageView back = new ImageView(this);
        back.setImageDrawable(this.style.backIcon(this.style.primaryText));
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = this.style.dp(BACK_ICON_INSET_DP);
        back.setPadding(inset, inset, inset, inset);
        back.setContentDescription("Back");
        back.setBackground(this.style.ripple(BACK_TOUCH_TARGET_DP / 2));
        back.setOnClickListener((view) -> finish());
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
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout feed = this.rows.card();
        if (HomeFeedFilter.isPatched()) {
            this.rows.switchRow(feed, RECOMMENDED_ICON, HomeFeedFilter.patchName(), HomeFeedFilter.patchDescription(),
                    HomeFeedFilter.isEnabled(),
                    setting(HomeFeedFilter.HIDE_RECOMMENDED_CREATORS, RestartPolicy.LIVE,
                            () -> HomeFeedFilter.isEnabled()),
                    (enabled) -> PatchSettings.setEnabled(HomeFeedFilter.HIDE_RECOMMENDED_CREATORS, enabled));
        }
        if (HomeTab.isPatched()) {
            this.rows.switchRow(feed, HOME_TAB_ICON, HomeTab.patchName(), HomeTab.patchDescription(),
                    HomeTab.isHidden(),
                    setting(HomeTab.HIDE_HOME_TAB, RestartPolicy.REQUIRED, () -> HomeTab.isHidden()),
                    (hidden) -> PatchSettings.setEnabled(HomeTab.HIDE_HOME_TAB, hidden));
        }
        if (QuipsAndAutoplay.isPatched()) {
            this.rows.switchRow(feed, QUIPS_ICON, QuipsAndAutoplay.patchName(), QuipsAndAutoplay.patchDescription(),
                    QuipsAndAutoplay.isDisabled(),
                    setting(QuipsAndAutoplay.DISABLE_QUIPS_AND_AUTOPLAY, RestartPolicy.REQUIRED,
                            () -> QuipsAndAutoplay.isDisabled()),
                    (disabled) -> PatchSettings.setEnabled(QuipsAndAutoplay.DISABLE_QUIPS_AND_AUTOPLAY, disabled));
        }
        addSection(column, "Feed", feed);

        LinearLayout search = this.rows.card();
        if (SearchSuggestions.isPatched()) {
            this.rows.switchRow(search, SEARCH_ICON, SearchSuggestions.patchName(),
                    SearchSuggestions.patchDescription(), SearchSuggestions.isEnabled(),
                    setting(SearchSuggestions.HIDE_SEARCH_SUGGESTIONS, RestartPolicy.LIVE,
                            () -> SearchSuggestions.isEnabled()),
                    (enabled) -> PatchSettings.setEnabled(SearchSuggestions.HIDE_SEARCH_SUGGESTIONS, enabled));
        }
        addSection(column, "Search", search);

        LinearLayout navigation = this.rows.card();
        if (NavigationButtons.isPatched()) {
            for (int index = 0; index < NavigationButtons.TABS.length; index++) {
                String tab = NavigationButtons.TABS[index];
                String label = NavigationButtons.TAB_LABELS[index];
                this.rows.switchRow(navigation, NavigationButtons.TAB_ICONS[index], "Hide " + label,
                        NavigationButtons.TAB_DESCRIPTIONS[index], NavigationButtons.isHiddenByUser(tab),
                        setting(NavigationButtons.HIDE_TAB_KEY_PREFIX + tab, RestartPolicy.REQUIRED,
                                () -> NavigationButtons.isHiddenByUser(tab)),
                        (hidden) -> NavigationButtons.setHiddenByUser(tab, hidden));
            }
        }
        addSection(column, "Navigation bar", navigation);

        LinearLayout app = this.rows.card();
        if (UpgradePromotions.isPatched()) {
            this.rows.switchRow(app, PROMOTIONS_ICON, UpgradePromotions.patchName(),
                    UpgradePromotions.patchDescription(), UpgradePromotions.isHidden(),
                    setting(UpgradePromotions.HIDE_UPGRADE_PROMOTIONS, RestartPolicy.LIVE,
                            () -> UpgradePromotions.isHidden()),
                    (hidden) -> PatchSettings.setEnabled(UpgradePromotions.HIDE_UPGRADE_PROMOTIONS, hidden));
        }
        if (AppPrompts.isPatched()) {
            this.rows.switchRow(app, PROMPTS_ICON, AppPrompts.patchName(), AppPrompts.patchDescription(),
                    AppPrompts.isRemoved(),
                    setting(AppPrompts.REMOVE_APP_PROMPTS, RestartPolicy.LIVE, () -> AppPrompts.isRemoved()),
                    (removed) -> PatchSettings.setEnabled(AppPrompts.REMOVE_APP_PROMPTS, removed));
        }
        if (Tracking.isPatched()) {
            this.rows.switchRow(app, TRACKING_ICON, Tracking.patchName(), Tracking.patchDescription(),
                    Tracking.isDisabled(),
                    setting(Tracking.DISABLE_TRACKING, RestartPolicy.REQUIRED, () -> Tracking.isDisabled()),
                    (disabled) -> PatchSettings.setEnabled(Tracking.DISABLE_TRACKING, disabled));
        }
        addSection(column, "App", app);

        column.addView(this.rows.resetButton(this::confirmReset));

        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, "hx_patreon_ic_info", "hx_patreon_ic_patches", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);

        LinearLayout applied = this.rows.card();
        if (QuipsAndAutoplay.isPatched()) {
            this.rows.patchRow(applied, QUIPS_ICON, QuipsAndAutoplay.patchName(), QuipsAndAutoplay.patchDescription());
        }
        if (Tracking.isPatched()) {
            this.rows.patchRow(applied, TRACKING_ICON, Tracking.patchName(), Tracking.patchDescription());
        }
        if (HomeTab.isPatched()) {
            this.rows.patchRow(applied, HOME_TAB_ICON, HomeTab.patchName(), HomeTab.patchDescription());
        }
        if (NavigationButtons.isPatched()) {
            this.rows.patchRow(applied, NAVIGATION_BUTTONS_ICON, NavigationButtons.patchName(), null);
        }
        if (HomeFeedFilter.isPatched()) {
            this.rows.patchRow(applied, RECOMMENDED_ICON, HomeFeedFilter.patchName(),
                    HomeFeedFilter.patchDescription());
        }
        if (SearchSuggestions.isPatched()) {
            this.rows.patchRow(applied, SEARCH_ICON, SearchSuggestions.patchName(),
                    SearchSuggestions.patchDescription());
        }
        if (UpgradePromotions.isPatched()) {
            this.rows.patchRow(applied, PROMOTIONS_ICON, UpgradePromotions.patchName(),
                    UpgradePromotions.patchDescription());
        }
        if (AppPrompts.isPatched()) {
            this.rows.patchRow(applied, PROMPTS_ICON, AppPrompts.patchName(), AppPrompts.patchDescription());
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
    }

    @Override
    protected void initializeSettings() {
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        this.style = new SettingsStyle(this);
        return this.style;
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
    }

    @Override
    protected android.content.SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, MODE_PRIVATE);
    }

    @Override
    protected boolean resetToDefaults() {
        PatchSettings.resetToDefaults();
        return true;
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change.";
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        return builder.show();
    }

}
