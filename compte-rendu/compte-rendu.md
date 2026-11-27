# Compte rendu - TP Android Quiz en images

## Identification

- **Nom / binôme** : *À compléter*
- **Thème choisi** : Formes géométriques (triangle, carré, cercle, étoile, rectangle)
- **Technologies** : Kotlin, interface XML, une seule activité (`MainActivity`)

## Présentation de l'interface et des widgets utilisés

L'interface est définie dans `app/src/main/res/layout/activity_main.xml`. Elle est organisée dans un `LinearLayout` vertical avec un bandeau supérieur fixe et un `ScrollView` pour garantir l'accessibilité sur petits écrans.

| Widget | Rôle | Identifiant |
|---|---|---|
| `TextView` | Titre de l'application | `txt_title` |
| `TextView` | Score visible en haut à droite | `txt_score` |
| `TextView` | Libellé de progression | `txt_progress` |
| `ProgressBar` horizontale | Progression des réponses données (0 à 5) | `progress_quiz` |
| `TextView` | Numéro de question courante | `txt_question_number` |
| `ImageView` | Image associée à la question | `img_question` |
| `TextView` | Texte de la question | `txt_question` |
| `Button` | Choix 1 | `btn_choix1` |
| `Button` | Choix 2 | `btn_choix2` |
| `Button` | Choix 3 | `btn_choix3` |
| `TextView` | Retour bonne/mauvaise réponse | `txt_feedback` |
| `Button` | Question suivante / Voir le résultat | `btn_next` |
| `TextView` | Score final | `txt_result` |
| `Button` | Rejouer | `btn_restart` |

Le thème visuel utilise une palette verte (`colors.xml`, `themes.xml`) pour répondre à la demande "thème verte".

## Structure du tableau des questions et association des images

Le modèle de données est une `data class` Kotlin dans `Question.kt` :

```kotlin
data class Question(
    val text: String,            // texte de la question
    val imageRes: Int,           // R.drawable.*
    val choices: List<String>,   // 3 choix
    val correctIndex: Int,       // 0, 1 ou 2
    val imageDescription: String // accessibilité
)
```

Les 5 questions sont déclarées statiquement dans `MainActivity.kt` dans une `List<Question>`. Chaque question référence une image drawable :

| Question | Image | Bonne réponse | Indice |
|---|---|---:|---:|
| Quelle forme géométrique est représentée par cette image ? | `img_triangle` | Un triangle | 0 |
| Quelle forme possède quatre côtés égaux et quatre angles droits ? | `img_carre` | Un carré | 1 |
| Quelle forme n'a ni sommet ni côté ? | `img_cercle` | Un cercle | 0 |
| Quelle forme possède plusieurs branches pointues ? | `img_etoile` | Une étoile | 2 |
| Quelle forme a quatre angles droits avec deux côtés longs et deux côtés courts ? | `img_rectangle` | Un rectangle | 1 |

La bonne réponse n'est pas toujours placée sur le même bouton.

## Événements, calcul du score et progression

### Événements

Les trois boutons de choix partagent la même logique via `onChoiceSelected(selectedIndex)`. Les boutons `btn_next` et `btn_restart` déclenchent respectivement `goToNextStep()` et `restartQuiz()`.

### Calcul du score

- `score` commence à `0`.
- Lors d'un clic sur un choix, si la réponse est correcte : `score++`.
- Si la réponse est fausse : `score` inchangé.
- La variable `hasAnsweredCurrent` empêche de compter plusieurs fois la même question : si la question a déjà été répondue, la fonction retourne immédiatement.
- Après validation, les trois boutons sont désactivés avec `lockChoices()`.

### Progression

- `answeredCount` compte le nombre de réponses données, justes ou fausses.
- À chaque réponse : `answeredCount++`.
- La `ProgressBar` et le texte de progression affichent `answeredCount/5`.
- La progression mesure donc bien les réponses données, pas les bonnes réponses.

## Navigation et fin de partie

- Après réponse : le bouton affiche `Question suivante`, sauf à la 5e question où il affiche `Voir le résultat`.
- `goToNextStep()` incrémente l'indice ou passe `isFinished = true`.
- `showFinalResult()` masque les choix, affiche le score final dans la même activité, et rend visible le bouton `Rejouer`.
- `restartQuiz()` remet à zéro l'indice, le score, la progression, l'état de réponse et l'état de fin.

## Tests réalisés

| Test | Résultat attendu | Résultat obtenu |
|---|---|---|
| Lancer une nouvelle partie | Q1, 3 choix, score 0/5, progression 0/5 | OK (par code) |
| Donner une bonne réponse | Score +1, progression +1 | OK (par code) |
| Donner une mauvaise réponse | Score inchangé, progression +1 | OK (par code) |
| Appuyer plusieurs fois sur un choix | Aucun point supplémentaire, choix désactivés | OK (`hasAnsweredCurrent` + boutons désactivés) |
| Passer à la question suivante | Image/texte/choix actualisés, score conservé | OK (par code) |
| 5 bonnes réponses | Score final 5/5, progression 5/5 | OK (par code) |
| 5 mauvaises réponses | Score final 0/5, progression 5/5 | OK (par code) |
| Mélange juste/faux | Score = nombre de réponses justes | OK (par code) |
| Rejouer | Retour Q1, score/progression à zéro | OK (par code) |
| Petit écran | Choix accessibles, textes lisibles | OK (`ScrollView`, bandeau fixe) |

> Les tests "par code" doivent être confirmés par exécution sur émulateur/appareil et captures d'écran.

## Difficultés rencontrées et solutions

- **Éviter le double comptage** : un garde `if (hasAnsweredCurrent || isFinished) return` et la désactivation des boutons empêchent plusieurs points sur une même question.
- **Différence score/progression** : deux compteurs distincts (`score` et `answeredCount`) ont été utilisés pour respecter l'énoncé.
- **Lisibilité du feedback** : le message texte indique explicitement "Bonne réponse" ou "Mauvaise réponse..." ; la couleur complète le message mais n'est pas le seul indicateur.
- **Rotation d'écran** : l'état est sauvegardé via `onSaveInstanceState` (amélioration facultative).

## Réponses aux questions du compte rendu

1. **Comment représentez-vous une question et sa bonne réponse ?**  
   Par une `data class Question` contenant le texte, l'identifiant d'image, la liste de 3 choix, l'indice de la bonne réponse (`correctIndex`) et une description d'accessibilité. Les 5 questions sont dans une `List<Question>`.

2. **Comment le clic sur un bouton permet-il de savoir quel choix a été sélectionné ?**  
   Chaque bouton reçoit un listener qui appelle `onChoiceSelected(index)` avec son indice (0, 1 ou 2). L'indice sélectionné est comparé à `question.correctIndex`.

3. **Comment empêchez-vous l'attribution de plusieurs points pour une question ?**  
   `hasAnsweredCurrent` bloque tout traitement après la première réponse, et les trois boutons sont désactivés par `lockChoices()`. Le score n'est incrémenté qu'une fois au premier clic valide.

4. **Quelle différence faites-vous entre le score et la progression ?**  
   Le `score` compte uniquement les bonnes réponses. `answeredCount` compte toutes les réponses données, bonnes ou mauvaises ; c'est lui qui pilote la `ProgressBar`.

5. **Comment détectez-vous la dernière question et affichez-vous le résultat ?**  
   On compare `currentQuestionIndex` à `questions.lastIndex`. Après la 5e réponse, le bouton devient "Voir le résultat" ; le clic met `isFinished = true` et `showFinalResult()` affiche le score final dans la même activité.
