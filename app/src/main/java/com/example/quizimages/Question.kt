package com.example.quizimages

/**
 * Représente une question du quiz.
 *
 * @property text Texte de la question affichée à l'utilisateur.
 * @property imageRes Identifiant de l'image dans res/drawable.
 * @property choices Les trois réponses proposées.
 * @property correctIndex Indice (0, 1 ou 2) de la bonne réponse dans [choices].
 * @property imageDescription Description utilisée pour l'accessibilité.
 */
data class Question(
    val text: String,
    val imageRes: Int,
    val choices: List<String>,
    val correctIndex: Int,
    val imageDescription: String
)
