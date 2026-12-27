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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;

public final class MenuConfirmation {

    public final String title;

    public final String message;

    public final String confirmLabel;

    public final String cancelLabel;

    private final Runnable action;

    private final RestartPrompt prompt;

    private MenuConfirmation(String title, String message, String confirmLabel, String cancelLabel, Runnable action,
            RestartPrompt prompt) {
        this.title = title;
        this.message = message;
        this.confirmLabel = confirmLabel;
        this.cancelLabel = cancelLabel;
        this.action = action;
        this.prompt = prompt;
    }

    public static MenuConfirmation restart(Context context, String message, RestartPrompt prompt) {
        return new MenuConfirmation(MenuStrings.text(context, "hx_menu_restart_required", "Restart required"), message,
                MenuStrings.text(context, "hx_menu_restart", "Restart"),
                MenuStrings.text(context, "hx_menu_later", "Later"), null, prompt);
    }

    public static MenuConfirmation reset(PatchesMenuScreen menu, Runnable action) {
        return reset(menu, resetDescription(menu.activity()), action);
    }

    static MenuConfirmation reset(PatchesMenuScreen menu, String message, Runnable action) {
        Context context = menu.activity();
        MenuLanguage.restartSetting(context, menu);
        return reset(context, MenuStrings.text(context, "hx_menu_reset_question", "Reset to defaults?"), message,
                () -> {
                    MenuLanguage.resetToDefault(context);
                    action.run();
                });
    }

    public static MenuConfirmation reset(Context context, String title, String message, Runnable action) {
        return action(context, title, message, MenuStrings.text(context, "hx_menu_reset", "Reset"), action);
    }

    public static MenuConfirmation action(Context context, String title, String message, String confirmLabel,
            Runnable action) {
        return new MenuConfirmation(title, message, confirmLabel, MenuStrings.text(context, "hx_menu_cancel", "Cancel"),
                action, null);
    }

    static String resetDescription(Context context) {
        return MenuStrings.text(context, "hx_menu_reset_description", PatchesMenuText.RESET_DESCRIPTION);
    }

    static String withDeletions(String description, String deletions) {
        return (deletions != null) ? description + "\n" + deletions : description;
    }

    public void confirm() {
        if (this.prompt != null) {
            this.prompt.restart();
        } else {
            this.action.run();
        }
    }

    public void cancel() {
        if (this.prompt != null) {
            this.prompt.later();
        }
    }

    public void dismissed() {
        if (this.prompt != null) {
            this.prompt.dismissed();
        }
    }

}
