# Changelog

All notable changes to this project. Versions follow [semantic versioning](https://semver.org/); each entry links to its full release notes on GitHub, which also say how each change was tested.

## [0.9.4] — 2026-12-27

Events follow the clock, and offline chips are left out ([#23](https://github.com/davidteles/ks-glass-info/pull/23)).

- **Night panel after midnight:** "Tomorrow · 09:00" could stay for an event that is today by then. The list now follows the clock.
- **Finished events** leave by themselves, also while Home Assistant is offline.
- **An event that began before today** shows when it ends ("Until 11:30") instead of its start time, which looked like tonight's.
- **Calendars in different time zones** are sorted by the real moment.
- **Chips:** an offline entity is left out instead of showing "unavailable".
- **Portuguese:** doors, windows and other binary sensors have their own words, such as "Aberta" and "Fechada", instead of "Ligado".
- **Tests:** 4 new tests run the Night panel page with a made-up clock, and new Java tests cover the event and chip words. Not yet tried on a tablet.

_Upgrading:_ install the new version in Kiosk Satellite. No settings change.

## [0.9.3] — 2026-12-09

Better Portuguese for the inside temperature.

- **Portuguese:** the inside temperature now reads "20° no interior" instead of "20° dentro", on the day widgets and the night panel.
- **Tests:** `LangTest` checks the new words; the strip-size test still passes with the longer text.

_Upgrading:_ nothing to change; English setups look the same.

## [0.9.2] — 2026-12-09

The night panel speaks Portuguese too ([#21](https://github.com/davidteles/ks-glass-info/pull/21)).

- **Night panel (Glass Info screensaver mode):** the weather condition, "inside", Today/Tomorrow/All day, "Nothing planned" and the dates now follow the language entity, like the day widgets. 0.9.1 left them in English.
- **Tests:** `LangTest` checks the new words; the night panel was previewed in Portuguese in a browser with sample data. The tablet check is recorded in the release notes.

_Upgrading:_ nothing to change; English setups look the same.

## [0.9.1] — 2026-12-08

0.9.0 would not install: Kiosk Satellite allows at most 50 settings and it had 51.

- **The Language select is gone;** the language entity alone sets the language (Portuguese when its state starts with `pt` or `Portugu`, else English), and with no entity the tablet's language is used.
- **Tests:** `tools/test.py` now fails when the manifest has more than 50 settings.

_Upgrading:_ from 0.8.2, same as 0.9.0 without the Language select.

## [0.9.0] — 2026-12-08

The screensaver speaks Portuguese ([#18](https://github.com/davidteles/ks-glass-info/pull/18)).

- **New Language setting** (Look): Automatic, English or Português. Automatic follows an optional **language entity** (for example an `input_select` with English/Português), then the tablet's language.
- **Translated words:** weather conditions, "inside", Today/Tomorrow/All day, the date, and chip states such as the alarm (Desarmado, Armado (ausente)…).
- **Chip names in both languages:** write `Alarm|Alarme` and the chip shows the name for the current language.
- **Tests:** new `LangTest` runs in `tools/test.py`; CI build green on #18. The tablet check is recorded in the release notes.

_Upgrading:_ nothing changes until you pick a language or a language entity; English setups look the same.

## [0.8.2] — 2026-11-29

Same plugin code, rebuilt.

- **Checklist:** the 0.8.1 rotation check on the tablet is recorded ([#12](https://github.com/davidteles/ks-glass-info/pull/12)).
- **Build:** the release build uses actions/setup-java v6 ([#13](https://github.com/davidteles/ks-glass-info/pull/13)).
- **New `CHANGELOG.md`** with every release so far ([#14](https://github.com/davidteles/ks-glass-info/pull/14)).

## [0.8.1] — 2026-11-19

The weather card fits after rotating to portrait.

- **Columns layout, after rotating the tablet to portrait:** the weather card's temperature ran past its card and off the right edge of the screen.

## [0.8.0] — 2026-11-16

Serious alerts in red.

- Alerts whose text starts with "!" (for example "!💧 Water leak") are drawn in a red tint everywhere alerts appear: day chips (Corners and Columns), beside Now Playing, the info line and the night panel. The "!" is not shown.

## [0.7.0] — 2026-11-16

- New **Day layout style** setting: Corners (default, unchanged) or **Columns** — the photo-screensaver widgets arranged like beside Now Playing: clock + date and every alert on the left; weather, chips and the next events on the right; the middle of the photo stays free.

## [0.6.0] — 2026-11-16

- **Now Playing:** everything that matters beside the cover. Left: big clock + date, then every alert as an amber chip ("+N" when they don't all fit). Right: weather + inside, your chips (alarm, car, power…) and the next events while there is room.
- **Day chips:** when they don't fit one row they wrap onto up to three centred rows (before, an overflowing row started at the left edge and lost the extra chips).

## [0.5.1] — 2026-11-16

- Chips, calendars and free-text cards are lists: up to 8 chips (entity, name, icon), up to 4 calendars (each with its colour), up to 6 free-text cards (template, position, style, size).
- With nothing changed it looks exactly like 0.4.1.

## [0.5.0] — 2026-11-16

- Layout: each card on/off and in any corner, distance from the edge, alerts as chips or one iPad-style info line (bottom or top, left / centre / right).
- Look: overall and per-card size, card darkness, border, corner rounding, glass tint, text colour, font, clock weight.
- Clock: date on/off, date format, seconds. Weather: icon / condition / inside on or off, icon colour. Events: width, colour per calendar.
- Chips: up to 8 entities with names and icons; alert colour.
- Free text: any Home Assistant template as a card or plain text, in any corner.

## [0.4.1] — 2026-11-16

- Now Playing: a big clock and date left of the cover, weather and inside temperature on the right, and the alerts in a slimmer pill at the top.

## [0.4.0] — 2026-11-16

- New: while the full-screen Now Playing player shows, a slim glass strip at the top keeps the time, weather, inside temperature and alerts in view (setting: Info strip above Now Playing).

## [0.3.2] — 2026-11-16

- Fixes the plugin icon size (256×256) so Kiosk Satellite accepts repository installs.

## [0.3.1] — 2026-11-16

- Day: glass widgets over any screensaver (clock and date, weather and inside temperature, next events, alert and entity chips).
- Night: the Glass Info screensaver mode, one glass panel on black, with the stock widgets hidden over it.
- Live data from Home Assistant (one template subscription; calendars every 10 minutes).

[0.9.4]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.9.4
[0.9.3]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.9.3
[0.9.2]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.9.2
[0.9.1]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.9.1
[0.9.0]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.9.0
[0.8.2]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.8.2
[0.8.1]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.8.1
[0.8.0]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.8.0
[0.7.0]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.7.0
[0.6.0]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.6.0
[0.5.1]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.5.1
[0.5.0]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.5.0
[0.4.1]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.4.1
[0.4.0]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.4.0
[0.3.2]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.3.2
[0.3.1]: https://github.com/davidteles/ks-glass-info/releases/tag/v0.3.1
