package com.example.quizimages

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * Activité unique du quiz. Elle affiche les questions, gère les réponses,
 * met à jour le score/progression et affiche le résultat final.
 */
class MainActivity : AppCompatActivity() {

    // --- Données du quiz : exactement 5 questions statiques ---
    private val questions = listOf(
        Question(
            text = "Quelle forme géométrique est représentée par cette image ?",
            imageRes = R.drawable.img_triangle,
            choices = listOf("Un triangle", "Un carré", "Un cercle"),
            correctIndex = 0,
            imageDescription = "Forme verte à trois côtés sur fond clair"
        ),
        Question(
            text = "Quelle forme possède quatre côtés égaux et quatre angles droits ?",
            imageRes = R.drawable.img_carre,
            choices = listOf("Un rectangle", "Un carré", "Un triangle"),
            correctIndex = 1,
            imageDescription = "Forme verte à quatre côtés égaux"
        ),
        Question(
            text = "Quelle forme n'a ni sommet ni côté ?",
            imageRes = R.drawable.img_cercle,
            choices = listOf("Un cercle", "Une étoile", "Un rectangle"),
            correctIndex = 0,
            imageDescription = "Forme verte ronde sur fond clair"
        ),
        Question(
            text = "Quelle forme possède plusieurs branches pointues ?",
            imageRes = R.drawable.img_etoile,
            choices = listOf("Un carré", "Un cercle", "Une étoile"),
            correctIndex = 2,
            imageDescription = "Forme verte en étoile à cinq branches"
        ),
        Question(
            text = "Quelle forme a quatre angles droits avec deux côtés longs et deux côtés courts ?",
            imageRes = R.drawable.img_rectangle,
            choices = listOf("Un triangle", "Un rectangle", "Une étoile"),
            correctIndex = 1,
            imageDescription = "Forme verte rectangulaire plus large que haute"
        )
    )

    // --- État du jeu ---
    private var currentQuestionIndex = 0
    private var score = 0
    private var answeredCount = 0 // nombre de réponses données, pilote la progression
    private var hasAnsweredCurrent = false
    private var isFinished = false

