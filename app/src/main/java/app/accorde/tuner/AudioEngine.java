package app.accorde.tuner;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Process;

/** Capture micro sur un fil dédié, analyse par fenêtres glissantes de 4096 échantillons. */
final class AudioEngine implements Runnable {
    interface Listener {
        /** Appelé sur le fil audio. hz &lt;= 0 : pas de hauteur. */
        void onPitch(float hz, float clarity, float rms);

        void onError(String message);
    }

    private static final int WINDOW = 4096;
    private static final int HOP = 1024;

    private final Context context;
    private final Listener listener;
    private volatile boolean running;
    private Thread thread;

    AudioEngine(Context context, Listener listener) {
        this.context = context.getApplicationContext();
        this.listener = listener;
    }

    void start() {
        if (running) return;
        running = true;
        thread = new Thread(this, "accorde-audio");
        thread.start();
    }

    void stop() {
        running = false;
        Thread t = thread;
        thread = null;
        if (t != null) {
            try {
                t.join(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private int source() {
        AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        String unprocessed = am.getProperty(AudioManager.PROPERTY_SUPPORT_AUDIO_SOURCE_UNPROCESSED);
        return "true".equals(unprocessed) ? MediaRecorder.AudioSource.UNPROCESSED
                : MediaRecorder.AudioSource.VOICE_RECOGNITION;
    }

    @SuppressLint("MissingPermission")
    private AudioRecord open(int rate) {
        int min = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_FLOAT);
        if (min <= 0) return null;
        try {
            AudioRecord r = new AudioRecord(source(), rate, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_FLOAT, Math.max(min, WINDOW * 4 * 2));
            if (r.getState() == AudioRecord.STATE_INITIALIZED) return r;
            r.release();
        } catch (Exception ignored) {
        }
        return null;
    }

    @Override
    public void run() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO);
        AudioRecord rec = open(48000);
        if (rec == null) rec = open(44100);
        if (rec == null) {
            running = false;
            listener.onError("Impossible d'ouvrir le micro");
            return;
        }
        PitchDetector det = new PitchDetector(rec.getSampleRate(), WINDOW);
        float[] ring = new float[WINDOW];
        float[] hop = new float[HOP];
        float[] frame = new float[WINDOW];
        int filled = 0;
        try {
            rec.startRecording();
            while (running) {
                int r = rec.read(hop, 0, HOP, AudioRecord.READ_BLOCKING);
                if (r <= 0) {
                    if (r < 0) {
                        listener.onError("Lecture du micro interrompue");
                        break;
                    }
                    continue;
                }
                System.arraycopy(ring, r, ring, 0, WINDOW - r);
                System.arraycopy(hop, 0, ring, WINDOW - r, r);
                filled = Math.min(WINDOW, filled + r);
                if (filled < WINDOW) continue;
                System.arraycopy(ring, 0, frame, 0, WINDOW);
                float hz = det.detect(frame);
                listener.onPitch(hz, det.clarity, det.rms);
            }
        } catch (Exception e) {
            listener.onError("Micro indisponible");
        } finally {
            try {
                rec.stop();
            } catch (Exception ignored) {
            }
            rec.release();
        }
    }
}
