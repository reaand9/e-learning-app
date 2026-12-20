package com.example.e_learning_app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

data class LandingSlide(
    val graphicRes: Int,
    val heading: String,
    val subtitle: String
)

class LandingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var indicatorContainer: LinearLayout
    private lateinit var slides: List<LandingSlide>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_landing)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_avrv)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initSlides()
        setupViewPager()
        setupButtons()
    }

    private fun initSlides() {
        slides = listOf(
            LandingSlide(
                R.drawable.calendar,
                "Progress in your pocket",
                "Make every moment count with lessons that fit your schedule"
            ),
            LandingSlide(
                R.drawable.brain,
                "Build tech skills",
                "Master programming, databases, OS, and networking anytime, anywhere"
            ),
            LandingSlide(
                R.drawable.compass,
                "Sharpen your mind",
                "Reinforce learning with bite-sized, targeted practice sessions and quizzes"
            )
        )
    }

    private fun setupViewPager() {
        viewPager = findViewById(R.id.view_pager_landing_avrv)
        indicatorContainer = findViewById(R.id.indicator_dots_avrv)

        viewPager.adapter = LandingSlideAdapter(slides)
        setupIndicators(slides.size)
        setCurrentIndicator(0)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                setCurrentIndicator(position)
            }
        })
    }

    private fun setupIndicators(count: Int) {
        indicatorContainer.removeAllViews()
        for (i in 0 until count) {
            val dot = View(this).apply {
                val params = LinearLayout.LayoutParams(24, 24).apply {
                    setMargins(8, 0, 8, 0)
                }
                layoutParams = params
                background = ContextCompat.getDrawable(this@LandingActivity, R.drawable.bg_pill_button)
            }
            indicatorContainer.addView(dot)
        }
    }

    private fun setCurrentIndicator(position: Int) {
        for (i in 0 until indicatorContainer.childCount) {
            val dot = indicatorContainer.getChildAt(i)
            if (i == position) {
                dot.background = ContextCompat.getDrawable(this, R.drawable.bg_primary_button_vibrant)
                dot.layoutParams.width = 48
            } else {
                dot.background = ContextCompat.getDrawable(this, R.drawable.bg_pill_button)
                dot.layoutParams.width = 24
            }
            dot.requestLayout()
        }
    }

    private fun setupButtons() {
        // Get Started -> Sign Up Screen
        findViewById<Button>(R.id.btn_get_started_avrv).setOnClickListener {
            startActivity(Intent(this, signup::class.java))
        }

        // Log In -> Login Screen
        findViewById<Button>(R.id.btn_login_landing_avrv).setOnClickListener {
            startActivity(Intent(this, login::class.java))
        }
    }
}

class LandingSlideAdapter(private val slides: List<LandingSlide>) :
    RecyclerView.Adapter<LandingSlideAdapter.SlideViewHolder>() {

    class SlideViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgGraphic: ImageView = view.findViewById(R.id.img_slide_graphic_avrv)
        val tvHeading: TextView = view.findViewById(R.id.tv_slide_heading_avrv)
        val tvSubtitle: TextView = view.findViewById(R.id.tv_slide_subtitle_avrv)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlideViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_landing_slide, parent, false)
        return SlideViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlideViewHolder, position: Int) {
        val slide = slides[position]
        holder.imgGraphic.setImageResource(slide.graphicRes)
        holder.tvHeading.text = slide.heading
        holder.tvSubtitle.text = slide.subtitle
    }

    override fun getItemCount(): Int = slides.size
}