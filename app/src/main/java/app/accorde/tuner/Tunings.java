package app.accorde.tuner;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Catalogue des accordages, plus ceux créés par l'utilisateur. */
final class Tunings {
    private Tunings() {}

    static final String CUSTOM = "Mes accordages";

    static final class Tuning {
        final String instrument;
        final String name;
        final int[] midi;
        final boolean custom;

        Tuning(String instrument, String name, int[] midi, boolean custom) {
            this.instrument = instrument;
            this.name = name;
            this.midi = midi;
            this.custom = custom;
        }

        String key() {
            return instrument + "|" + name;
        }
    }

    // instrument, nom, notes (de la corde la plus grave à la plus aiguë, ou dans l'ordre de jeu pour les accordages réentrants)
    private static final String[][] DATA = {
            {"Guitare", "Standard", "E2 A2 D3 G3 B3 E4"},
            {"Guitare", "Drop D", "D2 A2 D3 G3 B3 E4"},
            {"Guitare", "Demi-ton plus bas", "Eb2 Ab2 Db3 Gb3 Bb3 Eb4"},
            {"Guitare", "Un ton plus bas", "D2 G2 C3 F3 A3 D4"},
            {"Guitare", "Drop C♯", "C#2 G#2 C#3 F#3 A#3 D#4"},
            {"Guitare", "Drop C", "C2 G2 C3 F3 A3 D4"},
            {"Guitare", "Drop B", "B1 F#2 B2 E3 G#3 C#4"},
            {"Guitare", "Drop A", "A1 E2 A2 D3 F#3 B3"},
            {"Guitare", "Double Drop D", "D2 A2 D3 G3 B3 D4"},
            {"Guitare", "DADGAD", "D2 A2 D3 G3 A3 D4"},
            {"Guitare", "Open D", "D2 A2 D3 F#3 A3 D4"},
            {"Guitare", "Open D mineur", "D2 A2 D3 F3 A3 D4"},
            {"Guitare", "Open E", "E2 B2 E3 G#3 B3 E4"},
            {"Guitare", "Open G", "D2 G2 D3 G3 B3 D4"},
            {"Guitare", "Open A", "E2 A2 E3 A3 C#4 E4"},
            {"Guitare", "Open C", "C2 G2 C3 G3 C4 E4"},
            {"Guitare", "C6", "C2 A2 C3 G3 C4 E4"},
            {"Guitare", "Tout en quartes", "E2 A2 D3 G3 C4 F4"},
            {"Guitare", "Nashville", "E3 A3 D4 G4 B3 E4"},
            {"Guitare 7 cordes", "Standard", "B1 E2 A2 D3 G3 B3 E4"},
            {"Guitare 7 cordes", "Drop A", "A1 E2 A2 D3 G3 B3 E4"},
            {"Guitare 7 cordes", "A standard", "A1 D2 G2 C3 F3 A3 D4"},
            {"Guitare 8 cordes", "Standard", "F#1 B1 E2 A2 D3 G3 B3 E4"},
            {"Guitare 8 cordes", "Drop E", "E1 B1 E2 A2 D3 G3 B3 E4"},
            {"Guitare 12 cordes", "Standard", "E2 E3 A2 A3 D3 D4 G3 G4 B3 B3 E4 E4"},
            {"Basse 4 cordes", "Standard", "E1 A1 D2 G2"},
            {"Basse 4 cordes", "Drop D", "D1 A1 D2 G2"},
            {"Basse 4 cordes", "Demi-ton plus bas", "Eb1 Ab1 Db2 Gb2"},
            {"Basse 4 cordes", "Un ton plus bas", "D1 G1 C2 F2"},
            {"Basse 4 cordes", "Drop C", "C1 G1 C2 F2"},
            {"Basse 4 cordes", "BEAD", "B0 E1 A1 D2"},
            {"Basse 4 cordes", "Ténor", "A1 D2 G2 C3"},
            {"Basse 5 cordes", "Standard", "B0 E1 A1 D2 G2"},
            {"Basse 5 cordes", "Drop A", "A0 E1 A1 D2 G2"},
            {"Basse 5 cordes", "Ténor", "E1 A1 D2 G2 C3"},
            {"Basse 6 cordes", "Standard", "B0 E1 A1 D2 G2 C3"},
            {"Ukulélé", "Standard (sol aigu)", "G4 C4 E4 A4"},
            {"Ukulélé", "Sol grave", "G3 C4 E4 A4"},
            {"Ukulélé", "En ré", "A4 D4 F#4 B4"},
            {"Ukulélé", "Baryton", "D3 G3 B3 E4"},
            {"Banjo 5 cordes", "Open G", "G4 D3 G3 B3 D4"},
            {"Banjo 5 cordes", "Double C", "G4 C3 G3 C4 D4"},
            {"Banjo 5 cordes", "Open D", "F#4 D3 F#3 A3 D4"},
            {"Banjo 5 cordes", "Sol modal", "G4 D3 G3 C4 D4"},
            {"Banjo ténor", "Standard", "C3 G3 D4 A4"},
            {"Banjo ténor", "Irlandais", "G2 D3 A3 E4"},
            {"Violon", "Standard", "G3 D4 A4 E5"},
            {"Alto", "Standard", "C3 G3 D4 A4"},
            {"Violoncelle", "Standard", "C2 G2 D3 A3"},
            {"Contrebasse", "Orchestre", "E1 A1 D2 G2"},
            {"Contrebasse", "Solo", "F#1 B1 E2 A2"},
            {"Mandoline", "Standard", "G3 D4 A4 E5"},
            {"Mandole", "Standard", "C3 G3 D4 A4"},
            {"Mandoloncelle", "Standard", "C2 G2 D3 A3"},
            {"Bouzouki", "Irlandais", "G2 D3 A3 D4"},
            {"Bouzouki", "Grec 4 chœurs", "C3 F3 A3 D4"},
            {"Bouzouki", "Grec 3 chœurs", "D3 A3 D4"},
            {"Oud", "Arabe", "C2 F2 A2 D3 G3 C4"},
            {"Luth", "Renaissance (en sol)", "G2 C3 F3 A3 D4 G4"},
            {"Viole de gambe", "Basse", "D2 G2 C3 E3 A3 D4"},
            {"Balalaïka", "Prima", "E4 E4 A4"},
            {"Charango", "Standard", "G4 C5 E5 A4 E5"},
            {"Cavaquinho", "Standard", "D4 G4 B4 D5"},
            {"Cuatro", "Vénézuélien", "A3 D4 F#4 B3"},
            {"Dobro", "Open G", "G2 B2 D3 G3 B3 D4"},
            {"Lap steel", "C6", "C3 E3 G3 A3 C4 E4"},
            {"Erhu", "Standard", "D4 A4"},
    };

