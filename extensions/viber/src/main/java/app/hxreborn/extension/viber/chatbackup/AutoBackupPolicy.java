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
package app.hxreborn.extension.viber.chatbackup;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

final class AutoBackupPolicy {

    static final String FILE_NAME_FORMAT = "'viber-chats-'yyyy-MM-dd-HHmm'.zip'";

    private static final long MILLIS_PER_HOUR = TimeUnit.HOURS.toMillis(1);

    private static final Pattern FILE_NAME = Pattern.compile("viber-chats-\\d{4}-\\d{2}-\\d{2}-\\d{4}\\.zip");

    private AutoBackupPolicy() {
    }

    static boolean isDue(long now, long lastTime, int intervalHours) {
        if (intervalHours <= 0) {
            return false;
        }
        if (lastTime <= 0 || now < lastTime) {
            return true;
        }
        return now - lastTime >= intervalHours * MILLIS_PER_HOUR;
    }

    static boolean isScheduledName(String name) {
        return name != null && FILE_NAME.matcher(name).matches();
    }

    static BackupFolderUsage usage(Map<String, Long> sizes) {
        int count = 0;
        long total = 0;
        String newest = null;
        for (Map.Entry<String, Long> file : sizes.entrySet()) {
            if (!isScheduledName(file.getKey())) {
                continue;
            }
            count++;
            total += file.getValue();
            if (newest == null || file.getKey().compareTo(newest) > 0) {
                newest = file.getKey();
            }
        }
        return new BackupFolderUsage(count, total, (newest != null) ? sizes.get(newest) : 0L);
    }

    static List<String> expired(Collection<String> names, int keep, String newest) {
        if (keep <= 0) {
            return Collections.emptyList();
        }
        List<String> candidates = new ArrayList<>();
        for (String name : names) {
            if (isScheduledName(name) && !name.equals(newest)) {
                candidates.add(name);
            }
        }
        Collections.sort(candidates);
        int retainedOthers = keep - (names.contains(newest) ? 1 : 0);
        int excess = candidates.size() - retainedOthers;
        if (excess <= 0) {
            return Collections.emptyList();
        }
        return candidates.subList(0, excess);
    }

}
