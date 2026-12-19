package com.example.e_learning_app

import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

data class FlashcardItem(
    val title: String,
    val chapter: String,
    val content: String
)

class FlashcardPracticeActivity : AppCompatActivity() {

    private var deckTitle: String = "Practice Deck"
    private var currentIndex = 0
    private lateinit var cards: List<FlashcardItem>

    private lateinit var tvHeading: TextView
    private lateinit var tvChapter: TextView
    private lateinit var tvBody: TextView
    private lateinit var tvCounter: TextView
    private lateinit var btnAction: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_flashcard_practice)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        deckTitle = intent.getStringExtra("DECK_TITLE") ?: "Programming Practice"
        findViewById<TextView>(R.id.tv_practice_title_avrv).text = deckTitle

        initCards()

        tvHeading = findViewById(R.id.tv_card_heading_avrv)
        tvChapter = findViewById(R.id.tv_chapter_tag_avrv)
        tvBody = findViewById(R.id.tv_card_body_avrv)
        tvCounter = findViewById(R.id.tv_counter_avrv)
        btnAction = findViewById(R.id.btn_action_practice_avrv)

        findViewById<ImageView>(R.id.btn_back_avrv).setOnClickListener { finish() }

        findViewById<ImageView>(R.id.btn_prev_card_avrv).setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                displayCard()
            }
        }

        findViewById<ImageView>(R.id.btn_next_card_avrv).setOnClickListener {
            if (currentIndex < cards.size - 1) {
                currentIndex++
                displayCard()
            }
        }

        btnAction.setOnClickListener {
            if (currentIndex < cards.size - 1) {
                currentIndex++
                displayCard()
            } else {
                finish()
            }
        }

        displayCard()
    }

    private fun initCards() {
        cards = listOf(
            FlashcardItem(
                "1. Introduction to $deckTitle",
                "Chapter 1",
                "Core principles and theoretical foundations for $deckTitle.\n\nval masterConcept = true\nif (masterConcept) {\n  println(\"Ready for production!\")\n}"
            ),
            FlashcardItem(
                "2. Syntax & Data Structures",
                "Chapter 2",
                "Data structures organize information in memory for rapid retrieval and manipulation.\n\nval stack = mutableListOf<String>()\nstack.push(\"Algorithm\")"
            ),
            FlashcardItem(
                "3. Control Flow & Loops",
                "Chapter 3",
                "Controlling execution flow using conditional statements, branching, and iterative loops.\n\nfor (i in 1..5) {\n  println(\"Iteration \$i\")\n}"
            ),
            FlashcardItem(
                "4. Functions & Modularity",
                "Chapter 4",
                "Encapsulating logic into modular, reusable functions with proper parameters and return types.\n\nfun executeTask(param: String): Boolean {\n  return param.isNotEmpty()\n}"
            ),
            FlashcardItem(
                "5. Optimization & Best Practices",
                "Chapter 5",
                "Writing clean, efficient code adhering to solid architecture and memory management standards."
            )
        )
    }

    private fun displayCard() {
        if (cards.isEmpty()) return
        val card = cards[currentIndex]

        tvHeading.text = card.title
        tvChapter.text = card.chapter
        tvBody.text = card.content
        tvCounter.text = "${currentIndex + 1} / ${cards.size}"

        btnAction.text = if (currentIndex < cards.size - 1) "Next Card" else "Finish Practice"
    }
}