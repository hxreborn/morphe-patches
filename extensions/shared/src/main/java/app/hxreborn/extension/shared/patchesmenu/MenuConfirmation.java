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
package app.hxreborn.extension.shared.patchesmenu;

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

    public static MenuConfirmation restart(String message, RestartPrompt prompt) {
        return new MenuConfirmation("Restart required", message, "Restart", "Later", null, prompt);
    }

    public static MenuConfirmation reset(String message, Runnable action) {
        return reset("Reset to defaults?", message, action);
    }

    public static MenuConfirmation reset(String title, String message, Runnable action) {
        return new MenuConfirmation(title, message, "Reset", "Cancel", action, null);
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
