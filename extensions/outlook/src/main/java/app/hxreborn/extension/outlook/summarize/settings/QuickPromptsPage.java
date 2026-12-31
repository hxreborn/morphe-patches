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
package app.hxreborn.extension.outlook.summarize.settings;

import java.util.ArrayList;
import java.util.List;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.outlook.summarize.ProviderRows;
import app.hxreborn.extension.outlook.summarize.SummaryStrings;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;
import app.hxreborn.extension.outlook.summarize.provider.QuickPrompt;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;

public final class QuickPromptsPage {

    private static final String PROMPT_ICON = "hx_outlook_ic_quick_prompts";

    private static final String PROMPT_KEY_PREFIX = "quick_prompt_";

    private static final String ADD_KEY = "quick_prompt_add";

    private final PatchesMenuScreen screen;

    private final SummaryStrings strings;

    private final ProviderSettings settings;

    private final ProviderTextDialog textDialog;

    private final Runnable onChanged;

    private final LinearLayout card;

    public QuickPromptsPage(PatchesMenuScreen screen, SummaryStrings strings, ProviderSettings settings,
            ProviderTextDialog textDialog, Runnable onChanged) {
        this.screen = screen;
        this.strings = strings;
        this.settings = settings;
        this.textDialog = textDialog;
        this.onChanged = onChanged;
        this.card = screen.rows().card();
    }

    public static String summary(SummaryStrings strings, int count) {
        if (count == 0) {
            return strings.quickPromptsNone();
        }
        return (count == 1) ? strings.quickPromptsOne() : strings.quickPromptsCount(count);
    }

    public View create() {
        show();
        return ProviderRows.page(this.screen, this.strings.quickPromptsTitle(), null, this.card);
    }

    private void show() {
        this.card.removeAllViews();
        List<QuickPrompt> prompts = this.settings.quickPrompts();
        for (int index = 0; index < prompts.size(); index++) {
            QuickPrompt prompt = prompts.get(index);
            int position = index;
            this.screen.rows()
                .actionRow(this.card, PROMPT_KEY_PREFIX + index, PROMPT_ICON, prompt.label(), prompt.text(),
                        () -> edit(position, prompt));
        }
        if (prompts.size() < ProviderSettings.MAX_QUICK_PROMPTS) {
            this.screen.rows()
                .actionRow(this.card, ADD_KEY, PROMPT_ICON, this.strings.quickPromptAdd(),
                        this.strings.quickPromptsSummary(), this::add);
        }
    }

    private void add() {
        this.textDialog.editQuickPrompt(this.strings.quickPromptAdd(), "", "", (label, text) -> {
            List<QuickPrompt> prompts = new ArrayList<>(this.settings.quickPrompts());
            QuickPrompt added = QuickPrompt.of(label, text);
            if (added != null) {
                prompts.add(added);
                save(prompts);
            }
        }, null);
    }

    private void edit(int position, QuickPrompt prompt) {
        this.textDialog.editQuickPrompt(this.strings.quickPromptEdit(), prompt.label(), prompt.text(),
                (label, text) -> {
                    List<QuickPrompt> prompts = new ArrayList<>(this.settings.quickPrompts());
                    QuickPrompt edited = QuickPrompt.of(label, text);
                    if (edited != null && position < prompts.size()) {
                        prompts.set(position, edited);
                        save(prompts);
                    }
                }, () -> {
                    List<QuickPrompt> prompts = new ArrayList<>(this.settings.quickPrompts());
                    if (position < prompts.size()) {
                        prompts.remove(position);
                        save(prompts);
                    }
                });
    }

    private void save(List<QuickPrompt> prompts) {
        if (!this.settings.setQuickPrompts(prompts)) {
            Toast.makeText(this.screen.activity(), this.strings.quickPromptsFailed(), Toast.LENGTH_SHORT).show();
        }
        show();
        this.onChanged.run();
    }

}
