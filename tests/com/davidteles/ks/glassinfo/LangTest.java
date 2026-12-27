package com.davidteles.ks.glassinfo;

/** Run with java -ea: the screensaver words follow the language setting or the panel-language entity. */
public final class LangTest {
    private static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    public static void main(String[] args) {
        // A fixed setting wins over the entity and the device.
        check(Lang.pick("English", "Português", "pt") == Lang.EN, "English setting");
        check(Lang.pick("Português", "English", "en") == Lang.PT, "Português setting");
        // Automatic follows the entity (an input_select such as Português / English).
        check(Lang.pick("Automatic", "Português", "en") == Lang.PT, "entity Português");
        check(Lang.pick("Automatic", "English", "pt") == Lang.EN, "entity English");
        check(Lang.pick("Automatic", "pt-PT", "en") == Lang.PT, "entity pt-PT");
        // No entity, or an unavailable one: the device language.
        check(Lang.pick("Automatic", "", "pt") == Lang.PT, "device pt");
        check(Lang.pick("Automatic", "unavailable", "en") == Lang.EN, "unavailable entity falls back to the device");
        check(Lang.pick(null, null, null) == Lang.EN, "nothing set = English");

        // The words seen on the tablet on 8 Dec 2026.
        check(Lang.PT.condition("clear-night").equals("Limpo"), "Clear in PT");
        check(Lang.EN.condition("clear-night").equals("Clear"), "Clear in EN");
        check(Lang.EN.condition("rainy").equals("Rainy"), "EN default capitalizes");
        check(Lang.PT.condition("something-new").equals("Something new"), "unknown condition still readable");
        check(Lang.PT.inside("20–23°").equals("20–23° no interior"), "inside in PT");
        check(Lang.EN.inside("21°").equals("21° inside"), "inside in EN");
        check(Lang.PT.today().equals("Hoje") && Lang.PT.allDay().equals("Todo o dia"), "agenda words in PT");
        check(Lang.PT.nothingPlanned().equals("Nada planeado") && Lang.EN.nothingPlanned().equals("Nothing planned"), "empty agenda words");
        check(Lang.PT.tag().equals("pt-PT"), "night panel date language in PT");
        check(Lang.PT.inside("").trim().equals("no interior") && Lang.EN.inside("").trim().equals("inside"), "night panel inside word");
        check(Lang.PT.state("disarmed", "Disarmed", "").equals("Desarmado"), "alarm state in PT");
        check(Lang.EN.state("disarmed", "Disarmed", "").equals("Disarmed"), "alarm state in EN keeps HA's words");
        check(Lang.PT.state("weird", "Weird", "").equals("Weird"), "unknown state keeps HA's words");
        check(Lang.PT.state("on", "On", "").equals("Ligado") && Lang.PT.state("off", "Off", "outlet").equals("Desligado"), "a light or a plug in PT");
        // A binary sensor is on or off, but nobody says a door is on.
        check(Lang.PT.state("on", "Open", "door").equals("Aberta") && Lang.PT.state("off", "Closed", "window").equals("Fechada"), "doors and windows in PT");
        check(Lang.PT.state("off", "Clear", "motion").equals("Limpo"), "motion in PT");
        check(Lang.PT.state("open", "Open", "garage").equals("Aberto"), "a cover keeps its own words");
        check(Lang.EN.state("on", "Open", "door").equals("Open"), "door in EN keeps HA's words");
        // Offline: no words, so the chip is left out instead of showing "unavailable".
        for (Lang l : new Lang[] {Lang.EN, Lang.PT}) for (String raw : new String[] {"unavailable", "unknown"})
            check(l.state(raw, raw, "door").isEmpty(), "offline chip: " + raw);

        // Chip names: "English|Português".
        check(Lang.PT.name("Alarm|Alarme").equals("Alarme"), "PT chip name");
        check(Lang.EN.name("Alarm|Alarme").equals("Alarm"), "EN chip name");
        check(Lang.PT.name("Car").equals("Car"), "a name without | is used in both");
        check(Lang.PT.locale().getLanguage().equals("pt"), "PT dates");
        java.util.Locale was = java.util.Locale.getDefault();
        java.util.Locale.setDefault(new java.util.Locale("pt", "PT"));
        check(Lang.EN.locale().getLanguage().equals("en"), "English on a Portuguese tablet uses English dates");
        java.util.Locale.setDefault(java.util.Locale.GERMANY);
        check(Lang.EN.locale().getLanguage().equals("de"), "English mode keeps a German device's dates");
        java.util.Locale.setDefault(was);
        System.out.println("LangTest OK");
    }
}
