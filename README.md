# Glass Info — a Kiosk Satellite plugin

Calm glass widgets for your [Kiosk Satellite](https://kiosksatellite.com) screensaver, fed live by Home Assistant.

It's what the tablet shows while it's **idle**: a plugin inside the Kiosk Satellite app, not a Home Assistant dashboard. For the dashboard you use when you touch the tablet, see [Wall Panel Kit](https://github.com/davidteles/ha-wall-panel-kit).

- **Day:** glass cards over the photos (or any other screensaver): clock and date, weather with the inside temperature, your next events, and a row of chips for alerts plus up to eight entities of your choice (alarm, car battery, power…).
- **Music:** while the full-screen Now Playing player shows, a big clock and the weather sit either side of the cover, with your alerts in a slim pill at the top.
- **Night:** a **Glass Info** screensaver mode. One glass panel on black with a big clock, the weather, the next events and the alerts. The stock widgets are hidden over it.

![Night panel (sample data)](mockup-black.jpg)

## Requirements

| | Needs | Tested |
|---|---|---|
| Kiosk Satellite | **2026.11.14** or newer (the plugin won't install on older) | 2026.11.23 |
| Android | 7.0 or newer | 16 (Samsung Galaxy Tab A11+, SM-X230) |
| Home Assistant | Connected in Kiosk Satellite; the entities you pick in the settings | 2026.11.2 |

## Install
1. In Kiosk Satellite, open **Plugin Manager > Add repository** and enter `https://github.com/davidteles/ks-glass-info`.
2. Install **Glass Info** and trust it.
3. Fill in the settings (below).
4. For the night look, choose **Glass Info** under **Screensaver > Screensaver mode**, or in one schedule entry.

To use only these widgets, turn off the stock **Widgets** and **At a Glance** in the screensaver settings.

## Settings
| Group | Setting | What it does |
|---|---|---|
| Look | Black / Midnight, accent colour, 24-hour clock | The look of the night panel and the date line |
| Look | Hide the stock widgets | Draws the stock widgets in black while the Glass Info mode shows |
| Home Assistant | Weather entity | Temperature, condition and icon |
| Home Assistant | Inside temperature | Any sensor; its state is shown as "… inside" |
| Home Assistant | Alerts line | A sensor whose state lists alerts separated by ` · `. Each one becomes a chip; start one with `!` (e.g. `!💧 Water leak`) to show it in the serious colour (red). When it is empty, no alert chips show |
| Home Assistant | Language entity | Optional: the words Glass Info draws itself (weather condition, "inside", Today / Tomorrow / All day, the date, chip states). A state starting with `pt` or `Portugu` (e.g. an `input_select` with Português / English) shows Portuguese, anything else English. Empty follows the tablet's language |
| Events | Calendars (a list: up to 4, each with its colour), days ahead, maximum events | Read with `calendar.get_events` every 10 minutes |
| Day widgets | Glass widgets over other screensavers | Turns the day cards on or off |
| Day widgets | Clock and weather beside Now Playing | Shows the clock, weather and alerts around the full-screen Now Playing player |
| Day layout | Show / position of the clock, weather and events cards | Each card on or off, in any corner; cards in the same corner stack. Defaults: clock top left, weather top right, events bottom left |
| Day layout | Alerts style and position | **Chips** (default) or **Info line**: one line of text along the edge, like the iPad Panel's screensaver; bottom or top centre |
| Day look | Size, card darkness, border, corner rounding, glass tint, text colour, font, clock weight | Light / Regular / Bold clock; Kiosk Satellite, System, Condensed, Serif or Monospace font |
| Clock | Card size, date on/off, date format, seconds | Any Android date pattern, e.g. `EEE d MMM` |
| Weather | Card size, icon, condition, inside temperature, icon colour | Each line on or off |
| Events | Card size and width | Colours are set per calendar in the Calendars list |
| Chips | A list of up to 8 entities, each with a name and an icon; size; alert colour | Numbers rounded with their unit, other states translated (a door reads Open / Aberta). While an entity is offline, its chip is left out. A name like `Alarm\|Alarme` shows the English or Portuguese part to match the language |
| Free text | A list of up to 6 cards: any Home Assistant template, position, card or text only, size | Several lines allowed, e.g. `{{ states('sensor.outside_humidity') }} % humidity` |

## Remove it
1. If **Glass Info** is your screensaver mode (or in a schedule entry), pick another mode first.
2. Turn the stock **Widgets** and **At a Glance** back on if you turned them off.
3. In **Plugin Manager**, uninstall **Glass Info**. Nothing is left in Home Assistant: the plugin only reads from it.

## How it works
- **Live values:** one Home Assistant `render_template` subscription returns all of them at once.
- **Events:** fetched every 10 minutes. An event that is over leaves the list by itself, and one that began before today shows when it ends ("Until 11:30").
- **Day cards:** a native overlay that draws only and never takes touches. It hides over the Glass Info mode itself; during full-screen Now Playing, the clock and weather move beside the cover.
- **Night panel:** an HTML screensaver renderer. Its clock and event list run inside the page, so it only republishes when data changes.
- **Kiosk Satellite still controls:** when the screensaver starts, brightness, the schedule, waking and pixel shift.
- **Capabilities:** `screensaver`, `screensaver.mode` (read only, to know which mode shows), `ha`, `host.read` and `overlay`.

## Build
Needs JDK 17+ and an Android SDK with platform 35 and build-tools. The night panel page is tested with Node.js.

```bash
python3 tools/test.py
python3 tools/build.py
```

The ZIP lands in `dist/`. Releases are built by GitHub Actions (`.github/workflows/build.yml`) when a release is published, so Kiosk Satellite can verify them.

## Credits
Built on the official [Kiosk Satellite plugin template](https://github.com/jxlarrea/kiosk-satellite-plugins) (Apache-2.0).
