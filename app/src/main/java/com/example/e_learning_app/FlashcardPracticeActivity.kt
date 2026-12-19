package com.example.e_learning_app

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

data class FlashcardItem(
    val title: String,
    val chapter: String,
    val frontPrompt: String,
    val backExplanation: String
)

class FlashcardPracticeActivity : AppCompatActivity() {

    private var deckTitle: String = "Practice Deck"
    private var currentIndex = 0
    private var isShowingFront = true
    private lateinit var cards: List<FlashcardItem>

    private lateinit var tvHeading: TextView
    private lateinit var tvChapter: TextView
    private lateinit var tvBody: TextView
    private lateinit var tvCounter: TextView
    private lateinit var btnAction: Button
    private lateinit var cardContainer: CardView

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
        cardContainer = findViewById(R.id.card_flip_container_avrv)

        findViewById<ImageView>(R.id.btn_back_avrv).setOnClickListener { finish() }

        setupFlipInteraction()

        findViewById<ImageView>(R.id.btn_prev_card_avrv).setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                isShowingFront = true
                displayCard()
            }
        }

        findViewById<ImageView>(R.id.btn_next_card_avrv).setOnClickListener {
            if (currentIndex < cards.size - 1) {
                currentIndex++
                isShowingFront = true
                displayCard()
            }
        }

        btnAction.setOnClickListener {
            if (currentIndex < cards.size - 1) {
                currentIndex++
                isShowingFront = true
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
                "What are the primary theoretical foundations and goals of $deckTitle?",
                "Core principles and theoretical foundations for $deckTitle.\n\nval masterConcept = true\nif (masterConcept) {\n  println(\"Ready for production!\")\n}"
            ),
            FlashcardItem(
                "2. Syntax & Data Structures",
                "Chapter 2",
                "How do data structures optimize memory and execution time?",
                "Data structures organize information in memory for rapid retrieval and manipulation.\n\nval stack = mutableListOf<String>()\nstack.push(\"Algorithm\")"
            ),
            FlashcardItem(
                "3. Control Flow & Loops",
                "Chapter 3",
                "When should you choose a while loop over a for loop?",
                "Controlling execution flow using conditional statements, branching, and iterative loops.\n\nfor (i in 1..5) {\n  println(\"Iteration \$i\")\n}"
            ),
            FlashcardItem(
                "4. Functions & Modularity",
                "Chapter 4",
                "What is the advantage of encapsulating logic into reusable functions?",
                "Encapsulating logic into modular, reusable functions with proper parameters and return types.\n\nfun executeTask(param: String): Boolean {\n  return param.isNotEmpty()\n}"
            ),
            FlashcardItem(
                "5. Optimization & Best Practices",
                "Chapter 5",
                "What standards ensure clean and maintainable production code?",
                "Writing clean, efficient code adhering to solid architecture and memory management standards."
            )
        )
    }

    private fun setupFlipInteraction() {
        val scale = resources.displayMetrics.density
        cardContainer.cameraDistance = 8000 * scale

        val flipListener = View.OnClickListener {
            val flipOut = ObjectAnimator.ofFloat(cardContainer, "rotationY", 0f, 90f).apply { duration = 120 }
            val flipIn = ObjectAnimator.ofFloat(cardContainer, "rotationY", -90f, 0f).apply { duration = 120 }

            flipOut.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    isShowingFront = !isShowingFront
                    val card = cards[currentIndex]
                    if (isShowingFront) {
                        tvHeading.text = card.title
                        tvBody.text = card.frontPrompt
                        tvChapter.text = card.chapter
                    } else {
                        tvHeading.text = "Answer / Explanation"
                        tvBody.text = card.backExplanation
                        tvChapter.text = "Flip Side"
                    }
                    flipIn.start()
                }
            })
            flipOut.start()
        }

        setClickListenersRecursive(cardContainer, flipListener)
    }

    private fun setClickListenersRecursive(view: View, listener: View.OnClickListener) {
        view.setOnClickListener(listener)
        if (view is android.view.ViewGroup) {
            for (i in 0 until view.childCount) {
                setClickListenersRecursive(view.getChildAt(i), listener)
            }
        }
    }

    private fun displayCard() {
        if (cards.isEmpty()) return
        val card = cards[currentIndex]

        tvHeading.text = card.title
        tvChapter.text = card.chapter
        tvBody.text = card.frontPrompt
        tvCounter.text = "${currentIndex + 1} / ${cards.size}"

        btnAction.text = if (currentIndex < cards.size - 1) "Next Card" else "Finish Practice"
    }
}