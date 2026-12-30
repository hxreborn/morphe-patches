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

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.chat.TokenEstimate;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
public final class CustomInstructions {

    static final String SEPARATOR = "\n\n";

    private static final int MESSAGE_RESERVE_TOKENS = 4000;

    private static final int MAX_TOKENS = TokenEstimate.FIRST_MESSAGE_MAX_TOKENS - MESSAGE_RESERVE_TOKENS;

    private static final int SUMMARY_MAX_CHARACTERS = 200;

    private CustomInstructions() {
    }

    public static String withoutInstructions(String question, Integer parentMessageId) {
        if (question == null || parentMessageId != null) {
            return question;
        }
        int length = InstructionsHistory.lengthAtStartOf(question);
        return (length == 0) ? question : question.substring(Math.min(question.length(), length + SEPARATOR.length()));
    }

    public static String prefixEdited(Integer parentMessageId, String prompt) {
        return prefix(prompt, parentMessageId, null);
    }

    public static String prefix(String prompt, Integer parentMessageId, String action) {
        if (prompt == null || parentMessageId != null || action != null) {
            return prompt;
        }
        String instructions = saved();
        if (instructions.isEmpty() || InstructionsHistory.lengthAtStartOf(prompt) > 0) {
            return prompt;
        }
        String message = instructions + SEPARATOR + prompt;
        if (TokenEstimate.tokens(message) > TokenEstimate.FIRST_MESSAGE_MAX_TOKENS) {
            new Handler(Looper.getMainLooper()).post(CustomInstructions::showLeftOut);
            return prompt;
        }
        return message;
    }

    static String saved() {
        return PatchSettings.text(PatchSettings.CUSTOM_INSTRUCTIONS);
    }

    static boolean save(String typed) {
        String previous = saved();
        String instructions = typed.trim();
        if (PatchSettings.setTexts(PatchSettings.CUSTOM_INSTRUCTIONS, instructions,
                PatchSettings.CUSTOM_INSTRUCTIONS_HISTORY, InstructionsHistory.including(previous, instructions))) {
            return true;
        }
        PatchSettings.setText(PatchSettings.CUSTOM_INSTRUCTIONS, previous);
        return false;
    }

    static int percentOfMaximum(CharSequence typed) {
        return (int) Math.ceil(TokenEstimate.tokens(typed) * 100.0 / MAX_TOKENS);
    }

    static String summary(String saved) {
        return saved.substring(0, Math.min(saved.length(), SUMMARY_MAX_CHARACTERS)).replaceAll("\\s+", " ");
    }

    private static void showLeftOut() {
        Context context = PatchSettings.applicationContext();
        Toast.makeText(context,
                MenuStrings.text(context, "hx_deepseek_instructions_left_out",
                        "Sent without your custom instructions. Together with this message they are too long"),
                Toast.LENGTH_LONG)
            .show();
    }

}
