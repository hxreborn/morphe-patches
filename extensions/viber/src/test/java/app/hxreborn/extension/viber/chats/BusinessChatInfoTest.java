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
package app.hxreborn.extension.viber.chats;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public class BusinessChatInfoTest {

    private static final List<String> ALL_SECTIONS = Arrays.asList("media", "mute_chat", "block");

    private static final Map<Object, Boolean> NO_SECTIONS = Collections.emptyMap();

    private static final long NOW = 1_000;

    @Test
    public void showEverySectionOfTheHiddenInfoPage() {
        Map<Object, Boolean> shown = BusinessChatInfo.sections(NO_SECTIONS, ALL_SECTIONS, true);

        Assert.assertEquals(ALL_SECTIONS, Arrays.asList(shown.keySet().toArray()));
        Assert.assertFalse(shown.containsValue(Boolean.FALSE));
    }

    @Test
    public void keepHostSectionsWhenDisabled() {
        Assert.assertSame(NO_SECTIONS, BusinessChatInfo.sections(NO_SECTIONS, ALL_SECTIONS, false));
    }

    @Test
    public void keepHostSectionsWithoutSectionList() {
        Map<Object, Boolean> host = new LinkedHashMap<>();

        Assert.assertSame(host, BusinessChatInfo.sections(host, null, true));
    }

    @Test
    public void keepAccountPageOfSystemAccounts() {
        Assert.assertTrue(BusinessChatInfo.showsAccountPage(false, true, true));
        Assert.assertFalse(BusinessChatInfo.showsAccountPage(false, false, true));
    }

    @Test
    public void keepHostPageChoiceWhenDisabled() {
        Assert.assertTrue(BusinessChatInfo.showsAccountPage(true, false, false));
        Assert.assertFalse(BusinessChatInfo.showsAccountPage(false, true, false));
    }

    @Test
    public void keepRunningMuteMissingFromServer() {
        Assert.assertFalse(BusinessChatInfo.unmuteMissingFromServer(true, -1, NOW, true));
        Assert.assertFalse(BusinessChatInfo.unmuteMissingFromServer(true, NOW + 1, NOW, true));
    }

    @Test
    public void endExpiredMuteMissingFromServer() {
        Assert.assertTrue(BusinessChatInfo.unmuteMissingFromServer(true, NOW, NOW, true));
    }

    @Test
    public void followServerMuteListWhenDisabled() {
        Assert.assertTrue(BusinessChatInfo.unmuteMissingFromServer(true, -1, NOW, false));
        Assert.assertFalse(BusinessChatInfo.unmuteMissingFromServer(false, 0, NOW, false));
    }
}
