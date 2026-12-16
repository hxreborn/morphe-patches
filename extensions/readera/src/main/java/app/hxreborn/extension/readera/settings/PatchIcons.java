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
package app.hxreborn.extension.readera.settings;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class PatchIcons {

    private static final Map<String, String> BY_TITLE = byTitle();

    private PatchIcons() {
    }

    public static String of(String patchTitle) {
        return BY_TITLE.get(patchTitle);
    }

    private static Map<String, String> byTitle() {
        Map<String, String> icons = new HashMap<>();
        icons.put("Accent color", "palette");
        icons.put("App theme", "contrast");
        icons.put("Background listening", "headphones");
        icons.put("Clock and battery page indicators", "pin");
        icons.put("Colored quotes", "format_quote");
        icons.put("Copy with source", "content_copy");
        icons.put("Custom fonts", "font_download");
        icons.put("Dictionary section", "dictionary");
        icons.put("Dictionary word colors", "format_color_text");
        icons.put("Full book descriptions", "description");
        icons.put("Import log-named text files", "description");
        icons.put("Library full screen", "fullscreen");
        icons.put("Library view modes", "view_module");
        icons.put("Lock screen on Read chapter aloud", "lock");
        icons.put("Material 3 controls", "toggle_on");
        icons.put("More sleep timer choices", "bedtime");
        icons.put("Omit words and symbols", "format_strikethrough");
        icons.put("Page counter in long chapters", "pin");
        icons.put("Page thumbnails", "photo_library");
        icons.put("Pause Read aloud for short sounds", "graphic_eq");
        icons.put("Quotes and notes section", "sticky_note_2");
        icons.put("Read aloud from selection", "record_voice_over");
        icons.put("Read aloud notification controls", "notifications");
        icons.put("Read chapter aloud", "hearing");
        icons.put("Read footnotes aloud", "notes");
        icons.put("Remove nags", "do_not_disturb_on");
        icons.put("Search bookmarks and quotes", "search");
        icons.put("Search selection in book", "search");
        icons.put("Skip headers and footers", "view_agenda");
        icons.put("Speech pitch slider", "graphic_eq");
        icons.put("Speech rate slider", "speed");
        icons.put("Spoken sentence highlight color", "format_color_text");
        icons.put("Stop Read aloud at book end", "notifications");
        return Collections.unmodifiableMap(icons);
    }

}
