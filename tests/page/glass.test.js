// The night panel's page (assets/glass/glass.js) in a made-up browser with a made-up clock.
// Run with: node --test tests/page/glass.test.js
'use strict';
process.env.TZ = 'Europe/Lisbon';
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const SCRIPT = fs.readFileSync(path.join(__dirname, '../../assets/glass/glass.js'), 'utf8');

class Element {
  constructor() { this.children = []; this.style = {}; this.text = ''; this.className = ''; this.innerHTML = ''; this.classList = { add() {} }; }
  appendChild(child) { this.children.push(child); return child; }
  set textContent(value) { this.text = String(value); this.children = []; }
  get textContent() { return this.text + this.children.map((c) => c.textContent).join(''); }
}

/** Opens the page at this local time. later(iso) moves the clock on, running the page's timers. */
function open(now, events, words = {}) {
  let clock = new Date(now).getTime();
  let timer = null;
  class FakeDate extends Date {
    constructor(...args) { if (args.length) super(...args); else super(clock); }
    static now() { return clock; }
  }
  const byId = {};
  const document = {
    getElementById: (id) => (byId[id] ||= new Element()),
    createElement: () => new Element(),
    body: new Element(),
    documentElement: { style: { setProperty() {} } },
  };
  const options = { h24: true, words: JSON.stringify({ lang: 'en-GB', ...words }), data: JSON.stringify({ live: {}, events }) };
  vm.runInNewContext(SCRIPT, {
    document, Date: FakeDate, navigator: { language: 'en' }, decodeURIComponent,
    location: { hash: '#' + encodeURIComponent(JSON.stringify(options)), protocol: 'https:', search: '' },
    setTimeout: (fn, ms) => { timer = { fn, at: clock + ms }; },
  });
  return {
    lines: () => byId.events.children.map((li) => li.textContent),
    later(iso) {
      const end = new Date(iso).getTime();
      // One tick a minute is enough: the page asks for one every second.
      while (timer && timer.at <= end) { clock = Math.max(timer.at, Math.min(end, clock + 60000)); const t = timer; timer = null; t.fn(); }
      clock = end;
    },
  };
}

test('today, tomorrow and later', () => {
  const page = open('2026-12-27T10:00:00', [
    { s: '2026-12-27', e: '2026-12-28', m: 'Birthday' },
    { s: '2026-12-27T18:00:00+00:00', e: '2026-12-27T19:00:00+00:00', m: 'Swimming' },
    { s: '2026-12-28T09:00:00+00:00', e: '2026-12-28T10:00:00+00:00', m: 'Dentist' },
    { s: '2026-12-29T20:00:00+00:00', e: '2026-12-29T22:00:00+00:00', m: 'Dinner' },
  ]);
  assert.deepEqual(page.lines(), ['Today · All dayBirthday', 'Today · 18:00Swimming', 'Tomorrow · 09:00Dentist', 'Tue 29 · 20:00Dinner']);
});

test('after midnight, tomorrow becomes today without new data', () => {
  const page = open('2026-12-27T23:50:00', [{ s: '2026-12-28T09:00:00+00:00', e: '2026-12-28T10:00:00+00:00', m: 'Dentist' }]);
  assert.deepEqual(page.lines(), ['Tomorrow · 09:00Dentist']);
  page.later('2026-12-28T00:02:00');
  assert.deepEqual(page.lines(), ['Today · 09:00Dentist']);
});

test('an event that is over leaves the panel', () => {
  const page = open('2026-12-27T17:30:00', [
    { s: '2026-12-27T17:00:00+00:00', e: '2026-12-27T18:00:00+00:00', m: 'Swimming' },
    { s: '2026-12-27', e: '2026-12-28', m: 'Birthday' },
  ]);
  assert.equal(page.lines().length, 2);
  page.later('2026-12-27T18:02:00');
  assert.deepEqual(page.lines(), ['Today · All dayBirthday']);
  page.later('2026-12-28T00:02:00');
  assert.deepEqual(page.lines(), ['Nothing planned']);
});

test('an event that began before today says when it ends, not a start time that looks like today', () => {
  const events = [
    { s: '2026-12-26T22:00:00+00:00', e: '2026-12-27T11:30:00+00:00', m: 'Night shift' },
    { s: '2026-12-25T18:00:00+00:00', e: '2026-12-29T12:00:00+00:00', m: 'Trip' },
    { s: '2026-12-24', e: '2026-12-30', m: 'Holidays' },
  ];
  assert.deepEqual(open('2026-12-27T10:00:00', events).lines(), ['Until 11:30Night shift', 'Until Tue 29 · 12:00Trip', 'Today · All dayHolidays']);
  const pt = { lang: 'pt-PT', today: 'Hoje', allDay: 'Todo o dia', until: 'Até às', untilDay: 'Até' };
  assert.equal(open('2026-12-27T10:00:00', events, pt).lines()[0], 'Até às 11:30Night shift');
  assert.match(open('2026-12-27T10:00:00', events, pt).lines()[1], /^Até ter\S* 29 · 12:00Trip$/);
});
