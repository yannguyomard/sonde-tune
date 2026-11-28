package app.sonde.tune;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Feuilles du bas, en verre sombre : choix de l'accordage, création, réglages, soutien. */
final class Sheets {
    private Sheets() {}

    private static LinearLayout.LayoutParams mw() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static LinearLayout.LayoutParams mw(int topDp) {
        LinearLayout.LayoutParams p = mw();
        p.topMargin = Ui.dp(topDp);
        return p;
    }

    /** Crée une feuille ; le contenu est placé dans une zone défilante. */
    static Dialog sheet(Activity a, String title, View content, boolean tall) {
        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout panel = new LinearLayout(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Ui.SHEET);
        float r = Ui.dpf(24);
        g.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        g.setStroke(Ui.dp(1), Ui.HAIR2);
        panel.setBackground(g);
        panel.setPadding(Ui.dp(20), Ui.dp(10), Ui.dp(20), Ui.dp(24));

        View grip = new View(a);
        grip.setBackground(Ui.round(Ui.HAIR3, 0, 2, 0));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(Ui.dp(38), Ui.dp(4));
        gp.gravity = Gravity.CENTER_HORIZONTAL;
        panel.addView(grip, gp);

        TextView t = Ui.text(a, title, 18, Ui.TEXT, Ui.sansBold);
        panel.addView(t, mw(16));

        ScrollView sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        sv.addView(content);
        LinearLayout.LayoutParams sp = tall
                ? new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1)
                : mw();
        sp.topMargin = Ui.dp(12);
        panel.addView(sv, sp);

