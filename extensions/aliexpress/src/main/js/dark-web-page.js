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
(function () {
  if (window.hxDarkWebPage) return;
  window.hxDarkWebPage = true;
  var PAGE_SURFACE = '__PAGE_SURFACE__';
  var HEADER_SURFACE = '__HEADER_SURFACE__';
  var CARD_LIGHTNESS = 0x1E / 255;
  var PRIMARY_TEXT_LIGHTNESS = 0xE8 / 255;
  var NIGHT_STATE = 'hxNight';
  var OPAQUE_ALPHA = 0.5;
  var DARK_TEXT_MAX_LIGHTNESS = 0.4;
  var DARK_SURFACE_MAX_LIGHTNESS = 0.5;
  var PALE_SURFACE_MIN_LIGHTNESS = 0.65;
  var LIGHT_TEXT_MIN_LIGHTNESS = 0.8;
  var ACCENT_TEXT_LIGHTNESS = 0x19 / 255;

  function parseRgba(color) {
    var match = /rgba?\(([^)]+)\)/.exec(color);
    if (!match) return null;
    var parts = match[1].split(',').map(parseFloat);
    return { r: parts[0], g: parts[1], b: parts[2], a: parts.length > 3 ? parts[3] : 1 };
  }

  function toHsl(color) {
    var r = color.r / 255, g = color.g / 255, b = color.b / 255;
    var max = Math.max(r, g, b), min = Math.min(r, g, b);
    var hsl = { h: 0, s: 0, l: (max + min) / 2, a: color.a };
    if (max !== min) {
      var delta = max - min;
      hsl.s = hsl.l > 0.5 ? delta / (2 - max - min) : delta / (max + min);
      hsl.h = max === r ? (g - b) / delta + (g < b ? 6 : 0) : max === g ? (b - r) / delta + 2 : (r - g) / delta + 4;
      hsl.h /= 6;
    }
    return hsl;
  }

  function hslToCss(h, s, l, alpha) {
    function channel(n) {
      var k = (n + h * 12) % 12, a = s * Math.min(l, 1 - l);
      return Math.round(255 * (l - a * Math.max(-1, Math.min(k - 3, 9 - k, 1))));
    }
    return 'rgba(' + channel(0) + ',' + channel(8) + ',' + channel(4) + ',' + alpha + ')';
  }

  function isLightSurface(hsl) {
    return hsl.l > 0.82 || (hsl.l > 0.7 && hsl.s < 0.35);
  }

  function nightSurface(hsl) {
    return hslToCss(hsl.h, Math.min(hsl.s, 0.35), CARD_LIGHTNESS + (1 - hsl.l) * 0.6, hsl.a);
  }

  function nightText(hsl) {
    return hslToCss(hsl.h, hsl.s, PRIMARY_TEXT_LIGHTNESS - hsl.l * 0.4, hsl.a);
  }

  function nightGradient(gradient) {
    var changed = false;
    var result = gradient.replace(/rgba?\([^)]+\)/g, function (stop) {
      var color = parseRgba(stop);
      if (!color || color.a <= OPAQUE_ALPHA) return stop;
      var hsl = toHsl(color);
      if (hsl.l <= 0.7) return stop;
      changed = true;
      return nightSurface(hsl);
    });
    return changed ? result : null;
  }

  function hasUrlImage(style) {
    return style.backgroundImage.indexOf('url(') >= 0;
  }

  function nightState(element) {
    return element[NIGHT_STATE] || (element[NIGHT_STATE] = { properties: [], darkSurface: false });
  }

  function clearNightState(element) {
    var state = element[NIGHT_STATE];
    if (!state) return;
    state.properties.forEach(function (property) {
      element.style.removeProperty(property);
    });
    delete element[NIGHT_STATE];
  }

  function createBatch() {
    var verdicts = new Map();
    var imageLayers = new Map();

    function absoluteImageLayers(parent) {
      var layers = imageLayers.get(parent);
      if (layers) return layers;
      layers = [];
      for (var child = parent.firstElementChild; child; child = child.nextElementSibling) {
        var style = getComputedStyle(child);
        if (style.position !== 'absolute') continue;
        if (child.tagName === 'IMG' || child.tagName === 'CANVAS' || hasUrlImage(style)) {
          layers.push({ element: child, box: child.getBoundingClientRect() });
        }
      }
      imageLayers.set(parent, layers);
      return layers;
    }

    function ownVerdict(node) {
      if (verdicts.has(node)) return verdicts.get(node);
      var verdict = null;
      var state = node[NIGHT_STATE];
      var style = getComputedStyle(node);
      if (state && state.darkSurface) {
        verdict = 'dark';
      } else if (hasUrlImage(style)) {
        verdict = 'image';
      } else {
        var color = parseRgba(style.backgroundColor);
        if (color && color.a > OPAQUE_ALPHA) {
          var lightness = toHsl(color).l;
          verdict = lightness > PALE_SURFACE_MIN_LIGHTNESS ? 'pale'
            : lightness > DARK_SURFACE_MAX_LIGHTNESS ? 'light' : 'dark';
        } else if (style.backgroundImage.indexOf('gradient') >= 0) {
          verdict = 'light';
        }
      }
      verdicts.set(node, verdict);
      return verdict;
    }

    function surfaceBehind(element) {
      var box = element.getBoundingClientRect();
      var x = box.left + box.width / 2, y = box.top + box.height / 2;
      for (var node = element; node && node !== document.documentElement; node = node.parentElement) {
        if (node.parentElement) {
          var layers = absoluteImageLayers(node.parentElement);
          for (var i = 0; i < layers.length; i++) {
            var layer = layers[i];
            if (layer.element !== node && x >= layer.box.left && x <= layer.box.right
              && y >= layer.box.top && y <= layer.box.bottom) return 'image';
          }
        }
        var verdict = ownVerdict(node);
        if (verdict) return verdict;
      }
      return 'dark';
    }

    return { surfaceBehind: surfaceBehind };
  }

  function surfaceWrites(element) {
    if (element[NIGHT_STATE]) return null;
    var writes = { properties: [], darkSurface: false };
    var style = getComputedStyle(element);
    var color = parseRgba(style.backgroundColor);
    if (color && color.a > 0) {
      var hsl = toHsl(color);
      if (isLightSurface(hsl)) {
        writes.properties.push(['background-color', nightSurface(hsl)]);
        writes.darkSurface = color.a > OPAQUE_ALPHA;
        if (writes.darkSurface && hasUrlImage(style)) writes.properties.push(['background-blend-mode', 'multiply']);
      }
    }
    var image = style.backgroundImage;
    if (image.indexOf('gradient') >= 0 && !hasUrlImage(style)) {
      var gradient = nightGradient(image);
      if (gradient) {
        writes.properties.push(['background-image', gradient]);
        writes.darkSurface = true;
      }
    }
    var border = parseRgba(style.borderTopColor);
    if (border && parseFloat(style.borderTopWidth) > 0) {
      var borderHsl = toHsl(border);
      if (isLightSurface(borderHsl)) writes.properties.push(['border-color', nightSurface(borderHsl)]);
    }
    return writes;
  }

  function showsText(element) {
    for (var node = element.firstChild; node; node = node.nextSibling) {
      if (node.nodeType === 3 && node.textContent.trim()) return true;
    }
    return element.tagName === 'INPUT' || element.tagName === 'TEXTAREA';
  }

  function textWrite(element, batch) {
    if (!showsText(element)) return null;
    var color = parseRgba(getComputedStyle(element).color);
    if (!color) return null;
    var hsl = toHsl(color);
    var isDarkText = hsl.l < DARK_TEXT_MAX_LIGHTNESS;
    if (!isDarkText && hsl.l <= LIGHT_TEXT_MIN_LIGHTNESS) return null;
    var surface = batch.surfaceBehind(element);
    if (isDarkText) return surface === 'dark' ? nightText(hsl) : null;
    return surface === 'pale' ? hslToCss(hsl.h, hsl.s, ACCENT_TEXT_LIGHTNESS, hsl.a) : null;
  }

  function setNightProperty(element, property, value) {
    element.style.setProperty(property, value, 'important');
    nightState(element).properties.push(property);
  }

  function applyNightColors(roots) {
    var elements = [];
    roots.forEach(function (root) {
      elements.push(root);
      Array.prototype.push.apply(elements, root.querySelectorAll('*'));
    });
    var surfaces = elements.map(surfaceWrites);
    elements.forEach(function (element, index) {
      var surface = surfaces[index];
      if (!surface) return;
      nightState(element).darkSurface = surface.darkSurface;
      surface.properties.forEach(function (write) {
        setNightProperty(element, write[0], write[1]);
      });
    });
    var batch = createBatch();
    var texts = elements.map(function (element) {
      return textWrite(element, batch);
    });
    elements.forEach(function (element, index) {
      if (texts[index]) setNightProperty(element, 'color', texts[index]);
    });
  }

  function outermostRoots(nodes) {
    var unique = Array.from(new Set(nodes)).filter(function (node) {
      return node.isConnected;
    });
    return unique.filter(function (node) {
      return !unique.some(function (other) {
        return other !== node && other.contains(node);
      });
    });
  }

  var pendingRoots = [];
  var frameScheduled = false;
  function applyPendingNightColors() {
    frameScheduled = false;
    var roots = outermostRoots(pendingRoots);
    pendingRoots = [];
    roots.forEach(function (root) {
      root.querySelectorAll('*').forEach(clearNightState);
      clearNightState(root);
    });
    if (roots.length) applyNightColors(roots);
  }

  var headerStyle = document.createElement('style');
  headerStyle.textContent = '.header-navbar:not(.header-navbar-fixed)'
    + '{background-color:' + HEADER_SURFACE + ';background-blend-mode:multiply}';
  document.documentElement.appendChild(headerStyle);
  document.documentElement.style.setProperty('color-scheme', 'only light', 'important');
  document.documentElement.style.setProperty('background-color', PAGE_SURFACE, 'important');
  applyNightColors([document.documentElement]);
  new MutationObserver(function (records) {
    records.forEach(function (record) {
      if (record.type === 'attributes') {
        if (record.oldValue !== record.target.getAttribute('class')) pendingRoots.push(record.target);
        return;
      }
      record.addedNodes.forEach(function (node) {
        if (node.nodeType === 1) pendingRoots.push(node);
        if (node.nodeType === 3 && node.parentElement) pendingRoots.push(node.parentElement);
      });
    });
    if (pendingRoots.length && !frameScheduled) {
      frameScheduled = true;
      requestAnimationFrame(applyPendingNightColors);
    }
  }).observe(document.documentElement, {
    childList: true, subtree: true, attributes: true, attributeFilter: ['class'], attributeOldValue: true
  });
})();
