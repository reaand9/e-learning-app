package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class QuizQuestion(
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
)

class QuizActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var courseId: String = ""
    private var topicId: String = ""
    private var topicTitle: String = ""

    private var questions: List<QuizQuestion> = emptyList()
    private var currentQuestionIndex = 0
    private var score = 0
    private var isAnswerSubmitted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_quiz)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        courseId = intent.getStringExtra("COURSE_ID") ?: ""
        topicId = intent.getStringExtra("TOPIC_ID") ?: ""
        topicTitle = intent.getStringExtra("TOPIC_TITLE") ?: "Quiz"

        findViewById<ImageView>(R.id.btn_back_avrv).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tv_quiz_title_avrv).text = "$topicTitle Quiz"

        loadQuizQuestions()

        findViewById<Button>(R.id.btn_action_quiz_avrv).setOnClickListener {
            if (!isAnswerSubmitted) {
                checkAnswer()
            } else {
                nextQuestion()
            }
        }
    }

    private fun loadQuizQuestions() {
        db.collection("quizzes").whereEqualTo("topicId", topicId).get()
            .addOnSuccessListener { docs ->
                if (!docs.isEmpty) {
                    val qList = mutableListOf<QuizQuestion>()
                    for (doc in docs) {
                        val qArray = doc.get("questions") as? List<Map<String, Any>>
                        if (qArray != null) {
                            for (qMap in qArray) {
                                val text = qMap["questionText"].toString()
                                val opts = (qMap["options"] as? List<*>)?.map { it.toString() } ?: emptyList()
                                val correctIdx = (qMap["correctAnswerIndex"] as? Long)?.toInt() ?: 0
                                val exp = qMap["explanation"]?.toString() ?: ""
                                qList.add(QuizQuestion("q_${qList.size}", text, opts, correctIdx, exp))
                            }
                        }
                    }
                    if (qList.isNotEmpty()) {
                        questions = qList
                        displayCurrentQuestion()
                        return@addOnSuccessListener
                    }
                }
                showFallbackQuestions()
            }
            .addOnFailureListener {
                showFallbackQuestions()
            }
    }

    private fun showFallbackQuestions() {
        questions = listOf(
            QuizQuestion(
                "q1",
                "What primary role does $topicTitle play in software architecture?",
                listOf("Provides persistent data structures", "Executes operating system kernel routines", "Defines core logic and system behavior", "Automates hardware cooling"),
                2,
                "Core logic and system behavior dictate how applications process inputs and manage execution flow."
            ),
            QuizQuestion(
                "q2",
                "Which of the following is considered best practice when implementing $topicTitle?",
                listOf("Ignoring error handling", "Writing clean, modular, and documented code", "Hardcoding sample credentials", "Skipping unit testing"),
                1,
                "Writing clean and modular code improves reliability, maintainability, and scalability."
            ),
            QuizQuestion(
                "q3",
                "True or False: $topicTitle concepts apply directly to building production Android mobile applications.",
                listOf("True", "False"),
                0,
                "Foundational technology principles apply across mobile, web, backend, and cloud architectures."
            )
        )
        displayCurrentQuestion()
    }

    private fun displayCurrentQuestion() {
        if (questions.isEmpty()) return

        val q = questions[currentQuestionIndex]
        isAnswerSubmitted = false

        findViewById<TextView>(R.id.tv_question_counter_avrv).text = "Question ${currentQuestionIndex + 1} of ${questions.size}"
        findViewById<ProgressBar>(R.id.progress_quiz_questions_avrv).apply {
            max = questions.size
            progress = currentQuestionIndex + 1
        }

        findViewById<TextView>(R.id.tv_question_text_avrv).text = q.questionText
        findViewById<CardView>(R.id.card_explanation_avrv).visibility = View.GONE

        val rg = findViewById<RadioGroup>(R.id.rg_options_avrv)
        rg.clearCheck()

        val radioButtons = listOf(
            findViewById<RadioButton>(R.id.rb_option0_avrv),
            findViewById<RadioButton>(R.id.rb_option1_avrv),
            findViewById<RadioButton>(R.id.rb_option2_avrv),
            findViewById<RadioButton>(R.id.rb_option3_avrv)
        )

        for ((idx, rb) in radioButtons.withIndex()) {
            if (idx < q.options.size) {
                rb.visibility = View.VISIBLE
                rb.text = q.options[idx]
                rb.isEnabled = true
            } else {
                rb.visibility = View.GONE
            }
        }

        findViewById<Button>(R.id.btn_action_quiz_avrv).text = "Submit Answer"
    }

    private fun checkAnswer() {
        val rg = findViewById<RadioGroup>(R.id.rg_options_avrv)
        val selectedId = rg.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show()
            return
        }

        val radioButtons = listOf(
            findViewById<RadioButton>(R.id.rb_option0_avrv),
            findViewById<RadioButton>(R.id.rb_option1_avrv),
            findViewById<RadioButton>(R.id.rb_option2_avrv),
            findViewById<RadioButton>(R.id.rb_option3_avrv)
        )

        val selectedIdx = radioButtons.indexOfFirst { it.id == selectedId }
        val q = questions[currentQuestionIndex]
        val isCorrect = selectedIdx == q.correctAnswerIndex

        if (isCorrect) score++

        for (rb in radioButtons) {
            rb.isEnabled = false
        }

        isAnswerSubmitted = true

        val cardExp = findViewById<CardView>(R.id.card_explanation_avrv)
        val tvTitle = findViewById<TextView>(R.id.tv_feedback_title_avrv)
        val tvText = findViewById<TextView>(R.id.tv_explanation_text_avrv)

        cardExp.visibility = View.VISIBLE
        if (isCorrect) {
            tvTitle.text = "Correct! 🎉"
            tvTitle.setTextColor(getColor(R.color.primary_green_dark))
            cardExp.setCardBackgroundColor(getColor(R.color.growth_green))
        } else {
            tvTitle.text = "Incorrect ❌"
            tvTitle.setTextColor(getColor(android.R.color.holo_red_dark))
            cardExp.setCardBackgroundColor(getColor(R.color.input_background))
        }

        tvText.text = if (q.explanation.isNotEmpty()) q.explanation else "Correct answer: ${q.options[q.correctAnswerIndex]}"

        val btnAction = findViewById<Button>(R.id.btn_action_quiz_avrv)
        btnAction.text = if (currentQuestionIndex < questions.size - 1) "Next Question ➔" else "Finish Quiz ➔"
    }

    private fun nextQuestion() {
        if (currentQuestionIndex < questions.size - 1) {
            currentQuestionIndex++
            displayCurrentQuestion()
        } else {
            finishQuizAndSaveResult()
        }
    }

    private fun finishQuizAndSaveResult() {
        val total = questions.size
        val scorePercent = if (total > 0) (score * 100) / total else 0
        val passed = scorePercent >= 70

        val uid = auth.currentUser?.uid
        if (uid != null && courseId.isNotEmpty() && topicId.isNotEmpty()) {
            val attemptData = mapOf(
                "uid" to uid,
                "courseId" to courseId,
                "topicId" to topicId,
                "score" to score,
                "totalQuestions" to total,
                "scorePercent" to scorePercent,
                "passed" to passed,
                "attemptedAt" to FieldValue.serverTimestamp()
            )

            db.collection("quizAttempts").add(attemptData)

            if (passed) {
                val userProgRef = db.collection("userProgress").document("${uid}_${courseId}")
                userProgRef.get().addOnSuccessListener { pDoc ->
                    val completed = (pDoc.get("completedTopics") as? List<*>)?.mapNotNull { it.toString() }?.toMutableList() ?: mutableListOf()
                    if (!completed.contains(topicId)) {
                        completed.add(topicId)
                    }

                    val updateMap = mapOf(
                        "uid" to uid,
                        "courseId" to courseId,
                        "completedTopics" to completed,
                        "lastAccessedTopicId" to topicId,
                        "lastAccessedAt" to FieldValue.serverTimestamp()
                    )

                    userProgRef.set(updateMap)
                }

                updateUserStreak(uid)
            }
        }

        val intent = Intent(this, QuizResultActivity::class.java).apply {
            putExtra("SCORE", score)
            putExtra("TOTAL", total)
            putExtra("PERCENT", scorePercent)
            putExtra("PASSED", passed)
            putExtra("COURSE_ID", courseId)
            putExtra("TOPIC_TITLE", topicTitle)
        }
        startActivity(intent)
        finish()
    }

    private fun updateUserStreak(uid: String) {
        val userRef = db.collection("tbl_users").document(uid)
        userRef.get().addOnSuccessListener { doc ->
            val streak = doc.getLong("currentStreak")?.toInt() ?: 0
            userRef.update(
                mapOf(
                    "currentStreak" to (streak + 1),
                    "lastActivityDate" to FieldValue.serverTimestamp()
                )
            )
        }
    }
}