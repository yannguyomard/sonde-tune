# Fiche Google Play : SONDe Tune

Tout ce qu'il faut coller dans la Play Console. Les limites de caractères sont celles de Google.

## Fichiers à envoyer

| Élément | Fichier |
|---|---|
| App bundle | `app/build/outputs/bundle/playRelease/app-play-release.aab` (voir README pour le recompiler) |
| Icône 512 × 512 | `store/icone-512.png` |
| Image de présentation 1024 × 500 | `store/presentation-1024x500.png` |
| Captures d'écran téléphone (2 à 8) | `store/captures/capture-N-legende.png` (1080 × 1920, avec légende) ou `capture-N.png` (1080 × 2160, recadrage simple). Recréées par `python store/captures.py <projet> store/captures <captures…>` |

Les visuels se régénèrent avec `python store/generer-visuels.py <dossier du projet>`.

## Fiche principale

**Nom de l'application** (30 max)
```
SONDe Tune – Accordeur
```

**Description courte** (80 max)
```
Accordeur gratuit et précis : guitare, basse, ukulélé, violon, 67 accordages
```

**Description complète** (4000 max)
```
SONDe Tune est un accordeur précis, élégant et entièrement gratuit. Pas de publicité, pas d'abonnement, pas de fonction payante, et aucune connexion à Internet.

PRÉCIS AU CENT
Un algorithme de détection de hauteur de niveau professionnel (méthode de McLeod) suit votre note en temps réel avec une précision inférieure au cent, du si grave de la basse 5 cordes jusqu'aux notes les plus aiguës du violon.

67 ACCORDAGES INTÉGRÉS
• Guitare 6, 7, 8 et 12 cordes : Standard, Drop D, Drop C, DADGAD, Open D, Open G, Open E…
• Basse 4, 5 et 6 cordes
• Ukulélé (sol aigu ou grave, baryton), banjo 5 cordes et ténor
• Violon, alto, violoncelle, contrebasse, viole de gambe
• Mandoline, mandole, bouzouki, oud, luth, charango, cavaquinho, cuatro, balalaïka, erhu, dobro, lap steel…

VOS PROPRES ACCORDAGES
Créez un accordage en tapant simplement ses notes, en notation anglaise (E A D G B E) ou latine (Mi La Ré Sol Si Mi).

PENSÉ POUR LES MUSICIENS
• Mode Instrument : la corde jouée est reconnue automatiquement, ou verrouillez-la d'une touche
• Mode Chromatique pour toutes les notes
• Appui long sur une corde pour entendre la note de référence
• Vibration et onde verte quand la corde est juste ; les cordes accordées sont cochées
• Diapason réglable de 400 à 480 Hz (La 440, 442, 432…)
• Notation C D E ou Do Ré Mi, dièses ou bémols, tolérance ± 1, 3 ou 5 cents

RESPECT DE LA VIE PRIVÉE
Le son du micro est analysé sur votre téléphone, puis oublié. Il n'est jamais enregistré ni envoyé : l'application ne demande même pas l'accès à Internet.
```

## Classement et coordonnées

- **Catégorie** : Musique et audio
- **Type** : Application, gratuite
- **Tags** : Accordeur, Musique
- **Adresse e-mail de contact** : obligatoire et publique dans la fiche ; mets l'adresse que tu veux voir affichée.
- **Site web** : https://yannguyomard.github.io/sonde-tune/
- **Règles de confidentialité** : https://yannguyomard.github.io/sonde-tune/confidentialite.html

## Contenu de l'application (questionnaires de la Console)

**Accès à l'application** : aucune restriction, toutes les fonctions sont accessibles sans compte.

**Annonces** : non, l'application ne contient pas de publicité.

**Classification du contenu (IARC)** : catégorie « Utilitaire, productivité, communication ou autre ». Répondre non à toutes les questions (violence, sexe, langage, drogues, jeux d'argent, échanges entre utilisateurs, partage de position, achats). Résultat attendu : PEGI 3 / Tout public.

**Public cible** : 13 ans et plus est le choix le plus simple. Inclure les moins de 13 ans fait entrer l'appli dans le programme Familles, avec des règles en plus (c'est faisable, l'appli ne collecte rien, mais ça rallonge la validation).

**Sécurité des données** :
- L'application collecte-t-elle ou partage-t-elle des données utilisateur ? **Non**.
- Raison : l'audio du micro est traité uniquement sur l'appareil, de façon éphémère, et jamais transmis ; Google ne considère pas cela comme une « collecte ».
- Les données sont-elles chiffrées en transit ? Sans objet (aucune transmission).
- Suppression des données : sans objet.

**Application d'actualités / santé / gouvernementale / services financiers** : non.

**Autorisations sensibles** : seule `RECORD_AUDIO` est utilisée, pour la fonction principale (accorder). Aucune déclaration spéciale n'est demandée pour cette permission.

## Points d'attention

- **Signature** : active la *signature d'application par Google Play* (proposée par défaut). Le fichier `keystore/accorde-upload.jks` sert alors de **clé d'importation**. Sauvegarde-le avec `keystore/keystore.properties` en lieu sûr (clé USB, gestionnaire de mots de passe) : sans eux, tu ne pourras plus envoyer de mise à jour sans passer par une réinitialisation auprès de Google.
- **Nouveau compte personnel** : Google impose un test fermé avec au moins 12 testeurs pendant 14 jours avant de pouvoir publier en production.
- **Pas de lien Tipeee** dans la version Play (règles de paiement Google). Elle a seulement un globe « SONDe Tune sur le web » vers le site du projet, qui présente Tipeee. Si Google refuse quand même ce lien, il suffit de le retirer de la variante `play`. L'APK « direct » garde Tipeee.
- **Mises à jour** : augmenter `versionCode` dans `app/build.gradle` à chaque envoi.
