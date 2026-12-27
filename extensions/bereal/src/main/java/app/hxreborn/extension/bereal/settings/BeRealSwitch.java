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
package app.hxreborn.extension.bereal.settings;

import android.content.Context;
import app.morphe.extension.shared.settings.BooleanSetting;

import app.hxreborn.extension.bereal.PatchSettings;
import app.hxreborn.extension.bereal.blur.FriendsPosts;
import app.hxreborn.extension.bereal.camera.LateFlag;
import app.hxreborn.extension.bereal.download.DownloadWatermark;
import app.hxreborn.extension.bereal.download.FriendsPostDownload;
import app.hxreborn.extension.bereal.feed.FriendSuggestions;
import app.hxreborn.extension.bereal.fof.FriendsOfFriendsPrompts;
import app.hxreborn.extension.bereal.fof.FriendsOfFriendsTab;
import app.hxreborn.extension.bereal.gallery.GalleryPhotos;
import app.hxreborn.extension.bereal.header.BeFakeHeader;
import app.hxreborn.extension.bereal.latelabel.LateLabel;
import app.hxreborn.extension.bereal.promos.Promotions;
import app.hxreborn.extension.bereal.seen.ViewReceipts;
import app.hxreborn.extension.bereal.streak.StreakPrompts;
import app.hxreborn.extension.bereal.typing.TypingIndicator;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

enum BeRealSwitch implements PatchSwitch {

    GALLERY_PHOTOS(GalleryPhotos::isPatchIncluded, GalleryPhotos::patchName, GalleryPhotos::patchDescription,
            "ic_photo", PatchSettings.GALLERY_PHOTOS, RestartPolicy.LIVE),
    LATE_FLAG(LateFlag::isPatchIncluded, LateFlag::patchName, LateFlag::patchDescription, "ic_clock",
            PatchSettings.REMOVE_LATE_FLAG, RestartPolicy.LIVE),
    FRIENDS_POSTS(FriendsPosts::isPatchIncluded, FriendsPosts::patchName, FriendsPosts::patchDescription, "ic_eyes",
            PatchSettings.SHOW_FRIENDS_POSTS, RestartPolicy.REQUIRED),
    FRIENDS_DOWNLOAD(FriendsPostDownload::isPatchIncluded, FriendsPostDownload::patchName,
            FriendsPostDownload::patchDescription, "ic_square_and_arrow_down", PatchSettings.SAVE_FRIENDS_BEREALS,
            RestartPolicy.LIVE),
    DOWNLOAD_WATERMARK(DownloadWatermark::isPatchIncluded, DownloadWatermark::patchName,
            DownloadWatermark::patchDescription, "ic_photo_on_rectangle_angled", PatchSettings.REMOVE_WATERMARK,
            RestartPolicy.LIVE),
    FRIEND_SUGGESTIONS(FriendSuggestions::isPatchIncluded, FriendSuggestions::patchName,
            FriendSuggestions::patchDescription, "ic_person_2_foreground_fill", PatchSettings.REMOVE_FRIEND_SUGGESTIONS,
            RestartPolicy.LIVE),
    STREAK_PROMPTS(StreakPrompts::isPatchIncluded, StreakPrompts::patchName, StreakPrompts::patchDescription,
            "ic_bell_slash_fill", PatchSettings.REMOVE_STREAK_PROMPTS, RestartPolicy.LIVE),
    PROMOTIONS(Promotions::isPatchIncluded, Promotions::patchName, Promotions::patchDescription, "ic_rating_star_fill",
            PatchSettings.REMOVE_PROMOTIONS, RestartPolicy.LIVE),
    FRIENDS_OF_FRIENDS_PROMPTS(FriendsOfFriendsPrompts::isPatchIncluded, FriendsOfFriendsPrompts::patchName,
            FriendsOfFriendsPrompts::patchDescription, "ic_person_2_badge_plus_fill",
            PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_PROMPTS, RestartPolicy.LIVE),
    LATE_LABEL(LateLabel::isPatchIncluded, LateLabel::patchName, LateLabel::patchDescription, "ic_tag_fill",
            PatchSettings.REMOVE_LATE_LABEL, RestartPolicy.LIVE),
    BEFAKE_HEADER(BeFakeHeader::isPatchIncluded, BeFakeHeader::patchName, BeFakeHeader::patchDescription, "ic_pencil",
            PatchSettings.CUSTOM_BEFAKE_HEADER, RestartPolicy.REQUIRED),
    FRIENDS_OF_FRIENDS_TAB(FriendsOfFriendsTab::isPatchIncluded, FriendsOfFriendsTab::patchName,
            FriendsOfFriendsTab::patchDescription, "ic_person_fill_and_arrow_left_and_arrow_right_outward",
            PatchSettings.REMOVE_FRIENDS_OF_FRIENDS_TAB, RestartPolicy.REQUIRED),
    VIEW_RECEIPTS(ViewReceipts::isPatchIncluded, ViewReceipts::patchName, ViewReceipts::patchDescription,
            "ic_eye_slash_fill", PatchSettings.DISABLE_VIEW_RECEIPTS, RestartPolicy.LIVE),
    TYPING_INDICATOR(TypingIndicator::isPatchIncluded, TypingIndicator::patchName, TypingIndicator::patchDescription,
            "ic_bubble_fill", PatchSettings.DISABLE_TYPING_INDICATOR, RestartPolicy.LIVE);

    final BooleanSetting setting;

    private final PatchInclusion inclusion;

    private final PatchText name;

    private final PatchText description;

    private final String iconName;

    private final RestartPolicy restartPolicy;

    BeRealSwitch(PatchInclusion inclusion, PatchText name, PatchText description, String iconName,
            BooleanSetting setting, RestartPolicy restartPolicy) {
        this.inclusion = inclusion;
        this.name = name;
        this.description = description;
        this.iconName = iconName;
        this.setting = setting;
        this.restartPolicy = restartPolicy;
    }

    @Override
    public boolean isApplied() {
        return this.inclusion.isIncluded();
    }

    @Override
    public String patchName() {
        return this.name.get();
    }

    @Override
    public String description(Context context) {
        return this.description.get();
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String key() {
        return this.setting.key;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return this.setting.get();
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        this.setting.save(enabled);
        return true;
    }

}
