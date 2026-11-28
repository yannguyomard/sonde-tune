package app.accorde.tuner;

/** Lissage des mesures brutes : filtre médian sur 5 trames, rejet des sauts d'octave isolés. */
final class PitchTracker {
    private static final float MIN_CLARITY = 0.86f;
    private static final float MIN_RMS = 0.0015f;   // ≈ -56 dBFS

    private final float[] hist = new float[5];
    private final float[] sorted = new float[5];
    private int count;
    private int jumps;
    private long lastValid;

    /** Renvoie la fréquence lissée, ou -1 quand il n'y a pas de note tenue. */
    float push(float hz, float clarity, float rms, long now) {
        boolean ok = hz > 0 && clarity >= MIN_CLARITY && rms >= MIN_RMS;
        if (!ok) {
            if (now - lastValid > 180) count = 0;
            return count >= 3 ? median() : -1;
        }
        lastValid = now;
        if (count >= 3) {
            float med = median();
            double semis = Math.abs(12.0 * Math.log(hz / med) / Math.log(2.0));
            if (semis > 0.7) {
                if (++jumps < 3) return med;   // saut isolé : on l'ignore
                count = 0;                     // vrai changement de note
            }
        }
        jumps = 0;
        if (count < hist.length) {
            hist[count++] = hz;
        } else {
            System.arraycopy(hist, 1, hist, 0, hist.length - 1);
            hist[hist.length - 1] = hz;
        }
        return count >= 3 ? median() : -1;
    }

    void reset() {
        count = 0;
        jumps = 0;
    }

    private float median() {
        System.arraycopy(hist, 0, sorted, 0, count);
        java.util.Arrays.sort(sorted, 0, count);
        return sorted[count / 2];
    }
}
