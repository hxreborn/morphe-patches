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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.Collections;

import android.graphics.drawable.Drawable;
import android.transition.ChangeBounds;
import android.transition.Fade;
import android.transition.TransitionManager;
import android.transition.TransitionSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.loading.LoadingIndicatorView;
import app.hxreborn.extension.shared.patchesmenu.MenuMotion;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogTranslation;
import app.hxreborn.extension.shared.patchesmenu.update.CheckListener;
import app.hxreborn.extension.shared.patchesmenu.update.CheckResult;
import app.hxreborn.extension.shared.patchesmenu.update.CheckTrigger;
import app.hxreborn.extension.shared.patchesmenu.update.UpdateStatus;

final class SummaryCard extends LinearLayout implements CheckListener<CheckResult> {

    static final String NAME = PatchesMenuText.MENU_TITLE;

    static final String PRE_RELEASE = "Pre-release";

    static final String SUPPORTED = "Supported";

    static final String EXPERIMENTAL = "Experimental";

    static final String PATCHES_TARGET = "Patches target %1$s";

    static final String CHECKING = "Checking for updates";

    static final String UP_TO_DATE = "Up to date";

    static final String CHECKED_NOW = "Checked just now. Tap to check again";

    static final String TAP_TO_CHECK = "Tap to check again";

    static final String FAILED = "Couldn't check. Tap to try again";

    static final String UPDATES_OTHER_APPS = "%1$s updates other apps";

    static final String MATCHES_YOUR_BUILD = "%1$s matches your build";

    static final String MANAGER_BUTTON = "Open Morphe Manager";

    private static final float NAME_SP = 16f;

    private static final float VERSION_SP = 30f;

    private static final float DETAIL_SP = SettingsStyle.BODY_SP;

    private static final float NOTE_SP = 13f;

    private static final float TITLE_SP = 16f;

    private static final int RADIUS_DP = 28;

    private static final int PADDING_DP = 20;

    private static final int GAP_DP = 6;

    private static final int APP_ICON_DP = 20;

    private static final int ICON_DP = SettingsStyle.ICON_DP;

    private static final int ICON_GAP_DP = 12;

    private static final int DEVICE_GAP_DP = 8;

    private static final int NOTE_TOP_MARGIN_DP = 4;

    private static final int DIVIDER_HEIGHT_DP = 1;

    private static final int DIVIDER_MARGIN_DP = 10;

    private static final int ROW_MIN_HEIGHT_DP = 48;

    private static final int ROW_RADIUS_DP = 16;

    private static final int BUTTON_TOP_MARGIN_DP = 12;

    private static final int DIVIDER_ALPHA = 0x59;

    private static final float UNFOLDED_ROTATION = 180f;

    private final AboutContent content;

    private final SettingsStyle style;

    private final ChangelogTranslation translation;

    private final View divider;

    private final LinearLayout updateSection;

    private final ManualResultDelay<CheckResult> manualCheck = new ManualResultDelay<>(this, this::show);

    private boolean unfolded;

    private CheckResult shownResult;

    private NewChangeList newChanges;

    private Runnable textsShown = () -> {
    };

