<p align="center">
  <img src="store/presentation-1024x500.png" alt="SONDe Tune, accordeur gratuit pour Android" width="720">
</p>

<p align="center">
  <a href="https://fr.tipeee.com/yanng"><img src="https://img.shields.io/badge/%E2%9D%A4%20Soutenir%20sur-Tipeee-FF6FB8?style=for-the-badge&labelColor=0A0E15" alt="Soutenir sur Tipeee"></a>
  <a href="https://github.com/yannguyomard/sonde-tune/releases/latest"><img src="https://img.shields.io/badge/T%C3%A9l%C3%A9charger-APK-3FF0CF?style=for-the-badge&labelColor=0A0E15" alt="Télécharger l'APK"></a>
  <a href="https://yannguyomard.github.io/sonde-tune/"><img src="https://img.shields.io/badge/Site-SONDe%20Tune-E9EEF6?style=for-the-badge&labelColor=0A0E15" alt="Site de SONDe Tune"></a>
</p>

# SONDe Tune

Accordeur d'instruments pour Android, dans le style « sonar noir » de SONDe. **Totalement gratuit**, sans
publicité, sans abonnement et sans pistage : l'appli n'a même pas accès à Internet.

## ❤️ Soutenir le projet

SONDe Tune est développé sur mon temps libre et restera gratuit, toutes fonctions comprises.
S'il vous rend service, vous pouvez participer **sur [Tipeee](https://fr.tipeee.com/yanng)**, du montant de
votre choix. C'est entièrement facultatif, et ça m'aide vraiment à continuer. Merci !

**→ [fr.tipeee.com/yanng](https://fr.tipeee.com/yanng)**

## Installer

- **APK direct** : téléchargez `SONDe-Tune-x.y.apk` dans la [dernière version](https://github.com/yannguyomard/sonde-tune/releases/latest),
  ouvrez-le sur le téléphone et autorisez l'installation si Android le demande. Android 8 ou plus.
- **Google Play** : bientôt.

## Fonctions

- Détection de hauteur McLeod (MPM, autocorrélation par FFT), précise à moins d'un cent de 31 Hz à 2,6 kHz.
- Mode **Instrument** (corde détectée automatiquement, ou verrouillée d'une touche) et mode **Chromatique**.
- 67 accordages : guitare 6/7/8/12 cordes (Standard, Drop D/C/B/A, DADGAD, Open D/E/G/A/C…), basse 4/5/6,
  ukulélé, banjo, violon, alto, violoncelle, contrebasse, mandoline, bouzouki, oud, luth, charango…
- **Accordages perso** : nom + notes (« D2 A2 D3 G3 A3 D4 », notation anglaise ou latine), appui long pour supprimer.
- Appui long sur une corde : joue la note de référence.
- Diapason réglable (400–480 Hz), notation C D E ou Do Ré Mi, dièses ou bémols, tolérance ± 1/3/5 cents.
- Retour haptique et onde verte quand la corde est juste ; les cordes accordées sont marquées.
- 8 langues : anglais (par défaut), français, espagnol, allemand, italien, portugais, russe, japonais.

---

## Développement

### Variantes

| Variante | Usage | Lien externe dans l'appli | Commande |
|---|---|---|---|
| `direct` | APK à partager soi-même | carte « Soutenir » vers Tipeee | `gradlew --offline assembleDirectRelease` |
| `play` | Google Play (AAB) | globe « SONDe Tune sur le web » vers le site, sans mention d'argent | `gradlew --offline bundlePlayRelease` |

Google Play refuse les liens vers un paiement externe destiné au développeur : la variante `play` renvoie
seulement vers le [site du projet](https://yannguyomard.github.io/sonde-tune/), qui présente Tipeee.

Sorties : `app/build/outputs/apk/direct/release/app-direct-release.apk` et
`app/build/outputs/bundle/playRelease/app-play-release.aab`.

Adresses dans `app/src/main/java/app/sonde/tune/Ui.java` : `TIPEEE_URL` (garder l'adresse `fr.` :
www.tipeee.com/yanng redirige vers la version anglaise) et `SITE_URL`.

### Build

Outils réutilisés depuis LANa (`D:\Project-Lana\.outils-android`) : JDK 21, SDK Android, Gradle 9.8.2.

```
set JAVA_HOME=D:\Project-Lana\.outils-android\jdk21
gradlew --offline assembleDirectRelease bundlePlayRelease
```

### Traductions

Les textes viennent de `i18n/gen.py`, qui génère `res/values-*/strings.xml` et `Tr.java` :
modifier le script puis le relancer (`python i18n/gen.py .`).

### Signature

Les builds release sont signés avec la clé d'importation Play Store `keystore/accorde-upload.jks`,
décrite par `keystore/keystore.properties` (mots de passe compris). Ce dossier est **exclu de Git** :
à sauvegarder hors du PC. Sans lui, le build retombe sur la clé de debug (installable, pas publiable).

### Site et Play Store

- Site (GitHub Pages, dossier `docs/`) : https://yannguyomard.github.io/sonde-tune/
- Politique de confidentialité : https://yannguyomard.github.io/sonde-tune/confidentialite.html
- Fiche Play Store, questionnaires et visuels : [`store/`](store/fiche-play-store.md)

Polices : Space Grotesk et JetBrains Mono (licence OFL), converties depuis SONDe.