    // --- Références aux vues ---
    private lateinit var txtScore: TextView
    private lateinit var txtProgress: TextView
    private lateinit var progressQuiz: ProgressBar
    private lateinit var txtQuestionNumber: TextView
    private lateinit var imgQuestion: ImageView
    private lateinit var txtQuestion: TextView
    private lateinit var txtFeedback: TextView
    private lateinit var txtResult: TextView
    private lateinit var btnChoix1: Button
    private lateinit var btnChoix2: Button
    private lateinit var btnChoix3: Button
    private lateinit var btnNext: Button
    private lateinit var btnRestart: Button
    private lateinit var choiceButtons: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        restoreState(savedInstanceState)
        setupListeners()
        render()
    }

    /** Récupère les vues du layout XML. */
    private fun bindViews() {
        txtScore = findViewById(R.id.txt_score)
        txtProgress = findViewById(R.id.txt_progress)
        progressQuiz = findViewById(R.id.progress_quiz)
        txtQuestionNumber = findViewById(R.id.txt_question_number)
        imgQuestion = findViewById(R.id.img_question)
        txtQuestion = findViewById(R.id.txt_question)
        txtFeedback = findViewById(R.id.txt_feedback)
        txtResult = findViewById(R.id.txt_result)
        btnChoix1 = findViewById(R.id.btn_choix1)
        btnChoix2 = findViewById(R.id.btn_choix2)
        btnChoix3 = findViewById(R.id.btn_choix3)
        btnNext = findViewById(R.id.btn_next)
        btnRestart = findViewById(R.id.btn_restart)
        choiceButtons = listOf(btnChoix1, btnChoix2, btnChoix3)
    }

    /** Restaure l'état après rotation d'écran (amélioration facultative). */
    private fun restoreState(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) return
        currentQuestionIndex = savedInstanceState.getInt(KEY_INDEX, 0)
        score = savedInstanceState.getInt(KEY_SCORE, 0)
        answeredCount = savedInstanceState.getInt(KEY_ANSWERED, 0)
        hasAnsweredCurrent = savedInstanceState.getBoolean(KEY_HAS_ANSWERED, false)
        isFinished = savedInstanceState.getBoolean(KEY_FINISHED, false)
    }

    /** Branche les événements de clic. */
    private fun setupListeners() {
        choiceButtons.forEachIndexed { index, button ->
            button.setOnClickListener { onChoiceSelected(index) }
        }
        btnNext.setOnClickListener { goToNextStep() }
        btnRestart.setOnClickListener { restartQuiz() }
    }

    /** Affiche l'état courant : question, résultat final ou écran intermédiaire. */
    private fun render() {
        updateHeader()
        if (isFinished) {
            showFinalResult()
        } else {
            showQuestion()
            if (hasAnsweredCurrent) {
                // Après rotation, on garde la question répondue visible sans re-créditer de point.
                lockChoices()
                btnNext.visibility = View.VISIBLE
                btnNext.text = if (currentQuestionIndex == questions.lastIndex) {
                    "Voir le résultat"
                } else {
                    "Question suivante"
                }
            }
        }
    }

    /** Affiche la question courante et réinitialise l'état visuel des boutons. */
    private fun showQuestion() {
        val question = questions[currentQuestionIndex]

        txtQuestionNumber.text = "Question ${currentQuestionIndex + 1} sur ${questions.size}"
        imgQuestion.setImageResource(question.imageRes)
        imgQuestion.contentDescription = question.imageDescription
        txtQuestion.text = question.text

        choiceButtons.forEachIndexed { index, button ->
            button.text = question.choices[index]
            button.isEnabled = true
            button.visibility = View.VISIBLE
            button.alpha = 1f
            button.setBackgroundColor(ContextCompat.getColor(this, R.color.green_700))
            button.setTextColor(ContextCompat.getColor(this, R.color.white))
        }

        txtFeedback.text = ""
        txtFeedback.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
        txtResult.visibility = View.GONE
        btnRestart.visibility = View.GONE
        btnNext.visibility = View.GONE
    }

    /** Traite le clic sur un choix. Un seul point max par question. */
    private fun onChoiceSelected(selectedIndex: Int) {
        if (hasAnsweredCurrent || isFinished) return // empêche les clics multiples

        val question = questions[currentQuestionIndex]
        hasAnsweredCurrent = true
        answeredCount++ // la progression avance même si la réponse est fausse

        val isCorrect = selectedIndex == question.correctIndex
        if (isCorrect) {
            score++ // +1 uniquement pour une bonne réponse
            txtFeedback.text = "Bonne réponse !"
            txtFeedback.setTextColor(ContextCompat.getColor(this, R.color.correct))
        } else {
            val correctAnswer = question.choices[question.correctIndex]
            txtFeedback.text = "Mauvaise réponse. La bonne réponse était : $correctAnswer."
            txtFeedback.setTextColor(ContextCompat.getColor(this, R.color.wrong))
        }

        highlightAnswers(selectedIndex, question.correctIndex)
        lockChoices()
        updateHeader()

        btnNext.visibility = View.VISIBLE
        btnNext.text = if (currentQuestionIndex == questions.lastIndex) {
            "Voir le résultat"
        } else {
            "Question suivante"
        }
    }

    /** Colore le choix sélectionné et indique la bonne réponse. */
    private fun highlightAnswers(selectedIndex: Int, correctIndex: Int) {
        choiceButtons.forEachIndexed { index, button ->
            when (index) {
                correctIndex -> {
                    button.setBackgroundColor(ContextCompat.getColor(this, R.color.correct))
                    button.setTextColor(ContextCompat.getColor(this, R.color.white))
                }
                selectedIndex -> {
                    button.setBackgroundColor(ContextCompat.getColor(this, R.color.wrong))
                    button.setTextColor(ContextCompat.getColor(this, R.color.white))
                }
                else -> {
                    button.setBackgroundColor(ContextCompat.getColor(this, R.color.green_200))
                    button.setTextColor(ContextCompat.getColor(this, R.color.green_900))
                }
            }
        }
    }

    /** Désactive les trois choix après validation. */
    private fun lockChoices() {
        choiceButtons.forEach { it.isEnabled = false }
    }

    /** Passe à la question suivante ou affiche le résultat final. */
    private fun goToNextStep() {
        if (!hasAnsweredCurrent) return
        if (currentQuestionIndex == questions.lastIndex) {
            isFinished = true
            render()
        } else {
            currentQuestionIndex++
            hasAnsweredCurrent = false
            render()
        }
    }

    /** Affiche le score final dans la même activité. */
    private fun showFinalResult() {
        txtQuestionNumber.text = "Quiz terminé"
        txtQuestion.text = "Vous avez répondu aux ${questions.size} questions."
        imgQuestion.setImageResource(R.drawable.img_etoile)
        imgQuestion.contentDescription = "Quiz terminé"

        choiceButtons.forEach { button ->
            button.visibility = View.GONE
        }

        txtFeedback.text = ""
        btnNext.visibility = View.GONE

        txtResult.visibility = View.VISIBLE
        txtResult.text = "Score final : $score/${questions.size}\nProgression : $answeredCount/${questions.size}"
        btnRestart.visibility = View.VISIBLE
        updateHeader()
    }

    /** Met à jour score et barre de progression. */
    private fun updateHeader() {
        txtScore.text = "Score : $score/${questions.size}"
        txtProgress.text = "Progression : $answeredCount/${questions.size}"
        progressQuiz.max = questions.size
        progressQuiz.progress = answeredCount
    }

    /** Réinitialise complètement le quiz. */
    private fun restartQuiz() {
        currentQuestionIndex = 0
        score = 0
        answeredCount = 0
        hasAnsweredCurrent = false
        isFinished = false
        render()
    }

    /** Sauvegarde l'état pour gérer la rotation. */
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_INDEX, currentQuestionIndex)
        outState.putInt(KEY_SCORE, score)
        outState.putInt(KEY_ANSWERED, answeredCount)
        outState.putBoolean(KEY_HAS_ANSWERED, hasAnsweredCurrent)
        outState.putBoolean(KEY_FINISHED, isFinished)
    }

    companion object {
        private const val KEY_INDEX = "currentQuestionIndex"
        private const val KEY_SCORE = "score"
        private const val KEY_ANSWERED = "answeredCount"
        private const val KEY_HAS_ANSWERED = "hasAnsweredCurrent"
        private const val KEY_FINISHED = "isFinished"
    }
}
