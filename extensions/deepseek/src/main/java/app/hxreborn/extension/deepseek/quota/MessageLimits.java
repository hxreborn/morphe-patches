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
package app.hxreborn.extension.deepseek.quota;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

@SuppressWarnings("unused")
public final class MessageLimits {

    private static final int DEFAULT_QUOTA = 5;

    private static final Integer NO_QUOTA = Integer.MAX_VALUE;

    private static volatile int editQuota = DEFAULT_QUOTA;

    private static volatile int regenerateQuota = DEFAULT_QUOTA;

    private MessageLimits() {
    }

    public static Integer editQuota(Integer quota) {
        editQuota = orDefault(quota);
        return lifted(quota);
    }

    public static Integer regenerateQuota(Integer quota) {
        regenerateQuota = orDefault(quota);
        return lifted(quota);
    }

    public static boolean sendEditAsNewMessage(int versions) {
        return pastQuota(versions, editQuota);
    }

    public static boolean resendQuestion(int versions, boolean optionChosen) {
        if (!pastQuota(versions, regenerateQuota)) {
            return false;
        }
        new Handler(Looper.getMainLooper()).post(() -> showResent(optionChosen));
        return true;
    }

    private static boolean pastQuota(int versions, int quota) {
        return versions > quota && PatchSettings.liftEditAndRegenerateLimits();
    }

    private static int orDefault(Integer quota) {
        return (quota != null) ? quota : DEFAULT_QUOTA;
    }

    private static Integer lifted(Integer quota) {
        return PatchSettings.liftEditAndRegenerateLimits() ? NO_QUOTA : quota;
    }

    private static void showResent(boolean optionChosen) {
        if (optionChosen) {
            showOnce(PatchSettings.RESEND_WITHOUT_OPTION_NOTICE_SHOWN, "hx_deepseek_question_resent_without_option",
                    "Regeneration limit reached. Sending your question again as a new version, "
                            + "without the option you chose");
        } else {
            showOnce(PatchSettings.RESEND_NOTICE_SHOWN, "hx_deepseek_question_resent",
                    "Regeneration limit reached. Sending your question again as a new version");
        }
    }

    private static void showOnce(String noticeKey, String stringName, String english) {
        if (PatchSettings.isEnabled(noticeKey, false)) {
            return;
        }
        PatchSettings.setEnabled(noticeKey, true);
        Context context = PatchSettings.applicationContext();
        Toast.makeText(context, MenuStrings.text(context, stringName, english), Toast.LENGTH_LONG).show();
    }

}
