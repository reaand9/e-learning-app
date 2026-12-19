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

        deckTitle = intent.getStringExtra("DECK_TITLE") ?: "Programming Algorithms"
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
        cards = when {
            deckTitle.contains("Network", ignoreCase = true) -> listOf(
                FlashcardItem(
                    "TCP 3-Way Handshake",
                    "Networking Core",
                    "What are the three sequential steps used to establish a reliable TCP network connection?",
                    "1. SYN: Client sends synchronization packet.\n2. SYN-ACK: Server acknowledges and sends its own sync.\n3. ACK: Client acknowledges server response, establishing connection."
                ),
                FlashcardItem(
                    "TCP vs UDP Protocol",
                    "Transport Layer",
                    "What is the key functional difference between TCP and UDP protocols?",
                    "• TCP: Connection-oriented, reliable, ordered delivery with error checking and retransmission.\n• UDP: Connectionless, fast, unreliable delivery with no guaranteed ordering (ideal for live video/gaming)."
                ),
                FlashcardItem(
                    "IPv4 Subnet Mask",
                    "IP Addressing",
                    "What purpose does an IP subnet mask serve in a computer network?",
                    "A 32-bit mask used to partition an IP address into distinct Network ID and Host ID components, determining local vs remote routing."
                ),
                FlashcardItem(
                    "DNS (Domain Name System)",
                    "Application Layer",
                    "How does the Domain Name System function across the internet?",
                    "Translates human-readable domain names (e.g., github.com) into machine-routable numerical IP addresses (e.g., 192.0.2.1)."
                ),
                FlashcardItem(
                    "OSI Model Layer 3 (Network)",
                    "Architecture",
                    "What core function does Layer 3 (Network Layer) perform in the OSI model?",
                    "Handles logical addressing, packet routing across multiple disparate networks, and path determination using routers."
                )
            )
            else -> listOf(
                FlashcardItem(
                    "Big-O Algorithm Complexity",
                    "Algorithms",
                    "What does Big-O notation measure in computer science?",
                    "Measures asymptotic time or space complexity as input size (n) scales.\n\n• O(1): Constant\n• O(log n): Binary Search\n• O(n): Linear Scan\n• O(n²): Nested Loops"
                ),
                FlashcardItem(
                    "Recursion in Functions",
                    "Programming Logic",
                    "What are the two mandatory components required in any recursive function?",
                    "1. Base Case: The termination condition that stops recursion.\n2. Recursive Step: The operation that breaks the problem into smaller sub-problems moving toward the base case."
                ),
                FlashcardItem(
                    "Val vs Var in Kotlin",
                    "Language Syntax",
                    "What is the difference between val and var variable declarations in Kotlin?",
                    "• val: Immutable (read-only) reference once assigned.\n• var: Mutable variable whose assigned value can be modified during execution."
                ),
                FlashcardItem(
                    "Binary Search Prerequisite",
                    "Data Structures",
                    "What is the essential precondition required before executing a binary search algorithm?",
                    "The input array or collection MUST be fully sorted in ascending or descending order prior to search execution."
                ),
                FlashcardItem(
                    "Object-Oriented Programming Pillars",
                    "Software Design",
                    "What are the four fundamental pillars of Object-Oriented Programming (OOP)?",
                    "1. Encapsulation\n2. Inheritance\n3. Polymorphism\n4. Abstraction"
                )
            )
        }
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
                        tvHeading.text = "Answer & Technical Definition"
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