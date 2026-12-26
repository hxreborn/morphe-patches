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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.theme.PatchesTheme;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;

@SuppressLint("SetTextI18n")
@SuppressWarnings("deprecation")
final class SplitTunnelingRuleEditor {

    static final String SETTINGS_ROW_TITLE = "Split tunneling rules";

    static final String SUMMARY_SEPARATOR = " \u00b7 ";

    private static final int TOUCH_TARGET_DP = 48;

    private static final int SECTION_SPACING_DP = 16;

    private static final int SCROLLBAR_GUTTER_DP = 12;

    private static final int SCROLL_FADE_DP = 24;

    private static final int BODY_TEXT_SP = 14;

    private static final int MAX_SUGGESTIONS = 24;

    private static final int MAX_NAMED_RULES = 2;

    private static List<SplitTunnelingApp> countedApps;

    private static List<Map.Entry<String, Integer>> countedWordCounts;

    private final Activity activity;

    private final Runnable onSettingChanged;

    private final Map<SplitTunnelingCategory, SplitTunnelingCategoryRow> categoryRows = new EnumMap<>(
            SplitTunnelingCategory.class);

    private final EditText keywordInput;

    private final LinearLayout keywordLoading;

    private boolean keywordsReady;

    private final FlowLayout tagContainer;

    private final FlowLayout suggestionContainer;

    private final Set<String> selectedTags = new LinkedHashSet<>(SplitTunnelingRuleSettings.keywords());

    private List<Map.Entry<String, Integer>> wordCounts = Collections.emptyList();

    private final TextView matchSummary;

    private final View viewAppsButton;

    private final int accentColor;

    private final int textWeakColor;

    private Dialog dialog;

    private List<SplitTunnelingApp> installedApps;

    private boolean installedAppsUnreadable;

    private List<SplitTunnelingApp> matchedApps = Collections.emptyList();

    private SplitTunnelingRuleEditor(Activity activity, Runnable onSettingChanged) {
        this.activity = activity;
        this.onSettingChanged = onSettingChanged;
        this.accentColor = AccentColor.getAccentColor(PatchesTheme.isDark(PatchesTheme.backgroundSecondary(activity)));
        this.textWeakColor = PatchesTheme.textWeak(activity);
        this.keywordInput = new EditText(activity);
        this.keywordLoading = new LinearLayout(activity);
        this.tagContainer = new FlowLayout(activity);
        this.suggestionContainer = new FlowLayout(activity);
        this.matchSummary = bodyText("", this.textWeakColor);
        this.viewAppsButton = PatchesDialog.configureActionButton(activity,
                PatchesDialog.createTextView(activity, "View apps", BODY_TEXT_SP, this.accentColor),
                this::showMatchedApps);
    }

    static String summary() {
        final List<String> names = new ArrayList<>();
        for (SplitTunnelingCategory category : SplitTunnelingRuleSettings.categories()) {
            names.add(category.label);
        }
        names.addAll(SplitTunnelingRuleSettings.keywords());
        if (names.isEmpty()) {
            return "Off";
        }

        final String rules = (names.size() <= MAX_NAMED_RULES) ? TextUtils.join(", ", names) : names.size() + " rules";
        final int count = SplitTunnelingRuleSettings.matchCount();
        if (count == SplitTunnelingRuleSettings.UNKNOWN_MATCH_COUNT) {
            return rules;
        }
        return rules + SUMMARY_SEPARATOR + appCount(count);
    }

