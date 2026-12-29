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
import java.util.List;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.about.translation.EntryTranslation;
import app.hxreborn.extension.shared.patchesmenu.motion.letters.TextReplacement;
import app.hxreborn.extension.shared.patchesmenu.translation.ChangelogTranslation;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangelogRelease;
import app.hxreborn.extension.shared.patchesmenu.update.CheckResult;

final class NewChangeList extends LinearLayout {

    private static final int TOP_MARGIN_DP = 12;

    private static final int GAP_DP = 8;

    final View translateButton;

    private final EntryTranslation entryTranslation;

    private final List<ChangelogRelease> original;

    private final Runnable textsShown;

    private boolean unfolded;

    private boolean fullyShown;

    NewChangeList(AboutContent content, ChangelogTranslation translation, CheckResult result, Runnable textsShown) {
        super(content.host.activity());
        this.textsShown = textsShown;
        this.original = Collections
            .singletonList(new ChangelogRelease(result.liveVersion, null, false, result.changes));
        this.entryTranslation = new EntryTranslation(content, translation, this::showTexts);
        this.translateButton = this.entryTranslation.control.action;
        setOrientation(VERTICAL);
        SettingsStyle style = content.host.style();
        for (ChangeEntry change : result.changes) {
            LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.topMargin = style.dp((getChildCount() == 0) ? TOP_MARGIN_DP : GAP_DP);
            addView(ChangeChip.row(getContext(), style, style.cardSurface, change), params);
        }
    }

    void setFullyShown(boolean fullyShown) {
        if (this.fullyShown && !fullyShown) {
            for (int index = 0; index < getChildCount(); index++) {
                ChangeChip.finishTexts((LinearLayout) getChildAt(index));
            }
        }
        this.fullyShown = fullyShown;
    }

    void setUnfolded(boolean unfolded) {
        if (this.unfolded != unfolded) {
            this.unfolded = unfolded;
            showReleases();
        }
    }

    private void showReleases() {
        this.entryTranslation.show(this.unfolded ? this.original : Collections.<ChangelogRelease>emptyList());
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        showChosenLanguage();
    }

    @Override
    protected void onDetachedFromWindow() {
        this.entryTranslation.closePage();
        super.onDetachedFromWindow();
    }

    void showChosenLanguage() {
        if (!this.unfolded) {
            showTexts(this.original);
        }
        showReleases();
    }

    private void showTexts(List<ChangelogRelease> shown) {
        TextReplacement texts = this.fullyShown ? TextReplacement.animated(this) : TextReplacement.atOnce();
        List<ChangeEntry> changes = shown.get(0).changes;
        for (int index = 0; index < changes.size(); index++) {
            ChangeChip.setTexts((LinearLayout) getChildAt(index), changes.get(index), texts);
        }
        this.textsShown.run();
    }

}
