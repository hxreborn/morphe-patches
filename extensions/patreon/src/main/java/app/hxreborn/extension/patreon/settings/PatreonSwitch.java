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
package app.hxreborn.extension.patreon.settings;

import android.content.Context;

import app.hxreborn.extension.patreon.PatchSettings;
import app.hxreborn.extension.patreon.feed.HomeFeedFilter;
import app.hxreborn.extension.patreon.feed.QuipsAndAutoplay;
import app.hxreborn.extension.patreon.navigation.HomeTab;
import app.hxreborn.extension.patreon.playback.AutomaticPlayback;
import app.hxreborn.extension.patreon.promotions.AppPrompts;
import app.hxreborn.extension.patreon.promotions.UpgradePromotions;
import app.hxreborn.extension.patreon.search.SearchSuggestions;
import app.hxreborn.extension.patreon.tracking.Tracking;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum PatreonSwitch implements PatchSwitch {

    RECOMMENDED_CREATORS(PatreonSection.FEED, HomeFeedFilter.HIDE_RECOMMENDED_CREATORS, "hx_patreon_ic_recommended",
            RestartPolicy.LIVE),
    HOME_TAB(PatreonSection.FEED, HomeTab.HIDE_HOME_TAB, "hx_patreon_ic_home_tab", RestartPolicy.REQUIRED),
    QUIPS_AND_AUTOPLAY(PatreonSection.FEED, QuipsAndAutoplay.DISABLE_QUIPS_AND_AUTOPLAY, "hx_patreon_ic_quips",
            RestartPolicy.REQUIRED),
    AUTOMATIC_PLAYBACK(PatreonSection.PLAYBACK, AutomaticPlayback.STOP_AUTOMATIC_PLAYBACK, "hx_patreon_ic_playback",
            RestartPolicy.LIVE),
    SEARCH_SUGGESTIONS(PatreonSection.SEARCH, SearchSuggestions.HIDE_SEARCH_SUGGESTIONS, "hx_patreon_ic_search",
            RestartPolicy.LIVE),
    UPGRADE_PROMOTIONS(PatreonSection.APP, UpgradePromotions.HIDE_UPGRADE_PROMOTIONS, "hx_patreon_ic_promotions",
            RestartPolicy.LIVE),
    APP_PROMPTS(PatreonSection.APP, AppPrompts.REMOVE_APP_PROMPTS, "hx_patreon_ic_prompts", RestartPolicy.LIVE),
    TRACKING(PatreonSection.APP, Tracking.DISABLE_TRACKING, "hx_patreon_ic_tracking", RestartPolicy.REQUIRED);

    final PatreonSection section;

    private final String key;

    private final String iconName;

    private final RestartPolicy restartPolicy;

    PatreonSwitch(PatreonSection section, String key, String iconName, RestartPolicy restartPolicy) {
        this.section = section;
        this.key = key;
        this.iconName = iconName;
        this.restartPolicy = restartPolicy;
    }

    @Override
    public boolean isApplied() {
        return switch (this) {
            case RECOMMENDED_CREATORS -> HomeFeedFilter.isPatched();
            case HOME_TAB -> HomeTab.isPatched();
            case QUIPS_AND_AUTOPLAY -> QuipsAndAutoplay.isPatched();
            case AUTOMATIC_PLAYBACK -> AutomaticPlayback.isPatched();
            case SEARCH_SUGGESTIONS -> SearchSuggestions.isPatched();
            case UPGRADE_PROMOTIONS -> UpgradePromotions.isPatched();
            case APP_PROMPTS -> AppPrompts.isPatched();
            case TRACKING -> Tracking.isPatched();
        };
    }

    @Override
    public String patchName() {
        return switch (this) {
            case RECOMMENDED_CREATORS -> HomeFeedFilter.patchName();
            case HOME_TAB -> HomeTab.patchName();
            case QUIPS_AND_AUTOPLAY -> QuipsAndAutoplay.patchName();
            case AUTOMATIC_PLAYBACK -> AutomaticPlayback.patchName();
            case SEARCH_SUGGESTIONS -> SearchSuggestions.patchName();
            case UPGRADE_PROMOTIONS -> UpgradePromotions.patchName();
            case APP_PROMPTS -> AppPrompts.patchName();
            case TRACKING -> Tracking.patchName();
        };
    }

    @Override
    public String description(Context context) {
        return switch (this) {
            case RECOMMENDED_CREATORS -> HomeFeedFilter.patchDescription();
            case HOME_TAB -> HomeTab.patchDescription();
            case QUIPS_AND_AUTOPLAY -> QuipsAndAutoplay.patchDescription();
            case AUTOMATIC_PLAYBACK -> AutomaticPlayback.patchDescription();
            case SEARCH_SUGGESTIONS -> SearchSuggestions.patchDescription();
            case UPGRADE_PROMOTIONS -> UpgradePromotions.patchDescription();
            case APP_PROMPTS -> AppPrompts.patchDescription();
            case TRACKING -> Tracking.patchDescription();
        };
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return switch (this) {
            case RECOMMENDED_CREATORS -> HomeFeedFilter.isEnabled();
            case HOME_TAB -> HomeTab.isHidden();
            case QUIPS_AND_AUTOPLAY -> QuipsAndAutoplay.isDisabled();
            case AUTOMATIC_PLAYBACK -> AutomaticPlayback.isStopped();
            case SEARCH_SUGGESTIONS -> SearchSuggestions.isEnabled();
            case UPGRADE_PROMOTIONS -> UpgradePromotions.isHidden();
            case APP_PROMPTS -> AppPrompts.isRemoved();
            case TRACKING -> Tracking.isDisabled();
        };
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(this.key, enabled);
    }

}
