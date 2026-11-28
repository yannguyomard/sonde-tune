# ACCORDe

Accordeur d'instruments pour Android, dans le style « sonar noir » de SONDe. Totalement gratuit,
sans publicité ni pistage ; participation facultative sur Tipeee.

## Fonctions

- Détection de hauteur McLeod (MPM, autocorrélation par FFT), précise à moins d'un cent de 31 Hz à 2,6 kHz.
- Mode **Instrument** (corde détectée automatiquement, ou verrouillée d'une touche) et mode **Chromatique**.
- 67 accordages : guitare 6/7/8/12 cordes (Standard, Drop D/C/B/A, DADGAD, Open D/E/G/A/C…), basse 4/5/6,
  ukulélé, banjo, violon, alto, violoncelle, contrebasse, mandoline, bouzouki, oud, luth, charango…
- **Accordages perso** : nom + notes (« D2 A2 D3 G3 A3 D4 », notation anglaise ou latine), appui long pour supprimer.
- Appui long sur une corde : joue la note de référence.
- Diapason réglable (400–480 Hz), notation C D E ou Do Ré Mi, dièses ou bémols, tolérance ± 1/3/5 cents.
- Retour haptique et onde verte quand la corde est juste ; les cordes accordées sont marquées.
- Aucune permission réseau : le son du micro reste sur le téléphone.
- 8 langues : anglais (par défaut), français, espagnol, allemand, italien, portugais, russe, japonais.
  Les textes viennent de `i18n/gen.py`, qui génère `res/values-*/strings.xml` et `Tr.java` :
  modifier le script puis le relancer (`python i18n/gen.py .`).

## Tipeee

Page : https://fr.tipeee.com/yanng (`TIPEEE_URL` dans `app/src/main/java/app/accorde/tuner/Ui.java`).
Garder l'adresse fr : www.tipeee.com/yanng redirige vers la version anglaise.

Le lien n'existe que dans la variante **direct**. La variante **play** n'a pas de carte « Soutenir » :
Google Play refuse les liens vers un paiement externe destiné au développeur.

## Variantes

| Variante | Usage | Tipeee | Commande |
|---|---|---|---|
| `direct` | APK à partager soi-même | oui | `gradlew --offline assembleDirectRelease` |
| `play` | Google Play (AAB) | non | `gradlew --offline bundlePlayRelease` |

Sorties : `app/build/outputs/apk/direct/release/app-direct-release.apk` et
`app/build/outputs/bundle/playRelease/app-play-release.aab`.

## Build

Outils réutilisés depuis LANa (`D:\Project-Lana\.outils-android`) : JDK 21, SDK Android, Gradle 9.8.2.

```
set JAVA_HOME=D:\Project-Lana\.outils-android\jdk21
gradlew --offline assembleDirectRelease bundlePlayRelease
```

## Signature

Les builds release sont signés avec la clé d'importation Play Store `keystore/accorde-upload.jks`,
décrite par `keystore/keystore.properties` (mots de passe compris). Ce dossier est **exclu de Git** :
à sauvegarder hors du PC. Sans lui, le build retombe sur la clé de debug (installable, pas publiable).

## Play Store

Textes de la fiche, questionnaires et visuels : [`store/`](store/fiche-play-store.md).
Politique de confidentialité : [`docs/index.html`](docs/index.html), publiée sur
https://ianneobot-cyber.github.io/accorde/.

Polices : Space Grotesk et JetBrains Mono (licence OFL), converties depuis SONDe.