    private static final String PREF_CUSTOM = "custom_tunings";

    /** Catalogue groupé par instrument, dans l'ordre d'affichage. Les accordages perso viennent en dernier. */
    static LinkedHashMap<String, List<Tuning>> all(SharedPreferences prefs) {
        LinkedHashMap<String, List<Tuning>> map = new LinkedHashMap<>();
        for (String[] d : DATA) {
            int[] m = Notes.parseList(d[2]);
            if (m == null) continue;
            List<Tuning> l = map.get(d[0]);
            if (l == null) {
                l = new ArrayList<>();
                map.put(d[0], l);
            }
            l.add(new Tuning(d[0], d[1], m, false));
        }
        map.put(CUSTOM, custom(prefs));
        return map;
    }

    static List<Tuning> custom(SharedPreferences prefs) {
        List<Tuning> out = new ArrayList<>();
        String raw = prefs.getString(PREF_CUSTOM, "");
        for (String line : raw.split("\n")) {
            int bar = line.indexOf('|');
            if (bar <= 0) continue;
            int[] m = Notes.parseList(line.substring(bar + 1));
            if (m != null) out.add(new Tuning(CUSTOM, line.substring(0, bar), m, true));
        }
        return out;
    }

    static void saveCustom(SharedPreferences prefs, String name, int[] midi) {
        List<Tuning> list = custom(prefs);
        StringBuilder sb = new StringBuilder();
        String clean = name.replace('|', '/').replace('\n', ' ').trim();
        for (Tuning t : list) {
            if (t.name.equals(clean)) continue; // remplacé
            append(sb, t.name, t.midi);
        }
        append(sb, clean, midi);
        prefs.edit().putString(PREF_CUSTOM, sb.toString()).apply();
    }

    static void deleteCustom(SharedPreferences prefs, String name) {
        StringBuilder sb = new StringBuilder();
        for (Tuning t : custom(prefs)) {
            if (!t.name.equals(name)) append(sb, t.name, t.midi);
        }
        prefs.edit().putString(PREF_CUSTOM, sb.toString()).apply();
    }

    private static void append(StringBuilder sb, String name, int[] midi) {
        if (sb.length() > 0) sb.append('\n');
        sb.append(name).append('|');
        // toujours en notation anglaise avec dièses pour la sauvegarde
        String[] en = {"C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"};
        for (int i = 0; i < midi.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(en[Notes.pitchClass(midi[i])]).append(Notes.octave(midi[i]));
        }
    }

    static Tuning find(SharedPreferences prefs, String key) {
        for (Map.Entry<String, List<Tuning>> e : all(prefs).entrySet()) {
            for (Tuning t : e.getValue()) if (t.key().equals(key)) return t;
        }
        return null;
    }

    static Tuning fallback(SharedPreferences prefs) {
        return all(prefs).get("Guitare").get(0);
    }
}
