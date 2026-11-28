package app.sonde.tune;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public final class MainActivity extends Activity implements AudioEngine.Listener, Sheets.SettingsHost {
    private static final int REQ_MIC = 1;
    private static final int NONE = Integer.MIN_VALUE;

    private SharedPreferences prefs;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private AudioEngine engine;
    private final ToneGen tone = new ToneGen();
    private final PitchTracker tracker = new PitchTracker();

    private SonarBackground root;
    private Glyphs.Brand brand;
    private TunerView tuner;
    private StringsBar strings;
    private TextView pillInstrument, pillTuning, footer;
    private View pill;

    private int mode;            // 0 = instrument, 1 = chromatique
    private Tunings.Tuning tuning;
    private float a4;
    private int tolerance;

    private int curNote = NONE, curIdx = -1;
    private float ema;
    private long inTuneSince = -1;
    private boolean inTuneFired;
    private long toneUntil;
    private boolean askedOnce;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Ui.init(this);
        prefs = getSharedPreferences("sonde_tune", MODE_PRIVATE);
        a4 = prefs.getFloat("a4", 440f);
        tolerance = prefs.getInt("tol", 3);
        mode = prefs.getInt("mode", 0);
        String lang = Locale.getDefault().getLanguage();
        Notes.localize(lang);
        Notes.latin = prefs.getBoolean("latin", Notes.latinByDefault(lang));
        Notes.flats = prefs.getBoolean("flats", false);
        tuning = Tunings.find(prefs, prefs.getString("tuning", ""));
        if (tuning == null) tuning = Tunings.fallback(prefs);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);

        buildUi();
        applyTuning(tuning, false);
        applyMode();
    }

    // ------------------------------------------------------------------ interface

    private void buildUi() {
        root = new SonarBackground(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        root.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // barre du haut
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(Ui.dp(20), Ui.dp(10), Ui.dp(12), Ui.dp(6));
        brand = new Glyphs.Brand(this);
        top.addView(brand);
        top.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
        // version Play Store : pas de lien de paiement (règles Google), seulement un globe vers le site du projet
        Glyphs.Icon heart = BuildConfig.SUPPORT_LINK
                ? new Glyphs.Icon(this, Glyphs.HEART, Ui.TIP, 22)
                : new Glyphs.Icon(this, Glyphs.GLOBE, Ui.MUTED, 22);
        iconButton(heart, getString(BuildConfig.SUPPORT_LINK ? R.string.support_desc : R.string.web_desc), v -> Sheets.support(this));
        top.addView(heart);
        Glyphs.Icon gear = new Glyphs.Icon(this, Glyphs.SLIDERS, Ui.MUTED, 22);
        iconButton(gear, getString(R.string.settings), v -> Sheets.settings(this, this));
        top.addView(gear);
        col.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // mode
        LinearLayout seg = Ui.seg(this, new String[]{getString(R.string.mode_instrument), getString(R.string.mode_chromatic)}, mode, i -> {
            mode = i;
            prefs.edit().putInt("mode", i).apply();
            applyMode();
        });
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.setMargins(Ui.dp(20), Ui.dp(8), Ui.dp(20), 0);
        col.addView(seg, sp);

        // pastille instrument / accordage
        LinearLayout p = new LinearLayout(this);
        p.setOrientation(LinearLayout.HORIZONTAL);
        p.setGravity(Gravity.CENTER_VERTICAL);
        p.setPadding(Ui.dp(16), Ui.dp(11), Ui.dp(10), Ui.dp(11));
        p.setBackground(Ui.press(Ui.round(Ui.GLASS, Ui.HAIR2, 14, 1), 14));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        pillInstrument = Ui.label(this, "");
        pillTuning = Ui.text(this, "", 16, Ui.TEXT, Ui.sansBold);
        texts.addView(pillInstrument);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tl.topMargin = Ui.dp(5);
        texts.addView(pillTuning, tl);
        p.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        p.addView(new Glyphs.Icon(this, Glyphs.CHEVRON, Ui.MUTED, 22));
        p.setOnClickListener(v -> Sheets.picker(this, prefs, tuning, t -> {
            if (t != null) applyTuning(t, true);
        }));
        pill = p;
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.setMargins(Ui.dp(20), Ui.dp(10), Ui.dp(20), 0);
        col.addView(pill, pp);

        // cadran
        tuner = new TunerView(this);
        tuner.setTolerance(tolerance);
        tuner.tintListener = root::setTint;
        tuner.setOnClickListener(v -> {
            if (tuner.hasMessage() && !hasMic()) askMic(true);
        });
        col.addView(tuner, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        // cordes
        strings = new StringsBar(this);
        strings.setPadding(Ui.dp(16), 0, Ui.dp(16), 0);
        strings.listener = new StringsBar.Listener() {
            @Override
            public void onTap(int i) {
                strings.setLocked(strings.locked() == i ? -1 : i);
                resetReading();
            }

            @Override
            public void onLongPress(int i) {
                playReference(tuning.midi[i]);
            }
        };
        col.addView(strings, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        footer = Ui.text(this, "", 11, Ui.DIM, Ui.mono);
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.08f);
        footer.setPadding(0, Ui.dp(12), 0, Ui.dp(14));
        footer.setOnClickListener(v -> Sheets.settings(this, this));
        col.addView(footer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // bords de l'écran (Android 15 : affichage bord à bord)
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int l, t, r, b;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                l = i.left; t = i.top; r = i.right; b = i.bottom;
            } else {
                l = insets.getSystemWindowInsetLeft(); t = insets.getSystemWindowInsetTop();
                r = insets.getSystemWindowInsetRight(); b = insets.getSystemWindowInsetBottom();
            }
            col.setPadding(l, t, r, b);
            return insets;
        });

        setContentView(root);
    }

    private void iconButton(View icon, String desc, View.OnClickListener l) {
        int p = Ui.dp(9);
        icon.setPadding(p, p, p, p);
        icon.setContentDescription(desc);
        icon.setBackground(Ui.press(Ui.round(0, 0, 12, 0), 12));
        icon.setOnClickListener(l);
    }

    private void applyTuning(Tunings.Tuning t, boolean save) {
        tuning = t;
        if (save) prefs.edit().putString("tuning", t.key()).apply();
        pillInstrument.setText(Tr.cat(this, t.instrument).toUpperCase(Locale.getDefault()) + " · "
                + getResources().getQuantityString(R.plurals.strings_count, t.midi.length, t.midi.length));
        pillTuning.setText(Tr.cat(this, t.name));
        strings.setStrings(t.midi);
        resetReading();
    }

    private void applyMode() {
        boolean inst = mode == 0;
        pill.setVisibility(inst ? View.VISIBLE : View.GONE);
        strings.setVisibility(inst ? View.VISIBLE : View.GONE);
        resetReading();
        updateFooter();
    }

    private void updateFooter() {
        footer.setText(getString(R.string.footer, Notes.name(69).toUpperCase(Locale.getDefault()), a4, tolerance));
    }

    private void resetReading() {
        curNote = NONE;
        curIdx = -1;
        inTuneSince = -1;
        inTuneFired = false;
        tracker.reset();
        if (tuner != null) tuner.clear();
        if (strings != null) strings.setActive(-1);
    }

    private void playReference(int midi) {
        long ms = tone.play(Notes.freq(midi, a4));
        toneUntil = SystemClock.uptimeMillis() + ms + 250;
    }

    // ------------------------------------------------------------------ micro

    private boolean hasMic() {
        return checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    private void askMic(boolean fromTap) {
        if (fromTap && askedOnce && !shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO)) {
            // refus définitif : ouvrir les réglages de l'appli
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
            return;
        }
        askedOnce = true;
        requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasMic()) {
            tuner.setMessage(null);
            startEngine();
        } else {
            tuner.setMessage(getString(R.string.mic_needed));
            if (!askedOnce) askMic(false);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (engine != null) {
            engine.stop();
            engine = null;
        }
        tone.stop();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        if (code == REQ_MIC && hasMic()) {
            tuner.setMessage(null);
            startEngine();
        }
    }

    private void startEngine() {
        if (engine != null) return;
        engine = new AudioEngine(this, this);
        engine.start();
    }

    @Override
    public void onPitch(float hz, float clarity, float rms) {
        ui.post(() -> handlePitch(hz, clarity, rms));
    }

    @Override
    public void onError(int messageRes) {
        ui.post(() -> {
            tuner.setMessage(getString(messageRes));
            engine = null;
        });
    }

    private void handlePitch(float rawHz, float clarity, float rms) {
        if (engine == null) return;
        long now = SystemClock.uptimeMillis();
        if (now < toneUntil) rawHz = -1;
        float hz = tracker.push(rawHz, clarity, rms, now);
        if (hz <= 0) {
            tuner.setSilent();
            inTuneSince = -1;
            return;
        }

        int note, idx = -1;
        double target;
        if (mode == 1) {
            note = (int) Math.round(Notes.midi(hz, a4));
            target = Notes.freq(note, a4);
        } else {
            idx = strings.locked() >= 0 ? strings.locked() : nearestString(hz);
            note = tuning.midi[idx];
            target = Notes.freq(note, a4);
        }
        float cents = (float) (1200.0 * Math.log(hz / target) / Math.log(2.0));

        if (note != curNote || idx != curIdx) {
            curNote = note;
            curIdx = idx;
            ema = cents;
            inTuneSince = -1;
            inTuneFired = false;
            tuner.setInTune(false);
        } else {
            ema += 0.35f * (cents - ema);
        }
        tuner.setReading(note, ema, hz, (float) target);
        strings.setActive(idx);

        float a = Math.abs(ema);
        if (a <= tolerance) {
            if (inTuneSince < 0) inTuneSince = now;
            if (!inTuneFired && now - inTuneSince > 350) {
                inTuneFired = true;
                tuner.setInTune(true);
                brand.ping(Ui.OK);
                tuner.performHapticFeedback(Build.VERSION.SDK_INT >= 30
                        ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
                if (idx >= 0) strings.setTuned(idx);
            }
        } else {
            inTuneSince = -1;
            if (a > tolerance + 2 && inTuneFired) {
                inTuneFired = false;
                tuner.setInTune(false);
            }
        }
    }

    /** Corde la plus proche ; on garde la corde courante tant que l'écart reste nettement plus petit qu'avec une autre. */
    private int nearestString(float hz) {
        int best = 0;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < tuning.midi.length; i++) {
            double d = Math.abs(Math.log(hz / Notes.freq(tuning.midi[i], a4)));
            if (d < bestD - 1e-9) {
                bestD = d;
                best = i;
            }
        }
        if (curIdx >= 0 && curIdx < tuning.midi.length && tuning.midi[curIdx] != tuning.midi[best]) {
            double dc = Math.abs(Math.log(hz / Notes.freq(tuning.midi[curIdx], a4)));
            if (dc - bestD < Math.log(2) / 12 * 0.25) return curIdx; // marge d'un quart de demi-ton
        }
        if (curIdx >= 0 && curIdx < tuning.midi.length && tuning.midi[curIdx] == tuning.midi[best]) return curIdx;
        return best;
    }

    // ------------------------------------------------------------------ réglages

    @Override
    public float a4() {
        return a4;
    }

    @Override
    public void setA4(float hz) {
        a4 = hz;
        prefs.edit().putFloat("a4", hz).apply();
        updateFooter();
        resetReading();
    }

    @Override
    public void setNotation(boolean latin, boolean flats) {
        Notes.latin = latin;
        Notes.flats = flats;
        prefs.edit().putBoolean("latin", latin).putBoolean("flats", flats).apply();
        strings.invalidate();
        tuner.invalidate();
        updateFooter();
    }

    @Override
    public int tolerance() {
        return tolerance;
    }

    @Override
    public void setTolerance(int cents) {
        tolerance = cents;
        prefs.edit().putInt("tol", cents).apply();
        tuner.setTolerance(cents);
        updateFooter();
    }
}
