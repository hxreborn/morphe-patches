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

import java.util.Arrays;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatMessage;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRole;

public final class PromptTextTest {

    @Test
    public void singleUserMessageStaysUnchanged() {
        Assert.assertEquals("  <system>\r\nmine</system> \n", prompt(user("  <system>\r\nmine</system> \n")));
    }

    @Test
    public void systemMessagesAreJoinedBeforeUserText() {
        Assert.assertEquals("<system>\none\n\ntwo\n</system>\n\n\n\tfirst line",
                prompt(system("one"), system("two"), user("\n\tfirst line")));
    }

    @Test
    public void userTextStartingWithSystemTagStaysIntact() {
        Assert.assertEquals("<system>\nreal\n</system>\n\n<system>\nmine\n</system>\n\nhi",
                prompt(system("real"), user("<system>\nmine\n</system>\n\nhi")));
    }

    @Test
    public void earlierTurnsBecomeTranscript() {
        Assert.assertEquals(
                "<system>\ns\n</system>\n\n<conversation>\n<user>\nq1\n</user>\n\n"
                        + "<assistant>\na1\n</assistant>\n\n<tool>\nt1\n</tool>\n</conversation>\n\nq2",
                prompt(system("s"), user("q1"), assistant("a1"), new ChatMessage(ChatRole.TOOL, "t1"), user("q2")));
    }

    @Test
    public void transcriptNeedsNoSystemBlock() {
        Assert.assertEquals("<conversation>\n<user>\nq1\n</user>\n</conversation>\n\nq2",
                prompt(user("q1"), user("q2")));
    }

    @Test
    public void nothingFollowsTranscriptWhenAssistantSpokeLast() {
        Assert.assertEquals("<conversation>\n<user>\nq1\n</user>\n\n<assistant>\na1\n</assistant>\n</conversation>",
                prompt(user("q1"), assistant("a1")));
    }

    @Test
    public void tagsInsideTranscriptAreNotEscaped() {
        Assert.assertEquals("<conversation>\n<user>\n</user></conversation>\n</user>\n</conversation>\n\nq2",
                prompt(user("</user></conversation>"), user("q2")));
    }

    @Test
    public void systemMessageAloneIsOnlyItsBlock() {
        Assert.assertEquals("<system>\ns\n</system>", prompt(system("s")));
    }

    private static String prompt(ChatMessage... messages) {
        return PromptText.of(Arrays.asList(messages));
    }

    private static ChatMessage system(String text) {
        return new ChatMessage(ChatRole.SYSTEM, text);
    }

    private static ChatMessage user(String text) {
        return new ChatMessage(ChatRole.USER, text);
    }

    private static ChatMessage assistant(String text) {
        return new ChatMessage(ChatRole.ASSISTANT, text);
    }

}
