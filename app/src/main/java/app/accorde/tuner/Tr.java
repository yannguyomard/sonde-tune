package app.accorde.tuner;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;

/** Noms affichés des instruments et accordages. Les ids internes restent en français (clés des réglages). */
// Généré par i18n/gen.py : modifier le script, pas ce fichier.
final class Tr {
    private Tr() {}

    private static final Map<String, Integer> CAT = new HashMap<>();
    static {
        CAT.put("Guitare", R.string.cat_guitare);
        CAT.put("Guitare 7 cordes", R.string.cat_guitare_7_cordes);
        CAT.put("Guitare 8 cordes", R.string.cat_guitare_8_cordes);
        CAT.put("Guitare 12 cordes", R.string.cat_guitare_12_cordes);
        CAT.put("Basse 4 cordes", R.string.cat_basse_4_cordes);
        CAT.put("Basse 5 cordes", R.string.cat_basse_5_cordes);
        CAT.put("Basse 6 cordes", R.string.cat_basse_6_cordes);
        CAT.put("Ukulélé", R.string.cat_ukulele);
        CAT.put("Banjo 5 cordes", R.string.cat_banjo_5_cordes);
        CAT.put("Banjo ténor", R.string.cat_banjo_tenor);
        CAT.put("Violon", R.string.cat_violon);
        CAT.put("Alto", R.string.cat_alto);
        CAT.put("Violoncelle", R.string.cat_violoncelle);
        CAT.put("Contrebasse", R.string.cat_contrebasse);
        CAT.put("Viole de gambe", R.string.cat_viole_de_gambe);
        CAT.put("Mandoline", R.string.cat_mandoline);
        CAT.put("Mandole", R.string.cat_mandole);
        CAT.put("Mandoloncelle", R.string.cat_mandoloncelle);
        CAT.put("Bouzouki", R.string.cat_bouzouki);
        CAT.put("Oud", R.string.cat_oud);
        CAT.put("Luth", R.string.cat_luth);
        CAT.put("Charango", R.string.cat_charango);
        CAT.put("Cavaquinho", R.string.cat_cavaquinho);
        CAT.put("Cuatro", R.string.cat_cuatro);
        CAT.put("Balalaïka", R.string.cat_balalaika);
        CAT.put("Erhu", R.string.cat_erhu);
        CAT.put("Dobro", R.string.cat_dobro);
        CAT.put("Lap steel", R.string.cat_lap_steel);
        CAT.put("Mes accordages", R.string.cat_mes_accordages);
        CAT.put("Standard", R.string.cat_standard);
        CAT.put("Demi-ton plus bas", R.string.cat_demi_ton_plus_bas);
        CAT.put("Un ton plus bas", R.string.cat_un_ton_plus_bas);
        CAT.put("Open D mineur", R.string.cat_open_d_mineur);
        CAT.put("Tout en quartes", R.string.cat_tout_en_quartes);
        CAT.put("Ténor", R.string.cat_tenor);
        CAT.put("Sol grave", R.string.cat_sol_grave);
        CAT.put("En ré", R.string.cat_en_re);
        CAT.put("Baryton", R.string.cat_baryton);
        CAT.put("Standard (sol aigu)", R.string.cat_standard_sol_aigu);
        CAT.put("Sol modal", R.string.cat_sol_modal);
        CAT.put("Irlandais", R.string.cat_irlandais);
        CAT.put("Orchestre", R.string.cat_orchestre);
        CAT.put("Grec 4 chœurs", R.string.cat_grec_4_churs);
        CAT.put("Grec 3 chœurs", R.string.cat_grec_3_churs);
        CAT.put("Arabe", R.string.cat_arabe);
        CAT.put("Renaissance (en sol)", R.string.cat_renaissance_en_sol);
        CAT.put("Basse", R.string.cat_basse);
        CAT.put("Vénézuélien", R.string.cat_venezuelien);
    }

    /** Nom traduit, ou le nom tel quel s'il est universel (Drop D, DADGAD…) ou créé par l'utilisateur. */
    static String cat(Context c, String id) {
        Integer r = CAT.get(id);
        return r != null ? c.getString(r) : id;
    }
}