        d.setContentView(panel);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0));
            w.setGravity(Gravity.BOTTOM);
            int h = a.getResources().getDisplayMetrics().heightPixels;
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, tall ? (int) (h * 0.82f) : ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setWindowAnimations(android.R.style.Animation_InputMethod);
            w.setDimAmount(0.65f);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        return d;
    }

    // ------------------------------------------------------------------ choix de l'accordage

    static void picker(Activity a, SharedPreferences prefs, Tunings.Tuning current, Consumer<Tunings.Tuning> onPick) {
        LinearLayout list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        final Dialog[] holder = new Dialog[1];

        for (Map.Entry<String, List<Tunings.Tuning>> e : Tunings.all(prefs).entrySet()) {
            boolean custom = e.getKey().equals(Tunings.CUSTOM);
            if (e.getValue().isEmpty() && !custom) continue;
            list.addView(Ui.label(a, Tr.cat(a, e.getKey())), mw(list.getChildCount() == 0 ? 4 : 22));
            for (Tunings.Tuning t : e.getValue()) {
                boolean sel = current != null && t.key().equals(current.key());
                View row = row(a, Tr.cat(a, t.name), Notes.list(t.midi), sel);
                row.setOnClickListener(v -> {
                    holder[0].dismiss();
                    onPick.accept(t);
                });
                if (t.custom) {
                    row.setOnLongClickListener(v -> {
                        confirm(a, a.getString(R.string.delete_q, t.name), a.getString(R.string.delete), () -> {
                            Tunings.deleteCustom(prefs, t.name);
                            holder[0].dismiss();
                            picker(a, prefs, current, onPick);
                        });
                        return true;
                    });
                }
                list.addView(row, mw(6));
            }
            if (custom) {
                TextView add = Ui.text(a, a.getString(R.string.create_tuning), 14.5f, Ui.ACCENT, Ui.sansBold);
                add.setPadding(Ui.dp(14), Ui.dp(14), Ui.dp(14), Ui.dp(14));
                GradientDrawable dash = Ui.round(0, Ui.alpha(Ui.ACCENT, 0.45f), 12, 1);
                dash.setStroke(Ui.dp(1), Ui.alpha(Ui.ACCENT, 0.45f), Ui.dpf(5), Ui.dpf(4));
                add.setBackground(Ui.press(dash, 12));
                add.setOnClickListener(v -> {
                    holder[0].dismiss();
                    create(a, prefs, onPick);
                });
                list.addView(add, mw(8));
                if (!e.getValue().isEmpty()) {
                    TextView hint = Ui.text(a, a.getString(R.string.long_press_delete), 12, Ui.DIM, Ui.sans);
                    list.addView(hint, mw(8));
                }
            }
        }
        holder[0] = sheet(a, a.getString(R.string.picker_title), list, true);
        holder[0].show();
    }

    private static View row(Activity a, String title, String notes, boolean selected) {
        LinearLayout r = new LinearLayout(a);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(Ui.dp(14), Ui.dp(11), Ui.dp(14), Ui.dp(11));
        r.setBackground(Ui.press(selected
                ? Ui.round(Ui.alpha(Ui.ACCENT, 0.08f), Ui.alpha(Ui.ACCENT, 0.6f), 12, 1.2f)
                : Ui.round(Ui.GLASS, Ui.HAIR, 12, 1), 12));
        TextView t = Ui.text(a, title, 15, selected ? Ui.ACCENT : Ui.TEXT, Ui.sansBold);
        TextView n = Ui.text(a, notes, 12, Ui.MUTED, Ui.mono);
        r.addView(t);
        r.addView(n, mw(5));
        return r;
    }

    // ------------------------------------------------------------------ création

    static void create(Activity a, SharedPreferences prefs, Consumer<Tunings.Tuning> onPick) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);

        box.addView(Ui.label(a, a.getString(R.string.name_label)), mw(4));
        EditText name = field(a, a.getString(R.string.name_hint), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        box.addView(name, mw(8));

        box.addView(Ui.label(a, a.getString(R.string.notes_label)), mw(18));
        EditText notes = field(a, "D2 A2 D3 G3 A3 D4", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        notes.setTypeface(Ui.mono);
        box.addView(notes, mw(8));

        TextView preview = Ui.text(a, a.getString(R.string.notes_help), 12.5f, Ui.DIM, Ui.sans);
        preview.setLineSpacing(0, 1.25f);
        box.addView(preview, mw(10));

        LinearLayout buttons = new LinearLayout(a);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancel = Ui.button(a, a.getString(R.string.cancel), false, 0);
        TextView save = Ui.button(a, a.getString(R.string.save), true, Ui.ACCENT);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        buttons.addView(cancel, bl);
        LinearLayout.LayoutParams br = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        br.leftMargin = Ui.dp(10);
        buttons.addView(save, br);
        box.addView(buttons, mw(22));

        Dialog d = sheet(a, a.getString(R.string.new_tuning), box, false);
        TextWatcher w = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}

            @Override
            public void afterTextChanged(Editable s) {
                String txt = notes.getText().toString().trim();
                if (txt.isEmpty()) {
                    preview.setTextColor(Ui.DIM);
                    preview.setText(R.string.notes_help);
                    return;
                }
                int[] m = Notes.parseList(txt);
                if (m == null) {
                    preview.setTextColor(Ui.DANGER);
                    preview.setText(R.string.notes_bad);
                } else {
                    preview.setTextColor(Ui.OK);
                    preview.setText(a.getResources().getQuantityString(R.plurals.notes_preview, m.length, m.length, Notes.list(m)));
                }
            }
        };
        notes.addTextChangedListener(w);
        cancel.setOnClickListener(v -> d.dismiss());
        save.setOnClickListener(v -> {
            int[] m = Notes.parseList(notes.getText().toString());
            String n = name.getText().toString().trim();
            if (m == null) {
                Toast.makeText(a, R.string.check_notes, Toast.LENGTH_SHORT).show();
                return;
            }
            if (n.isEmpty()) n = a.getString(R.string.custom_default, Notes.list(m));
            Tunings.saveCustom(prefs, n, m);
            d.dismiss();
            onPick.accept(Tunings.find(prefs, Tunings.CUSTOM + "|" + n.replace('|', '/')));
        });
        d.show();
        name.requestFocus();
    }

    private static EditText field(Activity a, String hint, int type) {
        EditText e = new EditText(a);
        e.setHint(hint);
        e.setHintTextColor(Ui.DIM);
        e.setTextColor(Ui.TEXT);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        e.setTypeface(Ui.sans);
        e.setSingleLine(true);
        e.setInputType(type);
        e.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12));
        e.setBackground(Ui.round(Ui.WELL, Ui.HAIR2, 10, 1));
        return e;
    }

    static void confirm(Activity a, String question, String action, Runnable onYes) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.HORIZONTAL);
        TextView no = Ui.button(a, a.getString(R.string.cancel), false, 0);
        TextView yes = Ui.button(a, action, true, Ui.DANGER);
        box.addView(no, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        p.leftMargin = Ui.dp(10);
        box.addView(yes, p);
        Dialog d = sheet(a, question, box, false);
        no.setOnClickListener(v -> d.dismiss());
        yes.setOnClickListener(v -> {
            d.dismiss();
            onYes.run();
        });
        d.show();
    }

    // ------------------------------------------------------------------ réglages

    interface SettingsHost {
        float a4();
        void setA4(float hz);
        void setNotation(boolean latin, boolean flats);
        int tolerance();
        void setTolerance(int cents);
    }

    static void settings(Activity a, SettingsHost host) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);

        // diapason
        box.addView(Ui.label(a, a.getString(R.string.ref_label)), mw(4));
        LinearLayout ref = new LinearLayout(a);
        ref.setOrientation(LinearLayout.HORIZONTAL);
        ref.setGravity(Gravity.CENTER_VERTICAL);
        TextView minus = Ui.button(a, "–", false, 0);
        TextView plus = Ui.button(a, "+", false, 0);
        TextView val = Ui.text(a, "", 22, Ui.TEXT, Ui.mono);
        val.setGravity(Gravity.CENTER);
        Runnable show = () -> val.setText(String.format(Locale.getDefault(), "%.0f Hz", host.a4()));
        show.run();
        minus.setOnClickListener(v -> { host.setA4(Math.max(400, host.a4() - 1)); show.run(); });
        plus.setOnClickListener(v -> { host.setA4(Math.min(480, host.a4() + 1)); show.run(); });
        val.setOnClickListener(v -> { host.setA4(440); show.run(); });
        ref.addView(minus, new LinearLayout.LayoutParams(Ui.dp(56), ViewGroup.LayoutParams.WRAP_CONTENT));
        ref.addView(val, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ref.addView(plus, new LinearLayout.LayoutParams(Ui.dp(56), ViewGroup.LayoutParams.WRAP_CONTENT));
        box.addView(ref, mw(8));
        TextView refHint = Ui.text(a, a.getString(R.string.ref_hint), 12, Ui.DIM, Ui.sans);
        box.addView(refHint, mw(6));

        box.addView(Ui.label(a, a.getString(R.string.notation)), mw(20));
        box.addView(Ui.seg(a, new String[]{"C D E", a.getString(R.string.notation_latin)}, Notes.latin ? 1 : 0,
                i -> host.setNotation(i == 1, Notes.flats)), mw(8));

        box.addView(Ui.label(a, a.getString(R.string.accidentals)), mw(20));
        box.addView(Ui.seg(a, new String[]{a.getString(R.string.sharps), a.getString(R.string.flats)}, Notes.flats ? 1 : 0,
                i -> host.setNotation(Notes.latin, i == 1)), mw(8));

        box.addView(Ui.label(a, a.getString(R.string.tolerance)), mw(20));
        int[] tols = {1, 3, 5};
        int cur = host.tolerance() <= 1 ? 0 : (host.tolerance() <= 3 ? 1 : 2);
        box.addView(Ui.seg(a, new String[]{"± 1 ¢", "± 3 ¢", "± 5 ¢"}, cur,
                i -> host.setTolerance(tols[i])), mw(8));

        box.addView(BuildConfig.SUPPORT_LINK ? supportCard(a) : webCard(a), mw(24));

        TextView about = Ui.text(a, a.getString(R.string.about, BuildConfig.VERSION_NAME), 11.5f, Ui.DIM, Ui.sans);
        about.setLineSpacing(0, 1.3f);
        box.addView(about, mw(16));

        sheet(a, a.getString(R.string.settings), box, false).show();
    }

    // ------------------------------------------------------------------ soutien (facultatif)

    static View supportCard(Activity a) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
        card.setBackground(Ui.round(Ui.alpha(Ui.TIP, 0.06f), Ui.alpha(Ui.TIP, 0.35f), 16, 1));

        LinearLayout head = new LinearLayout(a);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(new Glyphs.Icon(a, Glyphs.HEART, Ui.TIP, 20));
        TextView t = Ui.text(a, a.getString(R.string.support_title), 15.5f, Ui.TEXT, Ui.sansBold);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.leftMargin = Ui.dp(8);
        head.addView(t, tp);
        card.addView(head);

        TextView body = Ui.text(a, a.getString(R.string.support_body), 13, Ui.MUTED, Ui.sans);
        body.setLineSpacing(0, 1.3f);
        card.addView(body, mw(10));

        TextView btn = Ui.button(a, a.getString(R.string.support_button), true, Ui.TIP);
        btn.setTextColor(0xFF2A0418);
        btn.setOnClickListener(v -> openTipeee(a));
        card.addView(btn, mw(14));
        return card;
    }

    static void support(Activity a) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.addView(BuildConfig.SUPPORT_LINK ? supportCard(a) : webCard(a), mw());
        sheet(a, a.getString(R.string.thanks_title), box, false).show();
    }

    /** Version Play Store : renvoi neutre vers le site du projet, sans mention d'argent. */
    static View webCard(Activity a) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
        card.setBackground(Ui.round(Ui.alpha(Ui.ACCENT, 0.05f), Ui.alpha(Ui.ACCENT, 0.32f), 16, 1));

        LinearLayout head = new LinearLayout(a);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(new Glyphs.Icon(a, Glyphs.GLOBE, Ui.ACCENT, 20));
        TextView t = Ui.text(a, a.getString(R.string.web_title), 15.5f, Ui.TEXT, Ui.sansBold);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tp.leftMargin = Ui.dp(8);
        head.addView(t, tp);
        card.addView(head);

        TextView body = Ui.text(a, a.getString(R.string.web_body), 13, Ui.MUTED, Ui.sans);
        body.setLineSpacing(0, 1.3f);
        card.addView(body, mw(10));

        TextView btn = Ui.button(a, a.getString(R.string.web_button), true, Ui.ACCENT);
        btn.setOnClickListener(v -> openUrl(a, Ui.SITE_URL));
        card.addView(btn, mw(14));
        return card;
    }

    static void openTipeee(Activity a) {
        openUrl(a, Ui.TIPEEE_URL);
    }

    static void openUrl(Activity a, String url) {
        try {
            a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(a, url, Toast.LENGTH_LONG).show();
        }
    }
}
