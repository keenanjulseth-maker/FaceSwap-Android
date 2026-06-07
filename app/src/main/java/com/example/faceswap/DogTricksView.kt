package com.example.faceswap

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.*

class DogTricksView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    enum class Trick(val label: String) {
        SIT("Sit!"),
        SHAKE("Shake!"),
        ROLL_OVER("Roll Over!"),
        SPIN("Spin!"),
        BEG("Beg!")
    }

    private val tricks = Trick.values()
    private var trickIndex = 0
    private var currentTrick = Trick.SIT
    private var animProgress = 0f
    private var tailWag = 0f
    private var dogScale = 1f

    private var mainAnimator: ValueAnimator? = null
    private var tailAnimator: ValueAnimator? = null
    private var frameTime = 0L

    // Background
    private val bgPaint = Paint()
    private var bgShader: LinearGradient? = null

    // Dog palette
    private val furPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D4895A"); style = Paint.Style.FILL
    }
    private val darkFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9A5225"); style = Paint.Style.FILL
    }
    private val lightFurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EDB46A"); style = Paint.Style.FILL
    }
    private val creamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFF0DC"); style = Paint.Style.FILL
    }
    private val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2C1005"); style = Paint.Style.FILL
    }
    private val eyeShinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; style = Paint.Style.FILL
    }
    private val nosePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#150700"); style = Paint.Style.FILL
    }
    private val tonguePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B8A"); style = Paint.Style.FILL
    }
    private val tongueCenterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC4466"); style = Paint.Style.STROKE
        strokeWidth = 2.5f; strokeCap = Paint.Cap.ROUND
    }
    private val mouthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5C3A1E"); style = Paint.Style.STROKE
        strokeWidth = 3.5f; strokeCap = Paint.Cap.ROUND
    }
    private val browPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#7A3D10"); style = Paint.Style.FILL
    }
    private val tailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#9A5225"); style = Paint.Style.STROKE
        strokeWidth = 18f; strokeCap = Paint.Cap.ROUND
    }
    private val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#3D6B15"); style = Paint.Style.FILL
    }
    private val groundEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#56961E"); style = Paint.Style.FILL
    }
    private val pawPrintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2E5210"); style = Paint.Style.FILL
    }
    private val heartPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF6B6B"); style = Paint.Style.FILL
    }
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD700"); style = Paint.Style.FILL
    }
    private val sparklePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD700")
    }
    private val sparkleCrossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD700"); style = Paint.Style.STROKE
        strokeWidth = 2.5f; strokeCap = Paint.Cap.ROUND
    }
    private val labelBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC000000"); style = Paint.Style.FILL
    }
    private val labelTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
    }
    private val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FFD700"); textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
    }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        dogScale = minOf(w, h) / 480f
        bgShader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(
                Color.parseColor("#0D1B2A"),
                Color.parseColor("#1B2838"),
                Color.parseColor("#1A3A5C")
            ),
            null, Shader.TileMode.CLAMP
        )
        labelTextPaint.textSize = w / 11f
        subtitlePaint.textSize = w / 17f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        frameTime = System.currentTimeMillis()

        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val groundY = h * 0.73f

        // Background
        bgPaint.shader = bgShader
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        drawStars(canvas, w, h)

        // Ground
        canvas.drawRect(0f, groundY, w, h, groundPaint)
        canvas.drawRect(0f, groundY, w, groundY + 10f, groundEdgePaint)
        drawPawPrints(canvas, w, groundY)

        // Dog (in dog-space: origin at groundY center)
        canvas.save()
        canvas.translate(cx, groundY)
        canvas.scale(dogScale, dogScale)
        drawDog(canvas)
        canvas.restore()

        drawHearts(canvas, cx, groundY)
        drawSparkles(canvas, cx, groundY)
        drawLabel(canvas, cx, h * 0.1f)
    }

    // ── Background ──────────────────────────────────────────────────────────────

    private fun drawStars(canvas: Canvas, w: Float, h: Float) {
        val stars = listOf(
            Triple(0.08f, 0.05f, 3f), Triple(0.88f, 0.04f, 2.5f), Triple(0.5f, 0.07f, 2f),
            Triple(0.14f, 0.18f, 2f), Triple(0.77f, 0.14f, 3f), Triple(0.93f, 0.23f, 1.5f),
            Triple(0.03f, 0.32f, 2f), Triple(0.97f, 0.38f, 2f), Triple(0.44f, 0.16f, 1.5f),
            Triple(0.61f, 0.06f, 2.5f), Triple(0.29f, 0.10f, 1.5f), Triple(0.72f, 0.28f, 1.5f)
        )
        val time = (frameTime % 3000) / 3000f
        stars.forEachIndexed { i, (xf, yf, r) ->
            val t = sin((time + i * 0.13f) * 2 * Math.PI.toFloat()).coerceIn(-1f, 1f)
            val twinkle = 0.5f + 0.5f * t
            starPaint.alpha = (100 + 155 * twinkle).toInt()
            canvas.drawCircle(w * xf, h * yf, r * twinkle + 0.5f, starPaint)
        }
    }

    private fun drawPawPrints(canvas: Canvas, w: Float, groundY: Float) {
        listOf(0.12f, 0.28f, 0.72f, 0.88f).forEach { xf ->
            val px = w * xf; val py = groundY + 28f
            canvas.drawOval(px - 9f, py - 7f, px + 9f, py + 7f, pawPrintPaint)
            listOf(-8f to -12f, -2f to -14f, 4f to -14f, 10f to -12f).forEach { (tx, ty) ->
                canvas.drawOval(px + tx - 4f, py + ty - 4f, px + tx + 4f, py + ty + 4f, pawPrintPaint)
            }
        }
    }

    // ── Trick router ────────────────────────────────────────────────────────────

    private fun drawDog(canvas: Canvas) {
        when (currentTrick) {
            Trick.SIT -> { canvas.translate(0f, -48f); drawSitting(canvas) }
            Trick.SHAKE -> { canvas.translate(0f, -48f); drawShaking(canvas) }
            Trick.ROLL_OVER -> { canvas.translate(0f, -90f); drawRolling(canvas) }
            Trick.SPIN -> { canvas.translate(0f, -80f); drawSpinning(canvas) }
            Trick.BEG -> { canvas.translate(0f, -72f); drawBegging(canvas) }
        }
    }

    // ── Trick 1: SIT ────────────────────────────────────────────────────────────

    private fun drawSitting(canvas: Canvas) {
        val wag = tailWag * 35f

        // Haunches
        canvas.drawOval(-68f, -38f, -22f, 22f, furPaint)
        canvas.drawOval(22f, -38f, 68f, 22f, furPaint)

        // Tail (behind right haunch, rendered before body)
        drawTail(canvas, 52f, -28f, wag)

        // Body
        canvas.drawOval(-62f, -115f, 62f, 12f, furPaint)
        canvas.drawOval(-38f, -88f, 38f, 6f, creamPaint)

        // Front legs
        canvas.drawRoundRect(-52f, -32f, -26f, 38f, 13f, 13f, furPaint)
        canvas.drawRoundRect(26f, -32f, 52f, 38f, 13f, 13f, furPaint)
        canvas.drawOval(-60f, 22f, -18f, 48f, creamPaint)
        canvas.drawOval(18f, 22f, 60f, 48f, creamPaint)

        drawHead(canvas, 0f, -172f, showTongue = true)
    }

    // ── Trick 2: SHAKE ──────────────────────────────────────────────────────────

    private fun drawShaking(canvas: Canvas) {
        val wag = tailWag * 55f

        canvas.drawOval(-68f, -38f, -22f, 22f, furPaint)
        canvas.drawOval(22f, -38f, 68f, 22f, furPaint)
        drawTail(canvas, 52f, -28f, wag)

        canvas.drawOval(-62f, -115f, 62f, 12f, furPaint)
        canvas.drawOval(-38f, -88f, 38f, 6f, creamPaint)

        // Left front leg (on ground)
        canvas.drawRoundRect(-52f, -32f, -26f, 38f, 13f, 13f, furPaint)
        canvas.drawOval(-60f, 22f, -18f, 48f, creamPaint)

        // Right front leg raised (shaking)
        val lift = animProgress * 55f
        val shake = sin(animProgress * Math.PI.toFloat() * 9) * 14f
        canvas.save()
        canvas.translate(40f, -28f + shake * 0.2f)
        canvas.rotate(-28f + shake)
        canvas.drawRoundRect(-13f, -lift, 13f, 20f, 13f, 13f, furPaint)
        canvas.drawOval(-19f, -lift - 22f, 19f, -lift + 4f, creamPaint)
        canvas.restore()

        drawHead(canvas, 0f, -172f, showTongue = true)
    }

    // ── Trick 3: ROLL OVER ──────────────────────────────────────────────────────

    private fun drawRolling(canvas: Canvas) {
        val rollAngle = animProgress * 360f

        canvas.save()
        canvas.rotate(rollAngle)

        // Body (horizontal when at 0°)
        canvas.drawOval(-95f, -48f, 95f, 48f, furPaint)
        canvas.drawOval(-60f, -28f, 60f, 32f, creamPaint)

        // Legs wiggle as dog rolls
        val wiggle = sin(rollAngle * Math.PI.toFloat() / 180f) * 14f

        canvas.drawRoundRect(-88f, -74f + wiggle, -56f, -16f + wiggle, 12f, 12f, furPaint)
        canvas.drawOval(-96f, -92f + wiggle, -50f, -68f + wiggle, creamPaint)

        canvas.drawRoundRect(56f, -74f - wiggle, 88f, -16f - wiggle, 12f, 12f, furPaint)
        canvas.drawOval(50f, -92f - wiggle, 96f, -68f - wiggle, creamPaint)

        canvas.drawRoundRect(-88f, 16f - wiggle, -56f, 74f - wiggle, 12f, 12f, furPaint)
        canvas.drawOval(-96f, 68f - wiggle, -50f, 92f - wiggle, creamPaint)

        canvas.drawRoundRect(56f, 16f + wiggle, 88f, 74f + wiggle, 12f, 12f, furPaint)
        canvas.drawOval(50f, 68f + wiggle, 96f, 92f + wiggle, creamPaint)

        // Head at front of body
        drawHead(canvas, 118f, -10f, showTongue = false, scale = 0.85f)

        // Tail at back
        drawTail(canvas, -82f, 0f, tailWag * 35f + 180f)

        canvas.restore()
    }

    // ── Trick 4: SPIN ───────────────────────────────────────────────────────────

    private fun drawSpinning(canvas: Canvas) {
        val spinAngle = animProgress * 720f

        canvas.save()
        canvas.rotate(spinAngle)

        drawTail(canvas, 58f, -18f, tailWag * 65f)

        canvas.drawOval(-72f, -52f, 72f, 52f, furPaint)
        canvas.drawOval(-42f, -32f, 42f, 36f, creamPaint)

        // Leg stubs blur in spin
        canvas.drawOval(-85f, -32f, -58f, 12f, furPaint)
        canvas.drawOval(58f, -32f, 85f, 12f, furPaint)
        canvas.drawOval(-85f, 12f, -58f, 42f, furPaint)
        canvas.drawOval(58f, 12f, 85f, 42f, furPaint)

        drawHead(canvas, -102f, -14f, showTongue = false, scale = 0.78f)

        canvas.restore()

        // Motion trail
        for (i in 0..5) {
            val a = (spinAngle - i * 18f) * Math.PI.toFloat() / 180f
            val tx = cos(a) * 78f
            val ty = sin(a) * 78f
            trailPaint.alpha = (190 - i * 30).coerceAtLeast(0)
            canvas.drawCircle(tx, ty, (9f - i * 1.2f).coerceAtLeast(1f), trailPaint)
        }
    }

    // ── Trick 5: BEG ────────────────────────────────────────────────────────────

    private fun drawBegging(canvas: Canvas) {
        val bounce = sin(animProgress * Math.PI.toFloat() * 4) * 9f
        val wag = tailWag * 60f

        canvas.save()
        canvas.translate(0f, bounce)

        drawTail(canvas, 48f, -18f, wag)

        // Body upright
        canvas.drawOval(-58f, -128f, 58f, 12f, furPaint)
        canvas.drawOval(-34f, -100f, 34f, 4f, creamPaint)

        // Hind legs bent
        canvas.drawRoundRect(-50f, 4f, -22f, 58f, 13f, 13f, furPaint)
        canvas.drawRoundRect(22f, 4f, 50f, 58f, 13f, 13f, furPaint)
        canvas.drawOval(-64f, 44f, -12f, 70f, creamPaint)
        canvas.drawOval(12f, 44f, 64f, 70f, creamPaint)

        // Front paws raised (begging)
        val pawWave = sin(animProgress * Math.PI.toFloat() * 6) * 13f

        canvas.save()
        canvas.translate(-58f, -76f + pawWave)
        canvas.rotate(32f)
        canvas.drawRoundRect(-13f, -42f, 13f, 10f, 13f, 13f, furPaint)
        canvas.drawOval(-20f, -58f, 20f, -32f, creamPaint)
        canvas.restore()

        canvas.save()
        canvas.translate(58f, -76f - pawWave)
        canvas.rotate(-32f)
        canvas.drawRoundRect(-13f, -42f, 13f, 10f, 13f, 13f, furPaint)
        canvas.drawOval(-20f, -58f, 20f, -32f, creamPaint)
        canvas.restore()

        drawHead(canvas, 0f, -194f, showTongue = true)

        canvas.restore()
    }

    // ── Dog head ────────────────────────────────────────────────────────────────

    private fun drawHead(
        canvas: Canvas,
        ox: Float, oy: Float,
        showTongue: Boolean,
        scale: Float = 1f
    ) {
        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(scale, scale)

        val r = 57f

        // Floppy ears (behind head)
        drawEar(canvas, -r * 0.78f, -r * 0.28f, side = -1)
        drawEar(canvas, r * 0.78f, -r * 0.28f, side = 1)

        // Head
        canvas.drawCircle(0f, 0f, r, furPaint)

        // Lighter crown
        canvas.drawOval(-r * 0.62f, -r * 0.92f, r * 0.62f, -r * 0.08f, lightFurPaint)

        // Muzzle patch
        canvas.drawOval(-r * 0.52f, -r * 0.08f, r * 0.52f, r * 0.88f, creamPaint)

        // Eyes
        val eyeY = -r * 0.22f
        val eyeR = r * 0.21f
        canvas.drawCircle(-r * 0.38f, eyeY, eyeR, eyePaint)
        canvas.drawCircle(r * 0.38f, eyeY, eyeR, eyePaint)
        canvas.drawCircle(-r * 0.31f, eyeY - eyeR * 0.38f, eyeR * 0.3f, eyeShinePaint)
        canvas.drawCircle(r * 0.44f, eyeY - eyeR * 0.38f, eyeR * 0.3f, eyeShinePaint)

        // Expressive brows
        canvas.drawOval(-r * 0.54f, eyeY - eyeR * 1.55f, -r * 0.2f, eyeY - eyeR * 0.95f, browPaint)
        canvas.drawOval(r * 0.2f, eyeY - eyeR * 1.55f, r * 0.54f, eyeY - eyeR * 0.95f, browPaint)

        // Nose
        val nosePath = Path()
        nosePath.moveTo(0f, r * 0.14f)
        nosePath.cubicTo(-r * 0.23f, r * 0.04f, -r * 0.23f, r * 0.3f, 0f, r * 0.3f)
        nosePath.cubicTo(r * 0.23f, r * 0.3f, r * 0.23f, r * 0.04f, 0f, r * 0.14f)
        canvas.drawPath(nosePath, nosePaint)

        // Mouth
        canvas.drawLine(0f, r * 0.3f, 0f, r * 0.4f, mouthPaint)
        val smilePath = Path()
        smilePath.moveTo(-r * 0.27f, r * 0.4f)
        smilePath.cubicTo(-r * 0.1f, r * 0.56f, r * 0.1f, r * 0.56f, r * 0.27f, r * 0.4f)
        canvas.drawPath(smilePath, mouthPaint)

        // Tongue (happy panting)
        if (showTongue) {
            val bob = sin(animProgress * Math.PI.toFloat() * 5) * 4f
            canvas.drawOval(-r * 0.19f, r * 0.42f + bob, r * 0.19f, r * 0.76f + bob, tonguePaint)
            canvas.drawLine(0f, r * 0.44f + bob, 0f, r * 0.74f + bob, tongueCenterPaint)
        }

        canvas.restore()
    }

    private fun drawEar(canvas: Canvas, ox: Float, oy: Float, side: Int) {
        canvas.save()
        canvas.translate(ox, oy)
        val s = side.toFloat()
        val earPath = Path()
        earPath.moveTo(0f, 0f)
        earPath.cubicTo(s * 28f, -52f, s * 50f, -38f, s * 34f, 12f)
        earPath.cubicTo(s * 22f, 32f, s * 6f, 16f, 0f, 0f)
        canvas.drawPath(earPath, darkFurPaint)
        canvas.restore()
    }

    private fun drawTail(canvas: Canvas, ox: Float, oy: Float, angle: Float) {
        canvas.save()
        canvas.translate(ox, oy)
        canvas.rotate(angle)
        val tailPath = Path()
        tailPath.moveTo(0f, 0f)
        tailPath.cubicTo(18f, -26f, 34f, -58f, 18f, -85f)
        canvas.drawPath(tailPath, tailPaint)
        canvas.drawCircle(18f, -85f, 13f, creamPaint)
        canvas.restore()
    }

    // ── Overlay effects ─────────────────────────────────────────────────────────

    private fun drawHearts(canvas: Canvas, cx: Float, groundY: Float) {
        val time = (frameTime % 2800) / 2800f
        for (i in 0..2) {
            val phase = (time + i * 0.33f) % 1f
            val hx = cx + (i - 1) * 68f * dogScale
            val hy = groundY - 195f * dogScale - phase * 140f * dogScale
            heartPaint.alpha = (255 * (1f - phase)).toInt()
            val hs = 15f * dogScale * (1f - phase * 0.45f)
            drawHeart(canvas, hx, hy, hs)
        }
    }

    private fun drawHeart(canvas: Canvas, cx: Float, cy: Float, size: Float) {
        val path = Path()
        path.moveTo(cx, cy + size * 0.25f)
        path.cubicTo(cx, cy - size * 0.35f, cx - size, cy - size * 0.35f, cx - size, cy + size * 0.1f)
        path.cubicTo(cx - size, cy + size * 0.7f, cx, cy + size * 1.4f, cx, cy + size * 1.5f)
        path.cubicTo(cx, cy + size * 1.4f, cx + size, cy + size * 0.7f, cx + size, cy + size * 0.1f)
        path.cubicTo(cx + size, cy - size * 0.35f, cx, cy - size * 0.35f, cx, cy + size * 0.25f)
        canvas.drawPath(path, heartPaint)
    }

    private fun drawSparkles(canvas: Canvas, cx: Float, groundY: Float) {
        val time = (frameTime % 1400) / 1400f
        val positions = listOf(-128f to -115f, 135f to -78f, -145f to -205f, 148f to -185f)
        positions.forEachIndexed { i, (dx, dy) ->
            val phase = (time + i * 0.25f) % 1f
            val s = sin(phase * Math.PI.toFloat())
            sparklePaint.alpha = (210 * s).toInt()
            sparkleCrossPaint.alpha = sparklePaint.alpha
            val sx = cx + dx * dogScale
            val sy = groundY + dy * dogScale
            val sr = 7f * dogScale * s
            canvas.drawCircle(sx, sy, sr, sparklePaint)
            canvas.drawLine(sx - sr * 1.6f, sy, sx + sr * 1.6f, sy, sparkleCrossPaint)
            canvas.drawLine(sx, sy - sr * 1.6f, sx, sy + sr * 1.6f, sparkleCrossPaint)
        }
    }

    private fun drawLabel(canvas: Canvas, cx: Float, y: Float) {
        val hw = width * 0.43f
        canvas.drawRoundRect(
            cx - hw, y - labelTextPaint.textSize - 18f,
            cx + hw, y + subtitlePaint.textSize + 18f,
            26f, 26f, labelBgPaint
        )
        canvas.drawText(currentTrick.label, cx, y, labelTextPaint)
        canvas.drawText("Good dog!  ★ ★ ★", cx, y + subtitlePaint.textSize + 6f, subtitlePaint)
    }

    // ── Animation lifecycle ─────────────────────────────────────────────────────

    fun startAnimation() {
        tailAnimator?.cancel()
        tailAnimator = ValueAnimator.ofFloat(-1f, 1f).apply {
            duration = 240
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = LinearInterpolator()
            addUpdateListener { tailWag = it.animatedValue as Float; invalidate() }
            start()
        }
        startNextTrick()
    }

    private fun startNextTrick() {
        currentTrick = tricks[trickIndex]
        trickIndex = (trickIndex + 1) % tricks.size
        mainAnimator?.cancel()
        mainAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2800
            interpolator = LinearInterpolator()
            addUpdateListener { animProgress = it.animatedValue as Float }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    postDelayed({ startNextTrick() }, 550)
                }
            })
            start()
        }
    }

    fun stopAnimation() {
        mainAnimator?.cancel()
        tailAnimator?.cancel()
        mainAnimator = null
        tailAnimator = null
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }
}
