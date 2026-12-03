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
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class CardDensityPreview {

    private static final int PADDING_DP = 8;

    private final Activity activity;

    private final Context feed;

    private final LayoutInflater inflater;

    private final LinearLayout cards;

    CardDensityPreview(Activity activity, SettingsStyle style) {
        this.activity = activity;
        this.feed = new ContextThemeWrapper(activity, feedThemeId());
        this.inflater = LayoutInflater.from(this.feed);
        this.cards = new LinearLayout(activity);
        this.cards.setOrientation(LinearLayout.VERTICAL);
        this.cards.setBackground(style.rounded(this.feed.getColor(feedBackgroundId()), SettingsStyle.CARD_RADIUS_DP));
        int padding = style.dp(PADDING_DP);
        this.cards.setPadding(padding, padding, padding, padding);
        this.cards.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    View view() {
        return this.cards;
    }

    void show(CardDensity density) {
        this.cards.removeAllViews();
        int layout = CompactDealCards.resource(density, cardLayoutId());
        for (SampleDeal deal : SampleDeal.ALL) {
            View card = this.inflater.inflate(layout, this.cards, false);
            fill(card, deal);
            colorLikeFeed(card, this.feed);
            this.cards.addView(card);
        }
    }

    private void fill(View card, SampleDeal deal) {
        setText(card, titleId(), deal.title);
        setText(card, priceId(), deal.price);
        setText(card, merchantId(), deal.merchant);
        setText(card, posterId(), deal.poster);
        setText(card, temperatureId(), deal.temperature);
        setText(card, commentCountId(), deal.commentCount);
        setText(card, getDealButtonId(), this.activity.getString(getDealTextId()));
        setImage(card, imageId(), imagePlaceholderId());
        setImage(card, avatarId(), avatarPlaceholderId());
        setImage(card, voteDownId(), voteDownIconId());
        setImage(card, voteUpId(), voteUpIconId());
        setImage(card, commentButtonId(), commentIconId());
        hide(card, outlinedGetDealButtonId());
        hide(card, smallGetDealButtonId());
        hide(card, smallGetDealBorderId());
        hide(card, voucherCodeId());
        hide(card, unreadId());
    }

    private static void colorLikeFeed(View card, Context feed) {
        TextView temperature = card.findViewById(temperatureId());
        temperature.setTextColor(feed.getColor(hotColorId()));
        tintVoteButton(card.findViewById(voteDownId()), feed.getColor(coldColorId()));
        tintVoteButton(card.findViewById(voteUpId()), feed.getColor(hotColorId()));
        View getDeal = card.findViewById(getDealButtonId());
        getDeal.setBackgroundTintList(ColorStateList.valueOf(feed.getColor(getDealColorId())));
    }

    private static void tintVoteButton(ImageView button, int color) {
        button.setBackgroundResource(voteBackgroundId());
        button.setImageTintList(ColorStateList.valueOf(color));
    }

    private static void setText(View card, int id, CharSequence text) {
        TextView view = card.findViewById(id);
        view.setText(text);
        view.setVisibility(View.VISIBLE);
    }

    private static void setImage(View card, int id, int drawableId) {
        ImageView view = card.findViewById(id);
        view.setImageResource(drawableId);
    }

    private static void hide(View card, int id) {
        card.findViewById(id).setVisibility(View.GONE);
    }

    private static int feedThemeId() {
        return 0;
    }

    private static int voteBackgroundId() {
        return 0;
    }

    private static int coldColorId() {
        return 0;
    }

    private static int hotColorId() {
        return 0;
    }

    private static int getDealColorId() {
        return 0;
    }

    private static int feedBackgroundId() {
        return 0;
    }

    private static int cardLayoutId() {
        return 0;
    }

    private static int titleId() {
        return 0;
    }

    private static int priceId() {
        return 0;
    }

    private static int merchantId() {
        return 0;
    }

    private static int posterId() {
        return 0;
    }

    private static int avatarId() {
        return 0;
    }

    private static int temperatureId() {
        return 0;
    }

    private static int voteDownId() {
        return 0;
    }

    private static int voteUpId() {
        return 0;
    }

    private static int imageId() {
        return 0;
    }

    private static int commentButtonId() {
        return 0;
    }

    private static int commentCountId() {
        return 0;
    }

    private static int getDealButtonId() {
        return 0;
    }

    private static int outlinedGetDealButtonId() {
        return 0;
    }

    private static int smallGetDealButtonId() {
        return 0;
    }

    private static int smallGetDealBorderId() {
        return 0;
    }

    private static int voucherCodeId() {
        return 0;
    }

    private static int unreadId() {
        return 0;
    }

    private static int getDealTextId() {
        return 0;
    }

    private static int imagePlaceholderId() {
        return 0;
    }

    private static int avatarPlaceholderId() {
        return 0;
    }

    private static int voteDownIconId() {
        return 0;
    }

    private static int voteUpIconId() {
        return 0;
    }

    private static int commentIconId() {
        return 0;
    }

}