    SummaryCard(AboutContent content, ChangelogTranslation translation) {
        super(content.host.activity());
        this.content = content;
        this.style = content.host.style();
        this.translation = translation;
        setOrientation(VERTICAL);
        setBackground(this.style.rounded(this.style.tonalContainer, RADIUS_DP));
        setClipToOutline(true);
        int padding = this.style.dp(PADDING_DP);
        setPadding(padding, padding, padding, padding);
        addIdentity();
        addSupport();
        this.divider = new View(getContext());
        this.divider.setBackgroundColor(SettingsStyle.colorWithAlpha(this.style.secondaryOnTonal, DIVIDER_ALPHA));
        LayoutParams dividerParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                this.style.dp(DIVIDER_HEIGHT_DP));
        dividerParams.topMargin = this.style.dp(DIVIDER_MARGIN_DP);
        dividerParams.bottomMargin = this.style.dp(DIVIDER_MARGIN_DP);
        addView(this.divider, dividerParams);
        this.updateSection = new LinearLayout(getContext());
        this.updateSection.setOrientation(VERTICAL);
        addView(this.updateSection);
        this.divider.setVisibility(View.GONE);
        this.updateSection.setVisibility(View.GONE);
        this.updateSection.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    }

    void show(CheckResult result) {
        if (result.equals(this.shownResult)) {
            return;
        }
        this.shownResult = result;
        this.updateSection.removeAllViews();
        UpdateStatus status = result.status;
        boolean visible = status != UpdateStatus.NONE && status != UpdateStatus.DISABLED;
        int visibility = visible ? View.VISIBLE : View.GONE;
        this.divider.setVisibility(visibility);
        this.updateSection.setVisibility(visibility);
        if (!visible) {
            return;
        }
        switch (status) {
            case CHECKING:
                addStatusRow(loadingIndicator(), this.content.text("hx_menu_checking", CHECKING), null, null);
                break;
            case UP_TO_DATE:
                addStatusRow(icon(AboutIcons.checkCircle(this.style.primaryText)),
                        this.content.text("hx_menu_up_to_date", UP_TO_DATE),
                        (result.checkedNow ? this.content.text("hx_menu_checked_now", CHECKED_NOW)
                                : this.content.text("hx_menu_tap_to_check", TAP_TO_CHECK)),
                        this::checkAgain);
                break;
            case NOTHING_NEW:
                addStatusRow(icon(AboutIcons.checkCircle(this.style.primaryText)), upToDateTitle(),
                        this.content.text("hx_menu_updates_other_apps", UPDATES_OTHER_APPS, result.liveVersion),
                        this::checkAgain);
                break;
            case NO_NEW_CHANGES:
                addStatusRow(icon(AboutIcons.checkCircle(this.style.primaryText)), upToDateTitle(),
                        this.content.text("hx_menu_matches_your_build", MATCHES_YOUR_BUILD, result.liveVersion),
                        this::checkAgain);
                break;
            case AVAILABLE:
                showAvailable(result);
                break;
            case FAILED:
                addStatusRow(icon(AboutIcons.warning(this.style.primaryText)),
                        this.content.text("hx_menu_check_failed", FAILED), null, this::checkAgain);
                break;
            default:
                break;
        }
    }

    void setTextsShownListener(Runnable textsShown) {
        this.textsShown = textsShown;
    }

    void showChosenLanguage() {
        if (this.newChanges != null) {
            this.newChanges.showChosenLanguage();
        }
    }

    @Override
    public void onCheckResult(CheckResult result) {
        if (!this.manualCheck.isWaiting() || result.status == UpdateStatus.CHECKING) {
            show(result);
            return;
        }
        this.manualCheck.hold(new CheckResult(result.status, result.liveVersion, result.changes, true));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.content.check.setListener(this);
        this.content.check.request(CheckTrigger.AUTOMATIC);
    }

    @Override
    protected void onDetachedFromWindow() {
        this.manualCheck.cancel();
        this.content.check.clearListener(this);
        super.onDetachedFromWindow();
    }

    private void addIdentity() {
        LinearLayout title = new LinearLayout(getContext());
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.addView(this.style.text(NAME, NAME_SP, this.style.primaryText, this.style.medium),
                new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (this.content.preRelease()) {
            title.addView(OutlineTag.create(this.style, this.content.text("hx_menu_pre_release", PRE_RELEASE)));
        }
        addView(title);
        TextView version = this.style.text(this.content.bundleVersion, VERSION_SP, this.style.primaryText,
                this.style.medium);
        addView(version, wrapWidthWithTopMargin(GAP_DP));
    }

    private void addSupport() {
        String tag;
        String note;
        switch (this.content.support) {
            case SUPPORTED:
                tag = this.content.text("hx_menu_supported", SUPPORTED);
                note = null;
                break;
            case EXPERIMENTAL:
                tag = this.content.text("hx_menu_experimental", EXPERIMENTAL);
                note = hasTarget()
                        ? this.content.text("hx_menu_less_tested", "Less tested than %1$s", this.content.targetVersion)
                        : null;
                break;
            default:
                tag = hasTarget()
                        ? this.content.text("hx_menu_patches_target", PATCHES_TARGET, this.content.targetVersion)
                        : null;
                note = null;
                break;
        }
        LinearLayout line = new LinearLayout(getContext());
        line.setGravity(Gravity.CENTER_VERTICAL);
        Drawable appIcon = getContext().getPackageManager().getApplicationIcon(getContext().getApplicationInfo());
        line.addView(icon(appIcon), new LayoutParams(this.style.dp(APP_ICON_DP), this.style.dp(APP_ICON_DP)));
        WrappingRow labels = new WrappingRow(getContext(), this.style.dp(DEVICE_GAP_DP));
        labels.add(this.style.text(this.content.appLabel(), DETAIL_SP, this.style.secondaryOnTonal, null));
        if (tag != null) {
            labels.add(OutlineTag.create(this.style, tag));
        }
        LayoutParams labelsParams = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelsParams.setMarginStart(this.style.dp(DEVICE_GAP_DP));
        line.addView(labels, labelsParams);
        LayoutParams lineParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lineParams.topMargin = this.style.dp(GAP_DP);
        addView(line, lineParams);
        if (note != null) {
            LayoutParams noteParams = wrapWidthWithTopMargin(NOTE_TOP_MARGIN_DP);
            noteParams.setMarginStart(this.style.dp(APP_ICON_DP + DEVICE_GAP_DP));
            addView(this.style.text(note, NOTE_SP, this.style.secondaryOnTonal, null), noteParams);
        }
    }

    private View loadingIndicator() {
        LoadingIndicatorView indicator = new LoadingIndicatorView(getContext());
        indicator.setIndicatorColor(this.style.accent);
        indicator.setIndeterminate(true);
        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return indicator;
    }

    private void addStatusRow(View leading, String title, String detail, Runnable tap) {
        LinearLayout row = row(tap);
        row.addView(leading, new LayoutParams(this.style.dp(ICON_DP), this.style.dp(ICON_DP)));
        addLabels(row, title, detail);
        this.updateSection.addView(row);
    }

    private String upToDateTitle() {
        return this.content.text("hx_menu_patches_up_to_date", "Patches for %1$s are up to date", this.content.appName);
    }

    private void showAvailable(CheckResult result) {
        int count = result.changes.size();
        String title = this.content.text("hx_menu_version_available", "%1$s available", result.liveVersion);
        String summary = (count == 1)
                ? this.content.text("hx_menu_one_change_for", "%1$d change for %2$s", count, this.content.appName)
                : this.content.text("hx_menu_changes_for", "%1$d changes for %2$s", count, this.content.appName);
        NewChangeList changes = new NewChangeList(this.content, this.translation, result, () -> this.textsShown.run());
        LinearLayout header = row(null);
        header.setBackground(this.style.ripple(ROW_RADIUS_DP));
        addIcon(header, AboutIcons.history(this.style.primaryText));
        addLabels(header, title, summary);
        ImageView expand = icon(AboutIcons.expand(this.style.primaryText));
        header.addView(expand, new LayoutParams(this.style.dp(ICON_DP), this.style.dp(ICON_DP)));
        header.setOnClickListener((view) -> {
            this.unfolded = !this.unfolded;
            animateFold();
            applyFold(header, expand, changes, title, summary, true);
        });
        applyFold(header, expand, changes, title, summary, false);
        this.updateSection.addView(header);
        this.updateSection.addView(changes);
        this.newChanges = changes;
        this.updateSection.addView(footer(changes.translateButton));
    }

    private void animateFold() {
        TransitionSet transition = new TransitionSet().setOrdering(TransitionSet.ORDERING_TOGETHER)
            .addTransition(new ChangeBounds())
            .addTransition(new Fade())
            .setDuration(MenuMotion.STANDARD_DURATION_MS)
            .setInterpolator(MenuMotion.standardEasing());
        ViewParent parent = getParent();
        ViewGroup sceneRoot = (parent instanceof ViewGroup) ? (ViewGroup) parent : this;
        TransitionManager.beginDelayedTransition(sceneRoot, transition);
    }

    private void applyFold(View header, ImageView expand, NewChangeList changes, String title, String summary,
            boolean animated) {
        changes.setUnfolded(this.unfolded);
        float rotation = this.unfolded ? UNFOLDED_ROTATION : 0f;
        if (animated) {
            expand.animate()
                .rotation(rotation)
                .setDuration(MenuMotion.STANDARD_DURATION_MS)
                .setInterpolator(MenuMotion.standardEasing());
        } else {
            expand.setRotation(rotation);
        }
        header.setContentDescription(
                title + ". " + summary + ". " + (this.unfolded ? this.content.text("hx_menu_expanded", "Expanded.")
                        : this.content.text("hx_menu_collapsed", "Collapsed.")));
    }

    private View footer(View translateButton) {
        LinearLayout footer = new LinearLayout(getContext());
        footer.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout remainingWidth = new FrameLayout(getContext());
        remainingWidth.addView(managerButton());
        footer.addView(remainingWidth, new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        int buttonSize = this.style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP);
        footer.addView(translateButton, new LayoutParams(buttonSize, buttonSize));
        LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(BUTTON_TOP_MARGIN_DP);
        footer.setLayoutParams(params);
        return footer;
    }

    private View managerButton() {
        ActionButton button = ActionButton.create(this.style, getContext(),
                this.content.text("hx_menu_manager_button", MANAGER_BUTTON), null,
                () -> AboutLinks.openManager(getContext()));
        button.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START));
        return button;
    }

    private LinearLayout row(Runnable tap) {
        LinearLayout row = new LinearLayout(getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        if (tap != null) {
            row.setBackground(this.style.ripple(ROW_RADIUS_DP));
            row.setOnClickListener((view) -> tap.run());
        }
        return row;
    }

    private void addIcon(LinearLayout row, Drawable icon) {
        row.addView(icon(icon), new LayoutParams(this.style.dp(ICON_DP), this.style.dp(ICON_DP)));
    }

    private void addLabels(LinearLayout row, String title, String detail) {
        LinearLayout labels = new LinearLayout(getContext());
        labels.setOrientation(VERTICAL);
        labels.addView(this.style.text(title, TITLE_SP, this.style.primaryText, null));
        if (detail != null) {
            labels.addView(this.style.text(detail, DETAIL_SP, this.style.secondaryOnTonal, null));
        }
        LayoutParams params = new LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        params.setMarginStart(this.style.dp(ICON_GAP_DP));
        params.setMarginEnd(this.style.dp(ICON_GAP_DP));
        row.addView(labels, params);
    }

    private ImageView icon(Drawable drawable) {
        ImageView view = new ImageView(getContext());
        view.setImageDrawable(drawable);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    private LayoutParams wrapWidthWithTopMargin(int topMarginDp) {
        LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = this.style.dp(topMarginDp);
        return params;
    }

    private boolean hasTarget() {
        return !this.content.targetVersion.trim().isEmpty();
    }

    private void checkAgain() {
        this.manualCheck.start();
        show(new CheckResult(UpdateStatus.CHECKING, null, Collections.emptyList(), false));
        this.content.check.request(CheckTrigger.MANUAL);
    }

}
