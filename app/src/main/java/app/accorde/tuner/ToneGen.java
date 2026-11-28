package app.accorde.tuner;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/** Note de référence : son pincé riche en harmoniques (audible même sur un haut-parleur de téléphone). */
final class ToneGen {
    private static final int RATE = 48000;
    private AudioTrack track;

    /** Joue la note, renvoie sa durée en ms. */
    synchronized long play(double hz) {
        stop();
        float seconds = 1.8f;
        int n = (int) (RATE * seconds);
        short[] pcm = new short[n];
        double[] amps = {1.0, 0.6, 0.42, 0.3, 0.2, 0.12};
        double norm = 0;
        for (double a : amps) norm += a;
        for (int i = 0; i < n; i++) {
            double t = (double) i / RATE;
            double v = 0;
            for (int h = 0; h < amps.length; h++) {
                double f = hz * (h + 1);
                if (f > RATE / 2.4) break;
                v += amps[h] * Math.sin(2 * Math.PI * f * t) * Math.exp(-t * (1.2 + h * 0.6));
            }
            double attack = Math.min(1.0, t / 0.008);
            double release = Math.min(1.0, (seconds - t) / 0.08);
            pcm[i] = (short) (v / norm * attack * release * 0.8 * Short.MAX_VALUE);
        }
        try {
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(n * 2)
                    .build();
            track.write(pcm, 0, n);
            track.play();
        } catch (Exception e) {
            track = null;
            return 0;
        }
        return (long) (seconds * 1000);
    }

    synchronized void stop() {
        if (track != null) {
            try {
                track.stop();
            } catch (Exception ignored) {
            }
            track.release();
            track = null;
        }
    }
}
