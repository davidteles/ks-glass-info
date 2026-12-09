// SPDX-License-Identifier: Apache-2.0
package com.davidteles.ks.glassinfo;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** The words Glass Info draws itself, in English or European Portuguese. Pure Java, so it is tested without a device. */
final class Lang {
    static final Lang EN = new Lang(false);
    static final Lang PT = new Lang(true);
    private static final Locale PT_PT = new Locale("pt", "PT");

    final boolean pt;
    private Lang(boolean pt) { this.pt = pt; }

    /**
     * setting = the "Language" setting (Automatic, English, Português); entityState = the state of the optional
     * language entity (e.g. an input_select "Português"/"English"); deviceLanguage = Locale.getDefault().getLanguage().
     * A fixed setting wins; Automatic follows the entity when it has a usable state, else the device.
     */
    static Lang pick(String setting, String entityState, String deviceLanguage) {
        if ("English".equals(setting)) return EN;
        if ("Português".equals(setting) || "Portuguese".equals(setting)) return PT;
        String e = entityState == null ? "" : entityState.trim().toLowerCase(Locale.ROOT);
        if (!e.isEmpty() && !e.equals("unknown") && !e.equals("unavailable")) return e.startsWith("pt") || e.startsWith("portugu") ? PT : EN;
        return "pt".equalsIgnoreCase(deviceLanguage) ? PT : EN;
    }

    /** Dates: Portuguese, or the device's own language (English when the device itself is Portuguese). */
    Locale locale() {
        if (pt) return PT_PT;
        Locale d = Locale.getDefault();
        return "pt".equals(d.getLanguage()) ? Locale.US : d;
    }
    String today() { return pt ? "Hoje" : "Today"; }
    String tomorrow() { return pt ? "Amanhã" : "Tomorrow"; }
    String allDay() { return pt ? "Todo o dia" : "All day"; }
    String inside(String value) { return pt ? value + " no interior" : value + " inside"; }
    String nothingPlanned() { return pt ? "Nada planeado" : "Nothing planned"; }
    /** BCP 47 tag for the night panel's JavaScript dates. */
    String tag() { return pt ? "pt-PT" : locale().toLanguageTag(); }

    /** "Alarm|Alarme" = English|Portuguese; a name without "|" is used in both. */
    String name(String name) {
        if (name == null) return "";
        int bar = name.indexOf('|');
        if (bar < 0) return name.trim();
        return (pt ? name.substring(bar + 1) : name.substring(0, bar)).trim();
    }

    private static final Map<String, String> COND_EN = new HashMap<>(), COND_PT = new HashMap<>(), STATE_PT = new HashMap<>();
    static {
        COND_EN.put("partlycloudy", "Partly cloudy"); COND_EN.put("clear-night", "Clear"); COND_EN.put("lightning-rainy", "Thunderstorm");
        COND_EN.put("snowy-rainy", "Sleet"); COND_EN.put("windy-variant", "Windy");
        String[][] pt = {
            {"clear-night", "Limpo"}, {"cloudy", "Nublado"}, {"exceptional", "Excecional"}, {"fog", "Nevoeiro"}, {"hail", "Granizo"},
            {"lightning", "Trovoada"}, {"lightning-rainy", "Trovoada e chuva"}, {"partlycloudy", "Pouco nublado"}, {"pouring", "Chuva forte"},
            {"rainy", "Chuva"}, {"snowy", "Neve"}, {"snowy-rainy", "Água-neve"}, {"sunny", "Sol"}, {"windy", "Vento"}, {"windy-variant", "Vento e nuvens"}};
        for (String[] p : pt) COND_PT.put(p[0], p[1]);
        String[][] st = {
            {"on", "Ligado"}, {"off", "Desligado"}, {"open", "Aberto"}, {"closed", "Fechado"}, {"opening", "A abrir"}, {"closing", "A fechar"},
            {"locked", "Trancado"}, {"unlocked", "Destrancado"}, {"home", "Em casa"}, {"not_home", "Fora"}, {"idle", "Parado"},
            {"playing", "A tocar"}, {"paused", "Em pausa"}, {"disarmed", "Desarmado"}, {"armed_away", "Armado (ausente)"},
            {"armed_home", "Armado (em casa)"}, {"armed_night", "Armado (noite)"}, {"armed_vacation", "Armado (férias)"},
            {"armed_custom_bypass", "Armado"}, {"arming", "A armar"}, {"disarming", "A desarmar"}, {"pending", "Pendente"},
            {"triggered", "Disparado"}, {"charging", "A carregar"}, {"docked", "Na base"}, {"cleaning", "A limpar"}};
        for (String[] p : st) STATE_PT.put(p[0], p[1]);
    }

    /** A weather entity state as words. */
    String condition(String cond) {
        if (cond == null || cond.isEmpty()) return "";
        if (pt && COND_PT.containsKey(cond)) return COND_PT.get(cond);
        if (!pt && COND_EN.containsKey(cond)) return COND_EN.get(cond);
        return Character.toUpperCase(cond.charAt(0)) + cond.substring(1).replace('-', ' ').replace('_', ' ');
    }

    /** A chip value: raw = the entity state, translated = Home Assistant's own words (its server language). */
    String state(String raw, String translated) {
        if (pt && raw != null && STATE_PT.containsKey(raw)) return STATE_PT.get(raw);
        return translated == null ? "" : translated;
    }
}
