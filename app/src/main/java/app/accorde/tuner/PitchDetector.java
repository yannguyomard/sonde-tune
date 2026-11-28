package app.accorde.tuner;

/**
 * Détection de hauteur par la méthode de McLeod (MPM) : fonction de différence carrée normalisée (NSDF),
 * autocorrélation calculée par FFT. Fiable du si grave de la basse 5 cordes (≈ 27 Hz) jusqu'à ≈ 4 kHz.
 */
final class PitchDetector {
    private static final double K = 0.93;      // seuil relatif de choix du pic (McLeod)
    private static final double MIN_HZ = 25.0;
    private static final double MAX_HZ = 4200.0;

    private final int n;
    private final int fftN;
    private final float sampleRate;
    private final double[] re, im, buf, nsdf, cos, sin;
    private final int[] peaks;

    /** Clarté du dernier résultat (0..1) : proche de 1 pour un son bien périodique. */
    float clarity;
    /** Niveau efficace de la dernière trame (0..1). */
    float rms;

    PitchDetector(float sampleRate, int windowSize) {
        this.sampleRate = sampleRate;
        this.n = windowSize;
        int f = 1;
        while (f < 2 * windowSize) f <<= 1;
        this.fftN = f;
        re = new double[fftN];
        im = new double[fftN];
        buf = new double[n];
        nsdf = new double[n / 2 + 2];
        peaks = new int[n / 2];
        cos = new double[fftN / 2];
        sin = new double[fftN / 2];
        for (int i = 0; i < fftN / 2; i++) {
            cos[i] = Math.cos(2 * Math.PI * i / fftN);
            sin[i] = Math.sin(2 * Math.PI * i / fftN);
        }
    }

    /** Renvoie la fréquence fondamentale en Hz, ou -1 si aucune hauteur nette. */
    float detect(float[] x) {
        double mean = 0;
        for (int i = 0; i < n; i++) mean += x[i];
        mean /= n;
        double sum2 = 0;
        for (int i = 0; i < n; i++) {
            double v = x[i] - mean;
            buf[i] = v;
            re[i] = v;
            im[i] = 0;
            sum2 += v * v;
        }
        for (int i = n; i < fftN; i++) {
            re[i] = 0;
            im[i] = 0;
        }
        rms = (float) Math.sqrt(sum2 / n);
        clarity = 0;
        if (sum2 <= 1e-12) return -1;

        // autocorrélation r(τ) = IFFT(|FFT(x)|²)
        fft(re, im, false);
        for (int k = 0; k < fftN; k++) {
            re[k] = re[k] * re[k] + im[k] * im[k];
            im[k] = 0;
        }
        fft(re, im, true);

        int tauMax = Math.min(n / 2, (int) (sampleRate / MIN_HZ));
        int tauMin = Math.max(2, (int) (sampleRate / MAX_HZ));

        double m = 2 * sum2;
        for (int tau = 0; tau <= tauMax + 1 && tau < nsdf.length; tau++) {
            if (tau > 0) {
                double a = buf[tau - 1], b = buf[n - tau];
                m -= a * a + b * b;
            }
            nsdf[tau] = m > 1e-12 ? 2.0 * (re[tau] / fftN) / m : 0;
        }

        // pics clés : un maximum par zone positive, après le premier passage par zéro
        int count = 0;
        int tau = 1;
        while (tau < tauMax && nsdf[tau] > 0) tau++;          // sortir du lobe autour de τ = 0
        while (tau < tauMax && nsdf[tau] <= 0) tau++;
        while (tau < tauMax) {
            int best = tau;
            while (tau < tauMax && nsdf[tau] > 0) {
                if (nsdf[tau] > nsdf[best]) best = tau;
                tau++;
            }
            if (best >= tauMin && count < peaks.length) peaks[count++] = best;
            while (tau < tauMax && nsdf[tau] <= 0) tau++;
        }
        if (count == 0) return -1;

        double nmax = 0;
        for (int i = 0; i < count; i++) nmax = Math.max(nmax, nsdf[peaks[i]]);
        double thr = K * nmax;
        int t = peaks[0];
        for (int i = 0; i < count; i++) {
            if (nsdf[peaks[i]] >= thr) {
                t = peaks[i];
                break;
            }
        }

        // interpolation parabolique
        double a = nsdf[t - 1], b = nsdf[t], c = nsdf[t + 1];
        double denom = a - 2 * b + c;
        double shift = 0, value = b;
        if (Math.abs(denom) > 1e-12) {
            shift = 0.5 * (a - c) / denom;
            if (shift > 1 || shift < -1) shift = 0;
            value = b - 0.25 * (a - c) * shift;
        }
        clarity = (float) Math.min(1.0, value);
        double period = t + shift;

        // notes aiguës : période courte, l'interpolation manque de précision.
        // On mesure plutôt la position du M-ième pic (≈ M périodes) et on divise par M.
        if (period < 100) {
            int mult = (int) (Math.min(tauMax - 2, 240) / period);
            if (mult >= 2) {
                double expect = mult * period;
                int best = -1;
                for (int i = 0; i < count; i++) {
                    if (Math.abs(peaks[i] - expect) < period * 0.3
                            && (best < 0 || Math.abs(peaks[i] - expect) < Math.abs(peaks[best] - expect))) best = i;
                }
                if (best >= 0) {
                    int p = peaks[best];
                    double pa = nsdf[p - 1], pb = nsdf[p], pc = nsdf[p + 1];
                    double pd = pa - 2 * pb + pc;
                    double ps = Math.abs(pd) > 1e-12 ? 0.5 * (pa - pc) / pd : 0;
                    if (ps > 1 || ps < -1) ps = 0;
                    if (pb > 0.5 * value) period = (p + ps) / mult;
                }
            }
        }
        return (float) (sampleRate / period);
    }

    private void fft(double[] re, double[] im, boolean inverse) {
        int size = fftN;
        for (int i = 1, j = 0; i < size; i++) {
            int bit = size >> 1;
            for (; (j & bit) != 0; bit >>= 1) j ^= bit;
            j ^= bit;
            if (i < j) {
                double tr = re[i]; re[i] = re[j]; re[j] = tr;
                double ti = im[i]; im[i] = im[j]; im[j] = ti;
            }
        }
        for (int len = 2; len <= size; len <<= 1) {
            int half = len >> 1;
            int step = size / len;
            for (int i = 0; i < size; i += len) {
                for (int k = 0; k < half; k++) {
                    double wr = cos[k * step];
                    double wi = inverse ? sin[k * step] : -sin[k * step];
                    int p = i + k, q = p + half;
                    double xr = re[q] * wr - im[q] * wi;
                    double xi = re[q] * wi + im[q] * wr;
                    re[q] = re[p] - xr;
                    im[q] = im[p] - xi;
                    re[p] += xr;
                    im[p] += xi;
                }
            }
        }
    }
}
