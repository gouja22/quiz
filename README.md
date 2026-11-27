# Quiz en images - TP Android

Application Android de quiz en images, réalisée en **Kotlin** avec une interface **XML** (sans Jetpack Compose). Thème : **formes géométriques** (vert).

## Fonctionnalités

- 1 activité unique : `MainActivity`
- 5 questions statiques définies dans le code Kotlin
- 1 image par question dans `res/drawable`
- 3 boutons de choix par question
- Score affiché en haut à droite (`0/5` à `5/5`)
- Barre de progression basée sur le nombre de réponses données (`0/5` à `5/5`)
- Validation immédiate d'une réponse : le score augmente seulement si la réponse est juste
- Choix désactivés après réponse (pas de double comptage)
- Bouton **Question suivante** / **Voir le résultat**
- Écran final avec score dans la même activité et bouton **Rejouer**
- Sauvegarde d'état lors de la rotation (`onSaveInstanceState`)

## Structure du projet

```text
quiz/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/example/quizimages/
│   │   │   ├── MainActivity.kt      # Logique du quiz
│   │   │   └── Question.kt          # Modèle de données
│   │   └── res/
│   │       ├── drawable/            # Images des questions + icône
│   │       ├── layout/activity_main.xml
│   │       └── values/              # strings, colors, themes
│   └── build.gradle.kts
├── captures/                        # Captures d'écran demandées
├── compte-rendu/                    # Compte rendu du TP
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Ouvrir et lancer l'application

### Prérequis

- **Android Studio** (récent, avec SDK Android installé)
- JDK 11+ (Android Studio inclut un JDK)
- SDK Android correspondant au projet (compileSdk 37.1 / target 36, minSdk 24)

### Lancement

1. Cloner le dépôt :
   ```bash
   git clone <URL_DU_DEPOT>
   ```
2. Ouvrir Android Studio > **Open** > sélectionner le dossier `quiz`.
3. Laisser Gradle synchroniser le projet.
4. Lancer sur un émulateur ou un appareil physique avec **Run > Run 'app'**.

### Ligne de commande (optionnel)

```bash
# Windows
.\gradlew.bat assembleDebug

# Linux/macOS
./gradlew assembleDebug
```

L'APK debug sera généré dans `app/build/outputs/apk/debug/`.



## Compte rendu

Le compte rendu est dans [`compte-rendu/compte-rendu.md`](compte-rendu/compte-rendu.md) (exportable en PDF/Word).
