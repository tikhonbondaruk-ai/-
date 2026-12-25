package com.example.greetingcard

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.os.Bundle
import android.provider.Settings
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class CardActivity : AppCompatActivity() {

    private lateinit var rootCard: FrameLayout
    private lateinit var tvTemplateName: TextView
    private lateinit var ivCardImage: TextView
    private lateinit var tvGreetingTitle: TextView
    private lateinit var tvWishText: TextView
    private lateinit var btnGenerateWish: Button
    private lateinit var btnPlayPauseAudio: Button
    private lateinit var btnConfetti: Button
    private lateinit var btnSettings: Button
    private lateinit var btnShare: Button
    private lateinit var seekVolume: SeekBar
    private lateinit var confettiView: ConfettiView

    private var mediaPlayer: MediaPlayer? = null
    private var isAudioPlaying = true

    data class Template(
        val name: String, val emoji: String,
        val colorStart: Int, val colorEnd: Int,
        val defaultTitle: String, val defaultWish: String
    )

    private val templates = listOf(
        Template("Новый год", "🎄", Color.parseColor("#E0F7FA"), Color.parseColor("#FFF3E0"),
            "С Новым годом!", "Желаю счастья, здоровья и исполнения желаний!"),
        Template("День рождения", "🎂", Color.parseColor("#FCE4EC"), Color.parseColor("#FFF8E1"),
            "С Днём рождения!", "Пусть каждый день дарит радость и улыбки!"),
        Template("8 Марта", "🌷", Color.parseColor("#F3E5F5"), Color.parseColor("#E8F5E9"),
            "С 8 Марта!", "Счастья, весны, любви и вдохновения!"),
        Template("Просто праздник", "🎉", Color.parseColor("#FFFDE7"), Color.parseColor("#FFE0B2"),
            "С праздником!", "Хорошего настроения и удачи во всём!")
    )

    private val wishes = listOf(
        "Пусть удача всегда будет на твоей стороне!",
        "Желаю море позитива и ярких моментов!",
        "Пусть сбудутся все самые смелые мечты!",
        "Здоровья, счастья и благополучия!",
        "Пусть каждый день приносит повод для улыбки!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card)

        rootCard = findViewById(R.id.rootCard)
        tvTemplateName = findViewById(R.id.tvTemplateName)
        ivCardImage = findViewById(R.id.ivCardImage)
        tvGreetingTitle = findViewById(R.id.tvGreetingTitle)
        tvWishText = findViewById(R.id.tvWishText)
        btnGenerateWish = findViewById(R.id.btnGenerateWish)
        btnPlayPauseAudio = findViewById(R.id.btnPlayPauseAudio)
        btnConfetti = findViewById(R.id.btnConfetti)
        btnSettings = findViewById(R.id.btnSettings)
        btnShare = findViewById(R.id.btnShare)
        seekVolume = findViewById(R.id.seekVolume)
        confettiView = findViewById(R.id.confettiView)

        startButtonPulse(btnGenerateWish)

        btnGenerateWish.setOnClickListener {
            tvWishText.text = wishes.random()
            animateTextAppearance(tvWishText)
        }
        btnConfetti.setOnClickListener { confettiView.startConfetti() }
        btnPlayPauseAudio.setOnClickListener { toggleAudio() }

        seekVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val volume = progress / 100f
                mediaPlayer?.setVolume(volume, volume)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnShare.setOnClickListener {
            val shareText = "${tvGreetingTitle.text}\n${tvWishText.text}\n(Открытка: ${tvTemplateName.text})"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            startActivity(Intent.createChooser(intent, "Поделиться открыткой"))
        }

        applySavedTemplate()
    }

    override fun onResume() { super.onResume(); applySavedTemplate() }

    private fun applySavedTemplate() {
        val prefs = getSharedPreferences("CardPrefs", MODE_PRIVATE)
        val templateIndex = prefs.getInt("selected_template", 0).coerceIn(0, templates.size - 1)
        val soundEnabled = prefs.getBoolean("sound_enabled", true)
        val customWish = prefs.getString("custom_wish", "")

        val t = templates[templateIndex]
        tvTemplateName.text = t.name
        ivCardImage.text = t.emoji

        rootCard.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(t.colorStart, t.colorEnd)
        )

        tvGreetingTitle.text = t.defaultTitle
        tvWishText.text = if (!customWish.isNullOrBlank()) customWish else t.defaultWish

        animateTextAppearance(tvGreetingTitle)
        animateImageMovement()

        isAudioPlaying = soundEnabled
        if (soundEnabled) startAudio() else stopAudio()
        updateAudioButtonText()
        confettiView.startConfetti()
    }

    private fun animateTextAppearance(view: TextView) {
        view.alpha = 0f
        view.translationY = 40f
        view.animate().alpha(1f).translationY(0f)
            .setDuration(800).setInterpolator(AccelerateDecelerateInterpolator()).start()
    }

    private fun animateImageMovement() {
        ObjectAnimator.ofFloat(ivCardImage, "translationX", -25f, 25f, -25f).apply {
            duration = 2000; repeatCount = ValueAnimator.INFINITE; start()
        }
    }

    private fun startButtonPulse(button: Button) {
        ObjectAnimator.ofFloat(button, "scaleX", 1f, 1.05f, 1f).apply {
            duration = 1000; repeatCount = ValueAnimator.INFINITE; start()
        }
        ObjectAnimator.ofFloat(button, "scaleY", 1f, 1.05f, 1f).apply {
            duration = 1000; repeatCount = ValueAnimator.INFINITE; start()
        }
    }

    private fun startAudio() {
        if (mediaPlayer != null) return
        val resId = resources.getIdentifier("bg_music", "raw", packageName)
        mediaPlayer = if (resId != 0) {
            MediaPlayer.create(this, resId)?.apply {
                isLooping = true
                setVolume(seekVolume.progress / 100f, seekVolume.progress / 100f)
                start()
            }
        } else {
            try {
                MediaPlayer.create(this, Settings.System.DEFAULT_NOTIFICATION_URI)?.apply {
                    isLooping = true; start()
                }
            } catch (e: Exception) { null }
        }
    }

    private fun stopAudio() { mediaPlayer?.pause() }

    private fun toggleAudio() {
        val mp = mediaPlayer
        if (mp == null) { startAudio(); isAudioPlaying = true }
        else if (mp.isPlaying) { mp.pause(); isAudioPlaying = false }
        else { mp.start(); isAudioPlaying = true }
        updateAudioButtonText()
    }

    private fun updateAudioButtonText() {
        btnPlayPauseAudio.text = if (isAudioPlaying) "🔊 Музыка: Вкл" else "🔇 Музыка: Выкл"
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}