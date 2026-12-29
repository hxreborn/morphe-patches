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
package app.hxreborn.extension.deepseek.instructions;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class InstructionsLength implements TextWatcher {

    private static final int SHOWN_FROM_PERCENT = 25;

    private static final int FULL_PERCENT = 100;

    private static final float DISABLED_ALPHA = 0.38f;

    private final SettingsStyle style;

    private final TextView line;

    private final Button save;

    private int shownPercent = -1;

    InstructionsLength(SettingsStyle style, TextView line, Button save) {
        this.style = style;
        this.line = line;
        this.save = save;
    }

    void show(CharSequence text) {
        int percent = CustomInstructions.percentOfMaximum(text);
        if (percent == this.shownPercent) {
            return;
        }
        this.shownPercent = percent;
        boolean fits = percent <= FULL_PERCENT;
        this.line.setVisibility((percent >= SHOWN_FROM_PERCENT) ? View.VISIBLE : View.GONE);
        this.line.setText(fits
                ? MenuStrings.text(this.line.getContext(), "hx_deepseek_instructions_length",
                        "%1$d%% of the maximum. Leaves less room for your first message and its files", percent)
                : MenuStrings.text(this.line.getContext(), "hx_deepseek_instructions_too_long",
                        "%1$d%% of the maximum. Shorten the text to save it", percent));
        this.line.setTextColor(fits ? this.style.secondaryText : this.style.primaryText);
        this.save.setEnabled(fits);
        this.save.setAlpha(fits ? 1 : DISABLED_ALPHA);
    }

    @Override
    public void beforeTextChanged(CharSequence text, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence text, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable text) {
        show(text);
    }

}
