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
package app.hxreborn.extension.blockit.suitcases;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.app.Activity;
import android.content.SharedPreferences;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class AllSuitcasesCard implements View.OnClickListener {

    private final Activity activity;

    private final SharedPreferences preferences;

    private final View toggle;

    private AllSuitcasesCard(Activity activity, SharedPreferences preferences, View toggle) {
        this.activity = activity;
        this.preferences = preferences;
        this.toggle = toggle;
    }

    public static void add(Activity activity, SharedPreferences preferences) {
        View routineCard = activity.findViewById(routineCardId());
        if (routineCard == null || activity.findViewById(cardId()) != null) {
            return;
        }
        ViewGroup cards = (ViewGroup) routineCard.getParent();
        View card = activity.getLayoutInflater().inflate(cardLayoutId(), cards, false);
        LinearLayout.LayoutParams routineParams = (LinearLayout.LayoutParams) routineCard.getLayoutParams();
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) card.getLayoutParams();
        params.height = routineParams.height;
        params.weight = routineParams.weight;
        cards.addView(card, cards.indexOfChild(routineCard) + 1);

        View toggle = card.findViewById(toggleId());
        AllSuitcasesCard listener = new AllSuitcasesCard(activity, preferences, toggle);
        bindToggle(toggle, SuitcaseApps.areAllUsable(preferences), listener);
        addPressEffect(card);
        card.setOnClickListener(listener);
    }

    public static View[] addToGroup(View[] cards) {
        View settings = cards[0].getRootView();
        View card = settings.findViewById(cardId());
        if (card == null) {
            return cards;
        }
        List<View> group = new ArrayList<>(Arrays.asList(cards));
        group.add(group.indexOf(settings.findViewById(routineCardId())) + 1, card);
        return group.toArray(new View[0]);
    }

    public static int addCardHeight(View settings, int height) {
        View card = settings.findViewById(cardId());
        if (card == null) {
            return height;
        }
        matchTextColumn(textColumn(settings.findViewById(routineCardId())), textColumn(card));
        int width = settings.getWidth() - settings.getPaddingLeft() - settings.getPaddingRight();
        card.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        return height + card.getMeasuredHeight();
    }

    @Override
    public void onClick(View card) {
        this.toggle.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null);
    }

    public boolean onToggled(boolean on) {
        if (!SuitcaseApps.saveAllUsable(this.preferences, on)) {
            return !on;
        }
        playToggleSound(this.activity, on);
        return on;
    }

    private static ViewGroup textColumn(View card) {
        ViewGroup row = (ViewGroup) ((ViewGroup) card).getChildAt(0);
        return (ViewGroup) row.getChildAt(0);
    }

    private static void matchTextColumn(ViewGroup source, ViewGroup target) {
        ViewGroup.MarginLayoutParams sourceParams = (ViewGroup.MarginLayoutParams) source.getLayoutParams();
        ViewGroup.MarginLayoutParams targetParams = (ViewGroup.MarginLayoutParams) target.getLayoutParams();
        targetParams.topMargin = sourceParams.topMargin;
        targetParams.bottomMargin = sourceParams.bottomMargin;
        target.setLayoutParams(targetParams);
        for (int line = 0; line < target.getChildCount(); line++) {
            float textSize = ((TextView) source.getChildAt(line)).getTextSize();
            ((TextView) target.getChildAt(line)).setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
        }
    }

    private static int routineCardId() {
        return 0;
    }

    private static int cardLayoutId() {
        return 0;
    }

    private static int cardId() {
        return 0;
    }

    private static int toggleId() {
        return 0;
    }

    private static void bindToggle(View toggle, boolean on, AllSuitcasesCard listener) {

    }

    private static void addPressEffect(View card) {

    }

    private static void playToggleSound(Activity activity, boolean on) {

    }

}
