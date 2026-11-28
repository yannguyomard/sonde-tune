package app.accorde.tuner;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Noms de notes, conversions MIDI / fréquence, lecture d'une note écrite (« E2 », « F#3 », « Sol2 »). */
final class Notes {
    private Notes() {}

    private static final String[] EN_SHARP = {"C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B"};
    private static final String[] EN_FLAT = {"C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B"};
    private static final String[] LA_SHARP_FR = {"Do", "Do♯", "Ré", "Ré♯", "Mi", "Fa", "Fa♯", "Sol", "Sol♯", "La", "La♯", "Si"};
    private static final String[] LA_FLAT_FR = {"Do", "Ré♭", "Ré", "Mi♭", "Mi", "Fa", "Sol♭", "Sol", "La♭", "La", "Si♭", "Si"};
    private static String[] LA_SHARP = LA_SHARP_FR, LA_FLAT = LA_FLAT_FR;

    /** « Ré » s'écrit sans accent hors du français et du portugais (Re en espagnol, italien…). */
    static void localize(String lang) {
        boolean accent = lang.equals("fr") || lang.equals("pt");
        LA_SHARP = accent ? LA_SHARP_FR : noAccent(LA_SHARP_FR);
        LA_FLAT = accent ? LA_FLAT_FR : noAccent(LA_FLAT_FR);
    }

    private static String[] noAccent(String[] t) {
        String[] o = new String[t.length];
        for (int i = 0; i < t.length; i++) o[i] = t[i].replace("Ré", "Re");
        return o;
    }

    /** Langues où la notation Do Ré Mi est la plus courante. */
    static boolean latinByDefault(String lang) {
        return lang.equals("fr") || lang.equals("es") || lang.equals("it") || lang.equals("pt");
    }

    /** Notation latine (Do Ré Mi) plutôt qu'anglaise (C D E). */
    static boolean latin = false;
    /** Bémols plutôt que dièses. */
    static boolean flats = false;

    static double freq(double midi, double a4) {
        return a4 * Math.pow(2.0, (midi - 69.0) / 12.0);
    }

    static double midi(double hz, double a4) {
        return 69.0 + 12.0 * Math.log(hz / a4) / Math.log(2.0);
    }

    static int pitchClass(int midi) {
        return ((midi % 12) + 12) % 12;
    }

    static int octave(int midi) {
        return Math.floorDiv(midi, 12) - 1;
    }

    /** Nom sans octave, avec altération (« F♯ », « Sol♭ »). */
    static String name(int midi) {
        String[] t = latin ? (flats ? LA_FLAT : LA_SHARP) : (flats ? EN_FLAT : EN_SHARP);
        return t[pitchClass(midi)];
    }

    /** Partie lettre seule (« F », « Sol »). */
    static String letter(int midi) {
        String n = name(midi);
        return hasAccidental(n) ? n.substring(0, n.length() - 1) : n;
    }

    /** « ♯ », « ♭ » ou chaîne vide. */
    static String accidental(int midi) {
        String n = name(midi);
        return hasAccidental(n) ? n.substring(n.length() - 1) : "";
    }

    static String full(int midi) {
        return name(midi) + octave(midi);
    }

    static String list(int[] midis) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < midis.length; i++) {
            if (i > 0) sb.append("  ");
            sb.append(full(midis[i]));
        }
        return sb.toString();
    }

    private static boolean hasAccidental(String n) {
        char c = n.charAt(n.length() - 1);
        return c == '♯' || c == '♭';
    }

    private static final Pattern NOTE = Pattern.compile(
            "^(do|ré|re|mi|fa|sol|la|si|[a-g])([#♯b♭]?)(-?\\d)$", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /** Lit une note écrite, renvoie le numéro MIDI ou Integer.MIN_VALUE. */
    static int parse(String s) {
        Matcher m = NOTE.matcher(s.trim());
        if (!m.matches()) return Integer.MIN_VALUE;
        String l = m.group(1).toLowerCase(Locale.ROOT);
        int pc;
        switch (l) {
            case "c": case "do": pc = 0; break;
            case "d": case "ré": case "re": pc = 2; break;
            case "e": case "mi": pc = 4; break;
            case "f": case "fa": pc = 5; break;
            case "g": case "sol": pc = 7; break;
            case "a": case "la": pc = 9; break;
            case "b": case "si": pc = 11; break;
            default: return Integer.MIN_VALUE;
        }
        String acc = m.group(2);
        if (acc.equals("#") || acc.equals("♯")) pc += 1;
        else if (acc.equalsIgnoreCase("b") || acc.equals("♭")) pc -= 1;
        int oct = Integer.parseInt(m.group(3));
        return (oct + 1) * 12 + pc;
    }

    /** Lit une liste « D2 A2 D3 G3 A3 D4 » (espaces, virgules ou tirets). Renvoie null si une note est invalide. */
    static int[] parseList(String s) {
        String[] parts = s.trim().split("[\\s,;]+");
        if (parts.length == 0 || parts[0].isEmpty()) return null;
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            int m = parse(parts[i]);
            if (m == Integer.MIN_VALUE || m < 12 || m > 120) return null;
            out[i] = m;
        }
        return out;
    }
}
