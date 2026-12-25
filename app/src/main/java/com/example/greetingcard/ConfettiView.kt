package com.example.greetingcard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class ConfettiView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private data class Particle(
        var x: Float, var y: Float, var vx: Float, var vy: Float,
        var size: Float, var angle: Float, var rotSpeed: Float, val color: Int
    )

    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var animating = false

    private val colors = intArrayOf(
        Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN,
        Color.MAGENTA, Color.rgb(255, 152, 0), Color.rgb(76, 175, 80)
    )

    fun startConfetti() {
        if (width == 0 || height == 0) { post { startConfetti() }; return }
        particles.clear()
        repeat(120) {
            particles.add(
                Particle(
                    x = Random.nextFloat() * width,
                    y = -Random.nextFloat() * height * 0.5f,
                    vx = Random.nextFloat() * 6f - 3f,
                    vy = Random.nextFloat() * 8f + 4f,
                    size = Random.nextFloat() * 18f + 10f,
                    angle = Random.nextFloat() * 360f,
                    rotSpeed = Random.nextFloat() * 10f - 5f,
                    color = colors.random()
                )
            )
        }
        if (!animating) { animating = true; postOnAnimation(animRunnable) }
    }

    private val animRunnable = object : Runnable {
        override fun run() {
            val it = particles.iterator()
            while (it.hasNext()) {
                val p = it.next()
                p.x += p.vx; p.y += p.vy; p.vy += 0.15f; p.angle += p.rotSpeed
                if (p.y > height + 50) it.remove()
            }
            if (particles.isEmpty()) animating = false
            invalidate()
            if (animating) postOnAnimation(this)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        for (p in particles) {
            paint.color = p.color
            canvas.save()
            canvas.translate(p.x, p.y)
            canvas.rotate(p.angle)
            canvas.drawRect(-p.size / 2, -p.size / 2, p.size / 2, p.size / 2, paint)
            canvas.restore()
        }
    }
}