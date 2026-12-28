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
package app.hxreborn.extension.hinducalendar.widget;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.TypefaceSpan;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.widget.RemoteViews;

@SuppressWarnings("unused")
public final class TithiNames {

    private static final String FONT_FAMILY = "sans-serif-condensed";

    private static final int COLUMNS = 7;

    private static final float WIDGET_PADDING_DP = 4;

    private static final float CELL_MARGIN_SP = 2;

    private static final float NAME_START_DP = 1;

    private static final float NAME_END_DP = 1;

    private static final float NUMBER_START_SP = 8;

    private static final int MOON_ALPHA_BEHIND_NAMES = 110;

    private static final float MIN_TEXT_DP = 8;

    private static final float MAX_TEXT_SP = 10;

    private final Context context;

    private final int widgetId;

    private final DisplayMetrics metrics;

    private final List<TithiText> days = new ArrayList<>();

    public TithiNames(Context context, Intent intent) {
        this.context = context.getApplicationContext();
        this.widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        this.metrics = context.getResources().getDisplayMetrics();
    }

    public void clear() {
        this.days.clear();
    }

    public void add(String first, String second, String month) {
        this.days.add(new TithiText(first, second, month));
    }

    public void show(RemoteViews cell, int day, int textId, int moonId) {
        CharSequence text = (day < this.days.size()) ? text(this.days.get(day)) : null;
        if (text == null) {
            cell.setViewPadding(textId, pixels(TypedValue.COMPLEX_UNIT_SP, NUMBER_START_SP), 0, 0, 0);
        } else {
            cell.setViewPadding(textId, pixels(TypedValue.COMPLEX_UNIT_DIP, NAME_START_DP), 0, 0, 0);
            cell.setTextViewText(textId, text);
            cell.setInt(moonId, "setImageAlpha", MOON_ALPHA_BEHIND_NAMES);
        }
    }

    private CharSequence text(TithiText day) {
        Set<String> names = new LinkedHashSet<>();
        Set<String> months = new LinkedHashSet<>();
        for (TithiText each : this.days) {
            names.addAll(each.names());
            months.addAll(each.month());
        }
        FittedWords fittedNames = fit(names);
        FittedWords fittedMonths = fit(months);
        if (fittedNames == null || fittedMonths == null) {
            return null;
        }
        SpannableStringBuilder text = new SpannableStringBuilder();
        append(text, day.names(), fittedNames);
        append(text, day.month(), fittedMonths);
        text.setSpan(new TypefaceSpan(FONT_FAMILY), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    private FittedWords fit(Set<String> words) {
        TextPaint paint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG);
        paint.setTypeface(Typeface.create(FONT_FAMILY, Typeface.BOLD));
        return FittedWords.fit(words, textWidth(), pixels(TypedValue.COMPLEX_UNIT_DIP, MIN_TEXT_DP),
                pixels(TypedValue.COMPLEX_UNIT_SP, MAX_TEXT_SP), paint);
    }

    private float textWidth() {
        AppWidgetManager manager = AppWidgetManager.getInstance(this.context);
        int widgetWidth = manager.getAppWidgetOptions(this.widgetId)
            .getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        float grid = widgetWidth - 2 * WIDGET_PADDING_DP;
        return pixels(TypedValue.COMPLEX_UNIT_DIP, grid / COLUMNS - NAME_START_DP - NAME_END_DP)
                - pixels(TypedValue.COMPLEX_UNIT_SP, CELL_MARGIN_SP);
    }

    private int pixels(int unit, float value) {
        return (int) TypedValue.applyDimension(unit, value, this.metrics);
    }

    private static void append(SpannableStringBuilder text, List<String> words, FittedWords fitted) {
        for (String word : words) {
            if (text.length() > 0) {
                text.append('\n');
            }
            int start = text.length();
            text.append(fitted.lines(word));
            text.setSpan(new AbsoluteSizeSpan((int) fitted.textSize()), start, text.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

}
