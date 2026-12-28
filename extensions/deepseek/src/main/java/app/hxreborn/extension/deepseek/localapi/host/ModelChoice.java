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
package app.hxreborn.extension.deepseek.localapi.host;

final class ModelChoice {

    static final int NO_CHARACTER_LIMIT = -1;

    final String modelType;

    final boolean thinking;

    final boolean searchAllowed;

    final int characterLimit;

    ModelChoice(String modelType, boolean thinking, boolean searchAllowed, int characterLimit) {
        this.modelType = modelType;
        this.thinking = thinking;
        this.searchAllowed = searchAllowed;
        this.characterLimit = characterLimit;
    }

}
