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
(() => {
  const editor = document.getElementById("$EDITOR_ID");
  let restyledBlocks = [];
  let hasJoinedLines = false;

  const isBlock = node =>
    node === editor ||
    (node.nodeType === Node.ELEMENT_NODE && !getComputedStyle(node).display.startsWith("inline"));

  const blockOf = node => (isBlock(node) ? node : blockOf(node.parentNode));

  const lineHasTextBefore = (node, offset) => {
    const isText = node.nodeType === Node.TEXT_NODE;
    if (isText && node.data.slice(0, offset).trim()) return true;
    let previous = isText ? node.previousSibling : node.childNodes[offset - 1];
    while (previous && previous.nodeName !== "BR" && !isBlock(previous)) {
      if (previous.textContent.trim()) return true;
      previous = previous.previousSibling;
    }
    if (previous || isBlock(node)) return false;
    return lineHasTextBefore(node.parentNode, Array.from(node.parentNode.childNodes).indexOf(node));
  };

  const restyle = (block, typography) => {
    const style = block.getAttribute("style");
    restyledBlocks.push({ block, style });
    block.setAttribute("style", `${style || ""};${typography}`);
  };

  const restoreStyles = () => {
    restyledBlocks.forEach(({ block, style }) => {
      if (style === null) {
        block.removeAttribute("style");
      } else {
        block.setAttribute("style", style);
      }
    });
    restyledBlocks = [];
  };

  editor.addEventListener("beforeinput", event => {
    const [range] = event.getTargetRanges();
    if (!range || range.collapsed) return;
    const upper = blockOf(range.startContainer);
    const lower = blockOf(range.endContainer);
    if (upper === lower || !lineHasTextBefore(range.startContainer, range.startOffset)) return;

    hasJoinedLines = true;
    const { fontSize, fontFamily } = getComputedStyle(upper);
    const typography = `font-size:${fontSize}!important;font-family:${fontFamily}!important`;
    if (lower.contains(upper)) restyle(upper, typography);
    restyle(lower, typography);
    setTimeout(restoreStyles);
  });

  editor.addEventListener("input", restoreStyles, true);

  const measureCaret = updateCaretPosition;
  updateCaretPosition = () => {
    const { anchorNode, anchorOffset, isCollapsed } = getSelection();
    const isInsideText = isCollapsed && anchorNode instanceof Text && anchorOffset < anchorNode.length;
    measureCaret();
    if (hasJoinedLines && isInsideText && anchorNode.length === anchorOffset) {
      const splitText = anchorNode.nextSibling;
      anchorNode.appendData(splitText.data);
      splitText.remove();
      getSelection().collapse(anchorNode, anchorOffset);
    }
  };
})();
