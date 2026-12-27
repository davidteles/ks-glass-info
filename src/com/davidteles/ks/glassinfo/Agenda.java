// SPDX-License-Identifier: Apache-2.0
package com.davidteles.ks.glassinfo;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * When an event is, in words. Pure Java, so it is tested without a device.
 * The night panel's page follows the same rules in assets/glass/glass.js: change both together.
 */
final class Agenda {
    private Agenda() {}

    private static boolean dateOnly(String iso) { return iso.length() == 10; }

    /** "2026-12-27" is midnight on this device; anything else carries its own time zone. */
    private static Date parse(String iso) throws ParseException {
        return new SimpleDateFormat(dateOnly(iso) ? "yyyy-MM-dd" : "yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso);
    }

    /** Orders by the moment events start: two calendars can use different time zones. */
    static int byStart(String a, String b) {
        try {
            int moment = parse(a).compareTo(parse(b));
            return moment != 0 ? moment : a.compareTo(b);
        } catch (ParseException error) {
            return a.compareTo(b);
        }
    }

    /** True once an event has ended. The list is up to 10 minutes old, or older while Home Assistant is offline. */
    static boolean over(String end, long now) {
        try { return parse(end).getTime() <= now; } catch (ParseException error) { return false; }
    }

    /** "Today · 18:00", "Tomorrow · All day", "Tue 29 · 20:00", or "Until 11:30" for one that began before today. */
    static String when(String start, String end, boolean h24, Lang lang, long now) {
        try {
            Date from = parse(start);
            int days = daysFromToday(from, now);
            if (dateOnly(start)) return dayText(from, days, lang) + " · " + lang.allDay();
            if (days < 0) return until(end, h24, lang, now);
            return dayText(from, days, lang) + " · " + time(from, h24, lang);
        } catch (ParseException error) {
            return start;
        }
    }

    /** An event that is already running: its start time would look like a time today. */
    private static String until(String end, boolean h24, Lang lang, long now) {
        try {
            Date to = parse(end);
            String time = time(to, h24, lang);
            return daysFromToday(to, now) <= 0 ? lang.until(time) : lang.untilDay(weekday(to, lang) + " · " + time);
        } catch (ParseException error) {
            return lang.today();
        }
    }

    private static String dayText(Date d, int days, Lang lang) {
        return days <= 0 ? lang.today() : days == 1 ? lang.tomorrow() : weekday(d, lang);
    }

    private static String weekday(Date d, Lang lang) { return new SimpleDateFormat("EEE d", lang.locale()).format(d); }

    private static String time(Date d, boolean h24, Lang lang) { return new SimpleDateFormat(h24 ? "HH:mm" : "h:mm a", lang.locale()).format(d); }

    private static int daysFromToday(Date d, long now) {
        return (int) Math.round((midnight(d) - midnight(new Date(now))) / 86400000.0);
    }

    private static long midnight(Date d) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
