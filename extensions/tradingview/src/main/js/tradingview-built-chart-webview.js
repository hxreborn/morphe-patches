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
  if (window.hxPlanLimits) return;
  var barTools = null;
  var MISSING_PLOT_VALUE = 1e100;
  var SESSION_WITH_MIDDAY_BREAK = /[,U]/;
  var REFUSED_INDICATOR = "This indicator only works on TradingView's free intervals, such as 1, 3 or 5 minutes";
  var EVENT_INDICATORS = ['Dividends', 'Splits', 'Earnings', 'BarSetContinuousRollDates'];
  var COMPARE_VALUES = {
    open: function (values) { return values[0]; },
    high: function (values) { return Math.max.apply(null, values); },
    low: function (values) { return Math.min.apply(null, values); },
    close: function (values) { return values[values.length - 1]; }
  };
  var PINE_SERVICE = 'https://pine-facade.tradingview.com/pine-facade/';
  var INDICATOR_DECLARATION = /^(indicator\(.*)\)\s*$/m;
  var TIMEFRAME_ARGUMENTS = '$1, timeframe="", timeframe_gaps=false)';
  var TIMEFRAME_TURNAROUND = '_hx_timeframe';
  var SCRIPTS_TAKING_A_TIMEFRAME = [
    'STD;24h%Volume', 'STD;Advance%1Decline%1Line', 'STD;Advance%1Decline%1Ratio', 'STD;Bollinger%1Bars',
    'STD;Bull%Bear%Power', 'STD;Correlation_Coeff', 'STD;Ichimoku%1Cloud', 'STD;Moon%1Phases', 'STD;Net%1Volume',
    'STD;Open%Interest', 'STD;Rob%1Booker%1Ghost%1Pivots%1v2', 'STD;Rolling_Period_High_Low', 'STD;UP_DOWN_Volume',
    'STD;Visible%1Average%1Price', 'STD;Whilliams_Fractals'
  ];
  var SCRIPTS_EQUAL_ON_FINER_CANDLES = {
    'STD;Pivot%1Points%1Standard': {dailyDataSetting: 'Use daily-based values', longestDailyInterval: 15},
    'STD;All_Time_High_Low': {dailyDataSetting: 'Include EOD high/low'},
    'STD;Multi-Time%Period%Charts': {},
    'STD;Seasonality': {}
  };
  function timescale(index, zoffset, changes, marks) {
    return {index: index, zoffset: zoffset, changes: changes, marks: marks, index_diff: [], last_session_switches: {}};
  }
  function findPageExport(load, name) {
    var declaration = new RegExp('[{,]' + name + ':\\(\\)=>');
    for (var id in load.m) if (declaration.test(Function.prototype.toString.call(load.m[id]))) return load(id)[name];
  }
  function loadBarTools() {
    if (barTools || !window.webpackChunktradingview) return barTools;
    try {
      var load;
      window.webpackChunktradingview.push([[Symbol()], {}, function (require) { load = require; }]);
      var tools = {newBarBuilder: findPageExport(load, 'newBarBuilder'), SessionInfo: findPageExport(load, 'SessionInfo')};
      if (tools.newBarBuilder && tools.SessionInfo) barTools = tools;
    } catch (e) {}
    return barTools;
  }
  function barBuilder(symbol, resolution) {
    var hours = (symbol.subsessions || []).find(function (subsession) { return subsession.id === symbol.subsession_id; });
    var corrections = symbol.corrections || (hours && hours['session-correction']);
    var session = new barTools.SessionInfo(symbol.timezone, symbol.session, symbol.session_holidays, corrections);
    return barTools.newBarBuilder(resolution, session, session);
  }
  function countFutureBars(finerBuilder, builder, time, finerBars) {
    finerBuilder.moveTo(time * 1000);
    builder.moveTo(time * 1000);
    var finerIndex = finerBuilder.indexOfBar(time * 1000) + finerBars;
    var bars = -builder.indexOfBar(time * 1000);
    while (finerIndex > finerBuilder.indexOfLastBarInSession()) {
      finerIndex -= finerBuilder.indexOfLastBarInSession() + 1;
      bars += builder.indexOfLastBarInSession() + 1;
      finerBuilder.moveNext();
      builder.moveNext();
    }
    return bars + builder.indexOfBar(finerBuilder.startOfBar(finerIndex));
  }
  function barSpans(symbol, resolution) {
    var builder = barBuilder(symbol, resolution);
    var spans = new Map();
    var span = {start: 0, end: 0};
    function findSpan(time) {
      if (span.start <= time && time < span.end) return span;
      builder.moveTo(time * 1000);
      var index = builder.indexOfBar(time * 1000);
      return index < 0 ? {start: time, end: time + 60 * resolution}
        : {start: builder.startOfBar(index) / 1000, end: builder.endOfBar(index) / 1000};
    }
    return function (time) {
      if (!spans.has(time)) spans.set(time, findSpan(time));
      span = spans.get(time);
      return span;
    };
  }
  function lowerBound(sorted, value) {
    var low = 0;
    var high = sorted.length;
    while (low < high) {
      var middle = (low + high) >> 1;
      if (sorted[middle] < value) low = middle + 1;
      else high = middle;
    }
    return low;
  }
  function mergeCandles(candles) {
    var merged = candles[0].slice();
    for (var i = 1; i < candles.length; i++) {
      merged[2] = Math.max(merged[2], candles[i][2]);
      merged[3] = Math.min(merged[3], candles[i][3]);
      merged[4] = candles[i][4];
      if (merged.length > 5) merged[5] += candles[i][5];
    }
    return merged;
  }
  function pageIndicator(id) {
    var charts = (window.TradingViewApi && window.TradingViewApi._chartWidgetCollection.getAll()) || [];
    for (var i = 0; i < charts.length; i++) {
      var source = charts[i].hasModel() && charts[i].model().model().dataSourceForId(id);
      if (source) return source.metaInfo();
    }
    return null;
  }
  function usesOtherIndicator(inputs) {
    return Object.values(inputs).some(function (input) { return /\$\d+$/.test(input && input.t === 'source' ? input.v : input); });
  }
  var scriptsWithTimeframe = {};
  function readJson(response) {
    if (!response.ok) throw new Error('Pine service answered ' + response.status);
    return response.json();
  }
  function timeframeInputs(indicator) {
    return {
      timeframe: indicator.inputs.find(function (input) { return input.isMTFResolution; }),
      gaps: indicator.inputs.find(function (input) { return input.isMTFGaps; })
    };
  }
  function compileWithTimeframe(scriptPath) {
    return fetch(PINE_SERVICE + 'get/' + scriptPath, {credentials: 'omit'}).then(readJson).then(function (script) {
      var form = new FormData();
      form.append('source', script.source.replace(INDICATOR_DECLARATION, TIMEFRAME_ARGUMENTS));
      return fetch(PINE_SERVICE + 'translate_source/2', {method: 'POST', body: form, credentials: 'omit'});
    }).then(readJson).then(function (compiled) {
      var indicator = compiled.result.metaInfo;
      var added = timeframeInputs(indicator);
      var features = indicator.inputs.find(function (input) { return input.id === 'pineFeatures'; });
      var inputs = {text: indicator.defaults.inputs.text, pineFeatures: {v: features.defval, f: true, t: 'text'}};
      inputs[added.timeframe.id] = {v: '', f: true, t: 'resolution'};
      inputs[added.gaps.id] = {v: false, f: true, t: 'bool'};
      return {timeframe: added.timeframe.id, gaps: added.gaps.id, inputs: inputs};
    });
  }
  function scriptWithTimeframe(id, version) {
    var scriptPath = encodeURIComponent(id) + '/' + version;
    var script = scriptsWithTimeframe[scriptPath];
    if (script) return script;
    script = scriptsWithTimeframe[scriptPath] = {compiled: null, whenCompiled: null};
    script.whenCompiled = compileWithTimeframe(scriptPath).then(function (compiled) {
      script.compiled = compiled;
    }, function () {
      delete scriptsWithTimeframe[scriptPath];
    });
    return script;
  }
  function describeScriptWithTimeframe(script) {
    if (!script.compiled) return {kind: 'compiling', script: script};
    return {kind: 'timeframe', timeframe: script.compiled.timeframe, gaps: script.compiled.gaps, followsChart: true, script: script};
  }
  function hasDailyData(study, setting) {
    if (!setting) return true;
    var indicator = pageIndicator(study.id);
    var input = indicator && indicator.inputs.find(function (candidate) { return candidate.name === setting; });
    return !!input && !!study.inputs[input.id].v;
  }
  function isEqualOnFinerCandles(study, series) {
    var rules = SCRIPTS_EQUAL_ON_FINER_CANDLES[study.inputs.pineId];
    var minutes = Number(series.resolution);
    if (minutes > rules.longestDailyInterval && Number(series.finer) <= rules.longestDailyInterval) return false;
    return hasDailyData(study, rules.dailyDataSetting) && Object.values(study.inputs).every(function (input) {
      return !input || input.t !== 'resolution' || !/^\d+S?$/.test(input.v) || Number(input.v) % minutes === 0;
    });
  }
  function describeIndicator(study, series) {
    var name = study.type.split('@')[0];
    var scriptId = study.inputs.pineId;
    if (study.parent !== series.id || usesOtherIndicator(study.inputs)) return {kind: 'refused'};
    if (EVENT_INDICATORS.indexOf(name) >= 0) return {kind: 'events'};
    if (name === 'Volume') return {kind: 'volume'};
    if (name === 'Overlay') return {kind: 'candles'};
    if (name === 'Compare' && study.inputs.source in COMPARE_VALUES) return {kind: 'compare', pick: COMPARE_VALUES[study.inputs.source]};
    if (SCRIPTS_TAKING_A_TIMEFRAME.indexOf(scriptId) >= 0) return describeScriptWithTimeframe(scriptWithTimeframe(scriptId, study.inputs.pineVersion));
    if (scriptId in SCRIPTS_EQUAL_ON_FINER_CANDLES) return {kind: isEqualOnFinerCandles(study, series) ? 'finer' : 'refused'};
    var indicator = name === 'Script' && pageIndicator(study.id);
    var found = indicator ? timeframeInputs(indicator) : {};
    if (!found.timeframe || !found.gaps || !study.inputs[found.timeframe.id]) return {kind: 'refused'};
    return {kind: 'timeframe', timeframe: found.timeframe.id, gaps: found.gaps.id, followsChart: !study.inputs[found.timeframe.id].v};
  }
  function inputsForResolution(study, resolution) {
    var indicator = study.indicator;
    if (indicator.kind !== 'timeframe' || !indicator.followsChart) return study.inputs;
    var inputs = Object.assign({}, study.inputs, indicator.script && indicator.script.compiled.inputs);
    function setValue(id, value) { inputs[id] = Object.assign({}, inputs[id], {v: value}); }
    setValue(indicator.timeframe, resolution);
    setValue(indicator.gaps, false);
    return inputs;
  }
  function serverTurnaround(study) {
    return study.indicator.kind === 'timeframe' && study.indicator.script ? study.turnaround + TIMEFRAME_TURNAROUND : study.turnaround;
  }
  function pageTurnaround(turnaround) {
    return String(turnaround).replace(TIMEFRAME_TURNAROUND, '');
  }
  function isFromUnchangedScript(study, turnaround) {
    return !!study.indicator.script && pageTurnaround(turnaround) === turnaround;
  }
  function createBuiltChart(series, studies, symbolOf) {
    var ratio = Number(series.resolution) / Number(series.finer);
    var spanOf = null;
    var finerSpanOf = null;
    var futureBars = null;
    var futureFinerBars = null;
    var finerTimes, finerMarks, bars, studyBars, pointsets, drawings, starts, positions, firstIndex, marks, lastBarTime, firstFinerIndex, lastFinerIndex, heldTimeframe;
    function reset() {
      finerTimes = {};
      finerMarks = {};
      bars = {};
      studyBars = {};
      pointsets = {};
      drawings = {};
      starts = [];
      positions = {};
      firstIndex = 0;
      marks = [];
      lastBarTime = 0;
      firstFinerIndex = Infinity;
      lastFinerIndex = -Infinity;
      heldTimeframe = null;
    }
    reset();
    function addRow(groups, row, isLive) {
      var time = row.v[0];
      var span = spanOf(time);
      var group = groups[span.start] || (groups[span.start] = {end: span.end, rows: {}});
      group.rows[time] = {v: row.v, isFinal: isLive || finerSpanOf(time).end >= span.end};
      return span.start;
    }
    function rowValues(group) {
      return Object.values(group.rows).map(function (row) { return row.v; });
    }
    function candleAt(start) {
      return mergeCandles(rowValues(bars[start]));
    }
    function timeframeValue(study, groups, start) {
      var last = Object.values(groups[start] ? groups[start].rows : {}).pop();
      if (last && (last.isFinal || !study.indicator.followsChart)) return last.v;
      var next = study.indicator.followsChart && groups[starts[positions[start] - firstIndex + 1]];
      var first = next && Object.values(next.rows)[0];
      return first && !first.isFinal ? first.v : null;
    }
    function volumeValues(study, groups) {
      var order = Object.keys(groups).map(Number);
      var volumes = [];
      var isFirstWhole = order.length > 0 && Number(Object.keys(groups[order[0]].rows)[0]) === order[0];
      function volumeAt(offset) {
        if (volumes[offset] === undefined) volumes[offset] = groupVolume(groups[order[offset]]);
        return volumes[offset];
      }
      return function (start) {
        if (!groups[start] || !bars[start]) return null;
        var candle = candleAt(start);
        var before = starts[positions[start] - firstIndex - 1];
        var reference = study.inputs.col_prev_close && bars[before] ? candleAt(before)[4] : candle[1];
        var end = lowerBound(order, start) + 1;
        var from = end - study.inputs.length;
        var hasAverage = from > 0 || (from === 0 && isFirstWhole);
        var total = 0;
        for (var offset = Math.max(from, 0); offset < end; offset++) total += volumeAt(offset);
        return [start, volumeAt(end - 1), candle[4] < reference ? 1 : 0, hasAverage ? total / study.inputs.length : MISSING_PLOT_VALUE];
      };
    }
    function groupVolume(group) {
      return rowValues(group).reduce(function (sum, values) { return sum + values[1]; }, 0);
    }
    function studyValues(study) {
      var groups = studyBars[study.id] || {};
      var kind = study.indicator.kind;
      if (kind === 'volume') return volumeValues(study, groups);
      return function (start) {
        if (kind === 'timeframe') return timeframeValue(study, groups, start);
        if (!groups[start]) return null;
        var values = rowValues(groups[start]);
        if (kind === 'candles') return mergeCandles(values);
        if (kind === 'compare') return [start, study.indicator.pick(values.map(function (value) { return value[1]; }))];
        return values[values.length - 1];
      };
    }
    function rowAt(start, values) {
      return {i: positions[start], v: [start].concat(values.slice(1))};
    }
    function builtIndex(finerIndex) {
      if (typeof finerIndex !== 'number' || !starts.length) return finerIndex;
      var last = firstIndex + starts.length - 1;
      if (finerIndex > lastFinerIndex) return last + Math.ceil((finerIndex - lastFinerIndex) / ratio);
      if (finerTimes[finerIndex] === undefined) return firstIndex - Math.ceil((firstFinerIndex - finerIndex) / ratio);
      var index = positions[spanOf(finerTimes[finerIndex]).start];
      return index === undefined ? firstIndex - 1 : index;
    }
    function recordTime(index, time) {
      finerTimes[index] = time;
      firstFinerIndex = Math.min(firstFinerIndex, index);
    }
    function buildPointset(pointset) {
      return {plots: pointset.plots.map(function (plot) {
        return {index: plot.index, value: [builtIndex(plot.value[0])].concat(plot.value.slice(1))};
      }), t: pointset.t};
    }
    function recordTimes(scale) {
      if (!scale) return;
      var changes = scale.changes || [];
      changes.forEach(function (time, offset) { recordTime(scale.index + offset, time); });
      var end = scale.index + changes.length - 1;
      if (changes.length && scale.index >= 0) {
        for (var index = end + 1; index <= lastFinerIndex; index++) {
          delete finerTimes[index];
          delete finerMarks[index];
        }
        lastFinerIndex = end;
      }
      (scale.marks || []).forEach(function (mark) { finerMarks[mark[2]] = mark; });
    }
    function updateTimeline() {
      var nextStarts = [];
      var nextMarks = [];
      var weight = 0;
      var current = null;
      Object.keys(finerTimes).map(Number).sort(function (a, b) { return a - b; }).forEach(function (index) {
        var time = finerTimes[index];
        var mark = finerMarks[index] || [0, time];
        var start = spanOf(time).start;
        weight = Math.max(weight, mark[0]);
        if (start === current) return;
        var isWhole = current !== null || time === start;
        current = start;
        if (isWhole) {
          nextStarts.push(start);
          nextMarks.push([weight, mark[1] - time + start]);
        }
        weight = 0;
      });
      var added = Math.max(0, nextStarts.indexOf(starts[0]));
      var kept = 0;
      while (kept < starts.length && starts[kept] === nextStarts[added + kept]) kept++;
      var scales = [];
      var tail = nextStarts.slice(added + kept);
      if (added) scales.push({index: firstIndex - added, changes: nextStarts.slice(0, added)});
      if (tail.length) scales.push({index: firstIndex + kept, changes: tail});
      var previousMarks = marks;
      firstIndex -= added;
      starts = nextStarts;
      positions = {};
      starts.forEach(function (start, offset) { positions[start] = firstIndex + offset; });
      marks = nextMarks.map(function (mark, offset) { return [mark[0], mark[1], firstIndex + offset]; });
      if (!scales.length && JSON.stringify(marks) !== JSON.stringify(previousMarks)) scales.push({index: firstIndex, changes: []});
      return scales;
    }
    function buildScale(scale) {
      return timescale(scale.index, -firstIndex, scale.changes, marks);
    }
    function drawingIndex(finerIndex) {
      if (!starts.length || !(finerIndex > lastFinerIndex)) return builtIndex(finerIndex);
      return firstIndex + starts.length - 1 + countFutureBars(futureFinerBars, futureBars, lastBarTime, finerIndex - lastFinerIndex);
    }
    function builtIndexes(id) {
      return drawings[id] ? drawings[id].finerIndexes.map(drawingIndex) : [];
    }
    function moveDrawings() {
      var moved = {};
      Object.keys(drawings).forEach(function (id) {
        var indexes = builtIndexes(id);
        if (JSON.stringify(indexes) === JSON.stringify(drawings[id].sent)) return;
        drawings[id].sent = indexes;
        moved[id] = {st: [], ns: {d: '{"indexes_replace":true}', indexes: indexes}, t: studies[id].shownTurnaround};
      });
      return moved;
    }
    function buildSourceUpdate(id, source, key, touched, valueAt, turnaround) {
      var rows = [];
      Object.keys(touched).map(Number).sort(function (a, b) { return a - b; }).forEach(function (start) {
        var values = positions[start] === undefined ? null : valueAt(start);
        if (values) rows.push(rowAt(start, values));
      });
      if (!rows.length && !source) return null;
      var nonSeries = (source && source.ns) || {d: '', indexes: 'nochange'};
      var update = {ns: {d: nonSeries.d, indexes: nonSeries.indexes === 'nochange' ? 'nochange' : builtIndexes(id)}, t: turnaround};
      update[key] = rows;
      return update;
    }
    function lastBarStart() {
      return lastBarTime && spanOf(lastBarTime).start;
    }
    function belongsHere(turnaround) {
      return turnaround === series.turnaround || String(turnaround).indexOf(series.turnaround + '_') === 0;
    }
    function prepareSpans() {
      if (SESSION_WITH_MIDDAY_BREAK.test(symbolOf().session) && series.finer > 60) throw new Error('Indicators skip bars around a midday break');
      spanOf = barSpans(symbolOf(), series.resolution);
      finerSpanOf = barSpans(symbolOf(), series.finer);
      futureBars = barBuilder(symbolOf(), series.resolution);
      futureFinerBars = barBuilder(symbolOf(), series.finer);
    }
    function translateData(message) {
      var sources = message.p[1];
      var scale = message.m === 'timescale_update' ? message.p[2] : null;
      if (scale && !scale.changes.length && !scale.marks.length && !(scale.index_diff || []).length) {
        reset();
        return [message];
      }
      if (!spanOf) prepareSpans();
      var touched = {};
      var hasNewTimes = !!scale;
      var openBar = lastBarStart();
      recordTimes(scale);
      for (var id in sources) {
        var source = sources[id];
        if (source.plots) pointsets[id] = {source: source, sent: null};
        else if (!belongsHere(source.t)) continue;
        else if (id === series.id) {
          hasNewTimes = hasNewTimes || (source.s || []).some(isNewTime);
          touched[id] = recordBars(source.s || []);
        }
        else if (studies[id] && studies[id].indicator.kind !== 'refused' && !isFromUnchangedScript(studies[id], source.t)) touched[id] = recordStudy(studies[id], source);
      }
      if (openBar && lastBarStart() > openBar) series.onBarClosed();
      var scales = hasNewTimes ? updateTimeline() : [];
      touchAddedBars(scales, touched);
      var updates = {};
      if (touched[series.id]) {
        var built = buildSourceUpdate(series.id, sources[series.id], 's', touched[series.id], candleAt, series.turnaround);
        if (built) {
          if (touched[series.id][lastBarStart()]) built.lbs = {bar_close_time: bars[lastBarStart()].end};
          updates[series.id] = built;
        }
      }
      for (var studyId in touched) {
        if (studyId === series.id) continue;
        var update = buildSourceUpdate(studyId, sources[studyId], 'st', touched[studyId], studyValues(studies[studyId]), studies[studyId].shownTurnaround);
        if (!update) continue;
        updates[studyId] = update;
        if (drawings[studyId] && update.ns.indexes !== 'nochange') drawings[studyId].sent = update.ns.indexes;
      }
      for (var pointsetId in pointsets) {
        var pointset = buildPointset(pointsets[pointsetId].source);
        var text = JSON.stringify(pointset);
        if (text !== pointsets[pointsetId].sent) updates[pointsetId] = pointset;
        pointsets[pointsetId].sent = text;
      }
      var messages = scales.map(function (change, offset) {
        return {m: 'timescale_update', p: [message.p[0], offset === scales.length - 1 ? updates : {}, buildScale(change)]};
      });
      if (!scales.length && Object.keys(updates).length) messages.push({m: 'du', p: [message.p[0], updates]});
      var moved = hasNewTimes ? moveDrawings() : {};
      if (Object.keys(moved).length) messages.push({m: 'du', p: [message.p[0], moved]});
      if (scales.length && heldTimeframe) messages = messages.concat(translateTimeframe(heldTimeframe));
      return messages;
    }
    function isNewTime(row) {
      return finerTimes[row.i] !== row.v[0];
    }
    function recordBars(rows) {
      var touched = {};
      rows.forEach(function (row) {
        lastFinerIndex = Math.max(lastFinerIndex, row.i);
        recordTime(row.i, row.v[0]);
        lastBarTime = Math.max(lastBarTime, row.v[0]);
        if (finerSpanOf(row.v[0]).end > spanOf(row.v[0]).end) throw new Error('A finer candle crosses the end of a bar');
        touched[addRow(bars, row, true)] = true;
      });
      return touched;
    }
    function recordStudy(study, source) {
      var groups = studyBars[study.id] || (studyBars[study.id] = {});
      var rows = source.st || [];
      var touched = {};
      if (rows.length && study.isRecalculated) {
        study.isRecalculated = false;
        study.liveFrom = lastBarTime;
      }
      study.shownTurnaround = pageTurnaround(source.t);
      if (study.indicator.kind === 'finer' && source.ns && source.ns.indexes !== 'nochange') drawings[study.id] = {finerIndexes: source.ns.indexes, sent: null};
      rows.forEach(function (row) {
        var start = addRow(groups, row, row.v[0] >= study.liveFrom);
        var before = starts[positions[start] - firstIndex - 1];
        touched[start] = true;
        if (before !== undefined && study.indicator.kind === 'timeframe') touched[before] = true;
      });
      return touched;
    }
    function touchBars(touched, id, groups, from, to) {
      var added = touched[id] || {};
      starts.slice(from, to).forEach(function (start) { if (groups[start]) added[start] = true; });
      if (Object.keys(added).length) touched[id] = added;
    }
    function touchAddedBars(scales, touched) {
      scales.forEach(function (change) {
        if (!change.changes.length) return;
        var from = change.index - firstIndex;
        var to = from + change.changes.length;
        touchBars(touched, series.id, bars, from, to);
        Object.keys(studyBars).forEach(function (id) {
          var study = studies[id];
          if (study) touchBars(touched, id, studyBars[id], from, study.indicator.kind === 'volume' ? to + study.inputs.length : to);
        });
      });
    }
    function translateTimeframe(message) {
      var params = message.p.slice();
      if (finerTimes[params[3]] === undefined) {
        heldTimeframe = message;
        return [];
      }
      heldTimeframe = null;
      params[3] = Math.max(firstIndex, builtIndex(params[3]));
      params[4] = Math.max(firstIndex, builtIndex(params[4]));
      return [{m: message.m, p: params}];
    }
    function translateMarks(message) {
      recordTimes({index: message.p[1].index, marks: message.p[1].marks});
      return updateTimeline().map(function (change) { return {m: message.m, p: [message.p[0], buildScale(change)]}; });
    }
    return {
      series: series,
      ratio: ratio,
      translate: function (message) {
        if (message.m === 'timescale_update' || message.m === 'du') return translateData(message);
        if (message.m === 'tickmark_update') return translateMarks(message);
        if (message.m === 'series_timeframe') return translateTimeframe(message);
        var study = studies[message.p[1]];
        if (!study) return [message];
        if (isFromUnchangedScript(study, message.p[2])) return message.m === 'study_loading' ? [message] : [];
        message = {m: message.m, p: message.p.slice()};
        message.p[2] = pageTurnaround(message.p[2]);
        var isQuiet = study.isRefreshing && study.completedTurnaround === message.p[2];
        if (message.m === 'study_loading') {
          study.isRecalculated = true;
          return isQuiet ? [] : [message];
        }
        if (message.m !== 'study_completed') return [message];
        if (study.indicator.kind === 'refused') {
          return [{m: 'study_error', p: [message.p[0], message.p[1], message.p[2], REFUSED_INDICATOR, '']}];
        }
        study.isRefreshing = false;
        study.completedTurnaround = message.p[2];
        return isQuiet ? [] : [message];
      },
      forget: function (id) {
        delete pointsets[id];
        delete studyBars[id];
        delete drawings[id];
      }
    };
  }
  window.hxBuiltChart = {
    createBuiltChart: createBuiltChart,
    describeIndicator: describeIndicator,
    describeScriptWithTimeframe: describeScriptWithTimeframe,
    inputsForResolution: inputsForResolution,
    loadBarTools: loadBarTools,
    serverTurnaround: serverTurnaround,
    timescale: timescale
  };
})();