    static void show(Activity activity, Runnable onSettingChanged) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        new SplitTunnelingRuleEditor(activity, onSettingChanged).show();
    }

    private void show() {
        this.dialog = PatchesDialog.createDialog(this.activity, buildSurface());
        final Window window = this.dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            keepAboveKeyboard(window);
        }
        refreshPreview();
        this.dialog.show();
        readInstalledApps();
    }

    private static void keepAboveKeyboard(Window window) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            final WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.setFitInsetsTypes(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
            window.setAttributes(attributes);
            window.getDecorView().setOnApplyWindowInsetsListener((view, insets) -> {
                view.requestLayout();
                return view.onApplyWindowInsets(insets);
            });
        }
    }

    private void scrollToKeywordInput(ScrollView scroll) {
        if (this.keywordInput.hasFocus()) {
            final Rect bounds = new Rect(0, 0, this.keywordInput.getWidth(), this.keywordInput.getHeight());
            scroll.offsetDescendantRectToMyCoords(this.keywordInput, bounds);
            scroll.scrollTo(0, bounds.top);
        }
    }

    private LinearLayout buildSurface() {
        final LinearLayout surface = PatchesDialog.createContentLayout(this.activity);
        surface.addView(PatchesDialog.createTitle(this.activity, SETTINGS_ROW_TITLE));
        surface.setClipToPadding(false);
        final LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scrollParams.rightMargin = -dp(SCROLLBAR_GUTTER_DP);
        surface.addView(categoryScroll(), scrollParams);
        surface.addView(previewRow(), matchWidth());
        surface.addView(actionRow(), matchWidth());
        return surface;
    }

    private ScrollView categoryScroll() {
        final LinearLayout content = new LinearLayout(this.activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setFocusableInTouchMode(true);
        content.requestFocus();
        content.addView(bodyText("Apps that match follow the mode set in Split tunneling, next to the apps you pick. "
                + "Reconnect to apply a change", this.textWeakColor), matchWidth());

        final Set<SplitTunnelingCategory> savedCategories = SplitTunnelingRuleSettings.categories();
        for (SplitTunnelingCategory category : sortedCategories()) {
            final SplitTunnelingCategoryRow row = new SplitTunnelingCategoryRow(this.activity, category,
                    savedCategories.contains(category), this.accentColor, this::refreshPreview);
            this.categoryRows.put(category, row);
            content.addView(row, matchWidth());
        }
        content.addView(this.tagContainer, matchWidth());
        refreshTags();
        content.addView(keywordSection(), matchWidth());
        content.addView(this.suggestionContainer, matchWidth());

        final ScrollView scroll = new ScrollView(this.activity);
        scroll.setPadding(0, 0, dp(SCROLLBAR_GUTTER_DP), 0);
        scroll.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(dp(SCROLL_FADE_DP));
        scroll.addView(content);
        scroll.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom - top != oldBottom - oldTop) {
                scroll.post(() -> scrollToKeywordInput(scroll));
            }
        });
        return scroll;
    }

    private static List<SplitTunnelingCategory> sortedCategories() {
        final List<SplitTunnelingCategory> categories = new ArrayList<>();
        for (SplitTunnelingCategory category : SplitTunnelingCategory.values()) {
            if (category != SplitTunnelingCategory.UNCATEGORIZED) {
                categories.add(category);
            }
        }
        Collections.sort(categories, (left, right) -> String.CASE_INSENSITIVE_ORDER.compare(left.label, right.label));
        categories.add(SplitTunnelingCategory.UNCATEGORIZED);
        return categories;
    }

    private LinearLayout keywordSection() {
        final LinearLayout section = new LinearLayout(this.activity);
        section.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout.LayoutParams labelParams = matchWidth();
        labelParams.topMargin = dp(SECTION_SPACING_DP);
        section.addView(bodyText("Custom category", this.textWeakColor), labelParams);
        section.addView(
                bodyText("Tap a word to preview its apps. Tap + to add it, x to remove it.", this.textWeakColor),
                matchWidth());

        this.keywordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        this.keywordInput.setSingleLine(true);
        this.keywordInput.setHint("Search words, for example bank or mitek");
        this.keywordInput.setContentDescription("Search custom category words");
        this.keywordInput.setMinimumHeight(dp(TOUCH_TARGET_DP));
        this.keywordInput.setTextColor(PatchesTheme.textNorm(this.activity));
        this.keywordInput.setHintTextColor(this.textWeakColor);
        PatchesTheme.tintTextInput(this.keywordInput, this.accentColor);
        this.keywordInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                refreshSuggestions();
            }

        });
        this.keywordLoading.setOrientation(LinearLayout.HORIZONTAL);
        this.keywordLoading.setGravity(Gravity.CENTER_VERTICAL);
        this.keywordLoading.addView(new ProgressBar(this.activity), wrapContent());
        this.keywordLoading.addView(bodyText("Loading words\u2026", this.textWeakColor), wrapContent());
        section.addView(this.keywordLoading, matchWidth());
        this.keywordInput.setEnabled(false);
        section.addView(this.keywordInput, matchWidth());
        return section;
    }

    private void refreshTags() {
        this.tagContainer.removeAllViews();
        for (String tag : this.selectedTags) {
            this.tagContainer.addView(tagChip(tag, null, true));
        }
    }

    private void refreshSuggestions() {
        this.suggestionContainer.removeAllViews();
        final String query = this.keywordInput.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return;
        }
        int shown = 0;
        if (!this.selectedTags.contains(query)) {
            this.suggestionContainer.addView(tagChip(query, matchCount(query), false));
            shown++;
        }
        for (Map.Entry<String, Integer> entry : this.wordCounts) {
            final String word = entry.getKey();
            if (word.equals(query) || this.selectedTags.contains(word) || !word.contains(query)) {
                continue;
            }
            this.suggestionContainer.addView(tagChip(word, matchCount(word), false));
            shown++;
            if (shown >= MAX_SUGGESTIONS) {
                break;
            }
        }
    }

    private LinearLayout tagChip(String word, Integer count, boolean selected) {
        final LinearLayout chip = new LinearLayout(this.activity);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumHeight(dp(TOUCH_TARGET_DP));
        chip.setPaddingRelative(dp(12), 0, dp(4), 0);
        final GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(TOUCH_TARGET_DP / 2));
        background.setColor(PatchesTheme.backgroundSecondary(this.activity));
        background.setStroke(dp(1), selected ? this.accentColor : this.textWeakColor);
        chip.setBackground(background);
        final String label = (count != null) ? word + SUMMARY_SEPARATOR + count : word;
        final TextView labelView = bodyText(label, PatchesTheme.textNorm(this.activity));
        labelView.setSingleLine(true);
        labelView.setEllipsize(TextUtils.TruncateAt.END);
        chip.addView(labelView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView action = bodyText(selected ? "\u00d7" : "+", this.accentColor);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        action.setGravity(Gravity.CENTER);
        action.setMinimumWidth(dp(TOUCH_TARGET_DP));
        action.setMinimumHeight(dp(TOUCH_TARGET_DP));
        action.setContentDescription((selected ? "Remove " : "Add ") + word);
        chip.addView(action, wrapContent());
        chip.setOnClickListener((ignored) -> showWordApps(word));
        action.setOnClickListener((ignored) -> {
            if (selected) {
                this.selectedTags.remove(word);
            } else {
                this.selectedTags.addAll(SplitTunnelingRuleSettings.split(word));
                this.keywordInput.setText("");
            }
            refreshTags();
            refreshSuggestions();
            refreshPreview();
        });
        final LinearLayout.LayoutParams params = wrapContent();
        params.setMargins(0, dp(4), dp(8), dp(4));
        chip.setLayoutParams(params);
        return chip;
    }

    private void showWordApps(String word) {
        if (this.installedApps == null) {
            return;
        }
        SplitTunnelingAppList.show(this.activity, word, appsMatching(word));
    }

    private List<SplitTunnelingApp> appsMatching(String word) {
        return new SplitTunnelingRuleMatcher(EnumSet.noneOf(SplitTunnelingCategory.class),
                SplitTunnelingRuleSettings.split(word))
            .select(this.installedApps);
    }

    private Integer matchCount(String word) {
        return (this.installedApps != null) ? appsMatching(word).size() : null;
    }

    private static synchronized List<Map.Entry<String, Integer>> computeWordCounts(List<SplitTunnelingApp> apps) {
        if (apps == null) {
            return Collections.emptyList();
        }
        if (apps == countedApps && countedWordCounts != null) {
            return countedWordCounts;
        }
        final Map<String, Integer> counts = new HashMap<>();
        for (SplitTunnelingApp app : apps) {
            for (String word : app.words) {
                final Integer count = counts.get(word);
                counts.put(word, (count != null) ? count + 1 : 1);
            }
        }
        final List<Map.Entry<String, Integer>> sorted = new ArrayList<>(counts.entrySet());
        Collections.sort(sorted, (left, right) -> {
            final int byCount = Integer.compare(right.getValue(), left.getValue());
            return (byCount != 0) ? byCount : left.getKey().compareTo(right.getKey());
        });
        countedApps = apps;
        countedWordCounts = sorted;
        return sorted;
    }

    private LinearLayout previewRow() {
        final LinearLayout row = new LinearLayout(this.activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(TOUCH_TARGET_DP));
        row.addView(this.matchSummary, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(this.viewAppsButton, wrapContent());
        return row;
    }

    private LinearLayout actionRow() {
        final LinearLayout actions = PatchesDialog.createButtonRow(this.activity);
        actions.addView(PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, "Cancel", BODY_TEXT_SP, this.accentColor),
                this::dismissDialog));
        actions.addView(PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, "Save", BODY_TEXT_SP, this.accentColor), this::save));
        return actions;
    }

    private void readInstalledApps() {
        final Context context = this.activity.getApplicationContext();
        new Thread(() -> {
            List<SplitTunnelingApp> apps = null;
            try {
                apps = SplitTunnelingRules.installedApps(context);
            } catch (RuntimeException ex) {
                Log.w(VpnSettings.LOG_TAG, "Installed app lookup failed, the preview has no result", ex);
            }
            final List<SplitTunnelingApp> readApps = apps;
            Map<SplitTunnelingCategory, List<SplitTunnelingApp>> grouped = Collections.emptyMap();
            Map<SplitTunnelingCategory, List<Drawable>> icons = Collections.emptyMap();
            List<Map.Entry<String, Integer>> wordCounts = Collections.emptyList();
            try {
                grouped = (readApps != null) ? groupByCategory(readApps) : Collections.emptyMap();
                icons = previewIcons(context, grouped);
                wordCounts = computeWordCounts(readApps);
            } catch (RuntimeException ex) {
                Log.w(VpnSettings.LOG_TAG, "Installed app preview failed, the preview has no result", ex);
            }
            final Map<SplitTunnelingCategory, List<SplitTunnelingApp>> groups = grouped;
            final Map<SplitTunnelingCategory, List<Drawable>> previewIcons = icons;
            final List<Map.Entry<String, Integer>> counts = wordCounts;
            this.activity.runOnUiThread(() -> {
                if (this.dialog.isShowing()) {
                    this.installedApps = readApps;
                    this.installedAppsUnreadable = readApps == null;
                    this.wordCounts = counts;
                    this.keywordsReady = readApps != null;
                    this.keywordLoading.setVisibility(View.GONE);
                    this.keywordInput.setEnabled(this.keywordsReady);
                    refreshSuggestions();
                    for (Map.Entry<SplitTunnelingCategory, List<SplitTunnelingApp>> group : groups.entrySet()) {
                        this.categoryRows.get(group.getKey()).showApps(group.getValue());
                    }
                    for (Map.Entry<SplitTunnelingCategory, List<Drawable>> entry : previewIcons.entrySet()) {
                        this.categoryRows.get(entry.getKey()).showIcons(entry.getValue());
                    }
                    refreshPreview();
                }
            });
        }).start();
    }

    private static Map<SplitTunnelingCategory, List<SplitTunnelingApp>> groupByCategory(List<SplitTunnelingApp> apps) {
        final Map<SplitTunnelingCategory, List<SplitTunnelingApp>> groups = new EnumMap<>(SplitTunnelingCategory.class);
        for (SplitTunnelingCategory category : SplitTunnelingCategory.values()) {
            groups.put(category, new ArrayList<>());
        }
        for (SplitTunnelingApp app : apps) {
            for (SplitTunnelingCategory category : SplitTunnelingCategory.values()) {
                if (category.contains(app)) {
                    groups.get(category).add(app);
                }
            }
        }
        return groups;
    }

    private static Map<SplitTunnelingCategory, List<Drawable>> previewIcons(Context context,
            Map<SplitTunnelingCategory, List<SplitTunnelingApp>> groups) {
        if (groups.isEmpty()) {
            return Collections.emptyMap();
        }
        final Map<SplitTunnelingCategory, List<Drawable>> icons = new EnumMap<>(SplitTunnelingCategory.class);
        for (Map.Entry<SplitTunnelingCategory, List<SplitTunnelingApp>> group : groups.entrySet()) {
            final List<SplitTunnelingApp> apps = group.getValue();
            final List<Drawable> categoryIcons = new ArrayList<>();
            for (int index = 0; index < Math.min(apps.size(), SplitTunnelingCategoryRow.PREVIEW_ICON_COUNT); index++) {
                categoryIcons.add(SplitTunnelingIconCache.icon(context, apps.get(index).packageName));
            }
            icons.put(group.getKey(), categoryIcons);
        }
        return icons;
    }

    private void refreshPreview() {
        final Set<SplitTunnelingCategory> selectedCategories = selectedCategories();
        final List<String> keywords = new ArrayList<>(this.selectedTags);
        this.matchedApps = Collections.emptyList();
        if (selectedCategories.isEmpty() && keywords.isEmpty()) {
            showPreview("No rule set");
            return;
        }
        if (this.installedApps == null) {
            showPreview(this.installedAppsUnreadable ? "Could not read installed apps" : "");
            return;
        }

        this.matchedApps = new SplitTunnelingRuleMatcher(selectedCategories, keywords).select(this.installedApps);
        if (this.matchedApps.isEmpty()) {
            showPreview("No installed app matches");
        } else {
            showPreview(appCount(this.matchedApps.size()) + ((this.matchedApps.size() == 1) ? " matches" : " match"));
        }
    }

    private void showPreview(String text) {
        this.matchSummary.setText(text);
        this.viewAppsButton.setVisibility(this.matchedApps.isEmpty() ? View.INVISIBLE : View.VISIBLE);
    }

    private void showMatchedApps() {
        SplitTunnelingAppList.show(this.activity, "Matching apps", this.matchedApps);
    }

    private void save() {
        final Set<SplitTunnelingCategory> categories = selectedCategories();
        final String keywordText = TextUtils.join(", ", this.selectedTags);
        final boolean previousMatchesKnown = SplitTunnelingRuleSettings.matchesKnown();
        final List<String> previousMatches = SplitTunnelingRuleSettings.matchedApps();
        SplitTunnelingRuleSettings.saveCategories(categories);
        SplitTunnelingRuleSettings.saveKeywordText(keywordText);
        if (this.installedApps == null) {
            SplitTunnelingRuleSettings.saveMatchCount(SplitTunnelingRuleSettings.UNKNOWN_MATCH_COUNT);
        } else {
            SplitTunnelingRuleSettings.saveMatchesIfCurrent(categories, SplitTunnelingRuleSettings.split(keywordText),
                    this.installedApps);
        }
        final boolean matchesKnown = SplitTunnelingRuleSettings.matchesKnown();
        final boolean matchesChanged = matchesKnown
                && (!previousMatchesKnown || !previousMatches.equals(SplitTunnelingRuleSettings.matchedApps()));
        final boolean reconnectRequested = matchesChanged && SplitTunnelingReconnect.requestReconnect();
        final boolean reconnectNeeded = !matchesKnown || (matchesChanged && !reconnectRequested);
        Toast.makeText(this.activity, reconnectNeeded ? "Saved. Reconnect to apply" : "Saved", Toast.LENGTH_SHORT)
            .show();
        dismissDialog();
        this.onSettingChanged.run();
    }

    private void dismissDialog() {
        this.dialog.dismiss();
    }

    private Set<SplitTunnelingCategory> selectedCategories() {
        final Set<SplitTunnelingCategory> selected = EnumSet.noneOf(SplitTunnelingCategory.class);
        for (Map.Entry<SplitTunnelingCategory, SplitTunnelingCategoryRow> entry : this.categoryRows.entrySet()) {
            if (entry.getValue().isChecked()) {
                selected.add(entry.getKey());
            }
        }
        return selected;
    }

    private TextView bodyText(String text, int color) {
        final TextView view = new TextView(this.activity);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, BODY_TEXT_SP);
        view.setTextColor(color);
        return view;
    }

    private int dp(int value) {
        return PatchesTheme.dpToPx(this.activity, value);
    }

    static String appCount(int count) {
        return count + ((count == 1) ? " app" : " apps");
    }

    private static LinearLayout.LayoutParams wrapContent() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static final class FlowLayout extends ViewGroup {

        FlowLayout(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            final int width = MeasureSpec.getSize(widthMeasureSpec);
            int x = 0;
            int y = 0;
            int rowHeight = 0;
            for (int index = 0; index < getChildCount(); index++) {
                final View child = getChildAt(index);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                measureChildWithMargins(child, widthMeasureSpec, 0, heightMeasureSpec, 0);
                final MarginLayoutParams params = (MarginLayoutParams) child.getLayoutParams();
                final int childWidth = child.getMeasuredWidth() + params.leftMargin + params.rightMargin;
                final int childHeight = child.getMeasuredHeight() + params.topMargin + params.bottomMargin;
                if (x > 0 && x + childWidth > width) {
                    x = 0;
                    y += rowHeight;
                    rowHeight = 0;
                }
                x += childWidth;
                rowHeight = Math.max(rowHeight, childHeight);
            }
            setMeasuredDimension(width, resolveSize(y + rowHeight, heightMeasureSpec));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            final int width = right - left;
            int x = 0;
            int y = 0;
            int rowHeight = 0;
            for (int index = 0; index < getChildCount(); index++) {
                final View child = getChildAt(index);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                final MarginLayoutParams params = (MarginLayoutParams) child.getLayoutParams();
                final int childWidth = child.getMeasuredWidth() + params.leftMargin + params.rightMargin;
                final int childHeight = child.getMeasuredHeight() + params.topMargin + params.bottomMargin;
                if (x > 0 && x + childWidth > width) {
                    x = 0;
                    y += rowHeight;
                    rowHeight = 0;
                }
                final int childLeft = x + params.leftMargin;
                final int childTop = y + params.topMargin;
                final int placedLeft = (getLayoutDirection() == LAYOUT_DIRECTION_RTL)
                        ? width - childLeft - child.getMeasuredWidth() : childLeft;
                child.layout(placedLeft, childTop, placedLeft + child.getMeasuredWidth(),
                        childTop + child.getMeasuredHeight());
                x += childWidth;
                rowHeight = Math.max(rowHeight, childHeight);
            }
        }

        @Override
        protected LayoutParams generateDefaultLayoutParams() {
            return new MarginLayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        }

        @Override
        public LayoutParams generateLayoutParams(AttributeSet attrs) {
            return new MarginLayoutParams(getContext(), attrs);
        }

        @Override
        protected LayoutParams generateLayoutParams(LayoutParams params) {
            return new MarginLayoutParams(params);
        }

    }

}
