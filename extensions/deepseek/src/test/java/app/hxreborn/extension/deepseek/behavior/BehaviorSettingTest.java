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
package app.hxreborn.extension.deepseek.behavior;

import java.util.HashSet;
import java.util.Set;

import org.junit.Assert;
import org.junit.Test;

public final class BehaviorSettingTest {

    private static final int MAXIMUM_DESCRIPTION_LENGTH = 32;

    @Test
    public void readBooleanChoicesFromTheirHostValue() {
        Assert.assertTrue(BehaviorChoice.PLAIN_TEXT.booleanValue());
        Assert.assertFalse(BehaviorChoice.MARKDOWN.booleanValue());
    }

    @Test
    public void giveEverySettingItsOwnPreferenceKey() {
        Set<String> keys = new HashSet<>();
        for (BehaviorSetting setting : BehaviorSetting.values()) {
            Assert.assertTrue(setting.name(), keys.add(setting.preferenceKey));
        }
    }

    @Test
    public void giveEverySettingItsOwnIcon() {
        Set<String> icons = new HashSet<>();
        for (BehaviorSetting setting : BehaviorSetting.values()) {
            Assert.assertTrue(setting.name(), icons.add(setting.iconName));
        }
    }

    @Test
    public void keepEveryRowDescriptionOnOneLine() {
        for (BehaviorSetting setting : BehaviorSetting.values()) {
            Assert.assertTrue(setting.name(), setting.descriptionEnglish.length() <= MAXIMUM_DESCRIPTION_LENGTH);
        }
    }

    @Test
    public void offerTwoBooleanChoicesAndThreeSearchChoices() {
        Assert.assertEquals(2, BehaviorSetting.HTML_PREVIEW.choiceCount());
        Assert.assertEquals(3, BehaviorSetting.SEARCH_AT_LAUNCH.choiceCount());
        Assert.assertEquals(3, BehaviorSetting.SEARCH_IN_NEW_CHATS.choiceCount());
    }

    @Test
    public void writeLowerCaseSearchStatesTheHostParses() {
        Assert.assertEquals("on", BehaviorChoice.SEARCH_ON.hostValue);
        Assert.assertEquals("keep", BehaviorChoice.SEARCH_KEEP.hostValue);
        Assert.assertEquals("off", BehaviorChoice.SEARCH_OFF.hostValue);
    }

}
