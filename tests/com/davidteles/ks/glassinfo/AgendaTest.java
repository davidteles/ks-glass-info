package com.davidteles.ks.glassinfo;

import java.util.Locale;
import java.util.TimeZone;

/** Run with java -ea: the words beside each event, on the day cards and beside Now Playing. */
public final class AgendaTest {
    private static void same(String got, String want) { if (!want.equals(got)) throw new AssertionError("\"" + got + "\" instead of \"" + want + "\""); }
    private static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    public static void main(String[] args) {
        Locale.setDefault(Locale.UK);
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Lisbon"));
        long now = 1798365600000L;                         // Sunday 27 December 2026, 10:00
        long minute = 60000L, hour = 60 * minute;

        same(Agenda.when("2026-12-27", "2026-12-28", true, Lang.EN, now), "Today · All day");
        same(Agenda.when("2026-12-27T18:00:00+00:00", "2026-12-27T19:00:00+00:00", true, Lang.EN, now), "Today · 18:00");
        same(Agenda.when("2026-12-28T09:00:00+00:00", "2026-12-28T10:00:00+00:00", true, Lang.EN, now), "Tomorrow · 09:00");
        same(Agenda.when("2026-12-29T20:00:00+00:00", "2026-12-29T22:00:00+00:00", true, Lang.EN, now), "Tue 29 · 20:00");
        same(Agenda.when("2026-12-28", "2026-12-29", true, Lang.PT, now), "Amanhã · Todo o dia");
        // Another time zone is shown in this device's time.
        same(Agenda.when("2026-12-27T19:00:00+01:00", "2026-12-27T20:00:00+01:00", true, Lang.EN, now), "Today · 18:00");

        // It began before today: the start time would look like tonight.
        same(Agenda.when("2026-12-26T22:00:00+00:00", "2026-12-27T11:30:00+00:00", true, Lang.EN, now), "Until 11:30");
        same(Agenda.when("2026-12-26T22:00:00+00:00", "2026-12-27T11:30:00+00:00", true, Lang.PT, now), "Até às 11:30");
        same(Agenda.when("2026-12-25T18:00:00+00:00", "2026-12-29T12:00:00+00:00", true, Lang.EN, now), "Until Tue 29 · 12:00");
        check(Agenda.when("2026-12-25T18:00:00+00:00", "2026-12-29T12:00:00+00:00", true, Lang.PT, now).matches("Até ter\\S* 29 · 12:00"), "until a later day in PT");
        same(Agenda.when("2026-12-24", "2026-12-30", true, Lang.EN, now), "Today · All day");
        same(Agenda.when("2026-12-26T22:00:00+00:00", "", true, Lang.EN, now), "Today");
        // It began earlier today: its start time is right.
        same(Agenda.when("2026-12-27T09:00:00+00:00", "2026-12-27T12:00:00+00:00", true, Lang.EN, now), "Today · 09:00");
        // The clocks go back at 02:00 on 25 October 2026: that day has 25 hours and is still one day.
        same(Agenda.when("2026-10-26T09:00:00+00:00", "2026-10-26T10:00:00+00:00", true, Lang.EN, 1792926000000L), "Tomorrow · 09:00");
        same(Agenda.when("not a date", "", true, Lang.EN, now), "not a date");

        // An event leaves the list when it ends, also between two updates.
        check(!Agenda.over("2026-12-27T10:01:00+00:00", now), "still running");
        check(Agenda.over("2026-12-27T10:00:00+00:00", now), "ends now");
        check(!Agenda.over("2026-12-28", now + 13 * hour + 59 * minute), "all day until midnight");
        check(Agenda.over("2026-12-28", now + 14 * hour), "all day, over at midnight");
        check(!Agenda.over("", now), "no end: it stays");

        // 20:00 in Helsinki is before 19:00 in Lisbon.
        check(Agenda.byStart("2026-12-27T20:00:00+02:00", "2026-12-27T19:00:00+00:00") < 0, "sorted by the moment, not by the text");
        check(Agenda.byStart("2026-12-27", "2026-12-27T00:00:00+00:00") < 0, "all day comes first");
        System.out.println("AgendaTest OK");
    }
}
