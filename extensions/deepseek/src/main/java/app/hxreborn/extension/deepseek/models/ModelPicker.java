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
package app.hxreborn.extension.deepseek.models;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class ModelPicker {

    private static final String EXPERT_MODEL = "expert";

    private static final String VISION_MODEL = "vision";

    private ModelPicker() {
    }

    public static boolean isSwitchable(String modelType, boolean switchable) {
        return switchable || (isExpertOrVision(modelType) && PatchSettings.showExpertAndVisionModels());
    }

    private static boolean isExpertOrVision(String modelType) {
        return EXPERT_MODEL.equals(modelType) || VISION_MODEL.equals(modelType);
    }

}
