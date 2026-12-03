package com.crosshair.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.SweepGradient
import android.view.View
import kotlin.math.ceil

/** Shared drawing code used by both the overlay and the in-app preview. */
object CrosshairRenderer {

    /** Side length in px of a square that fully contains the crosshair. */
    fun boundsPx(s: CrosshairSettings, density: Float): Int {
        val extent = maxOf(s.size, s.thickness * 2f) + s.thickness * 2f
        return ceil(extent * density).toInt() + 4
    }

    fun draw(canvas: Canvas, cx: Float, cy: Float, s: CrosshairSettings, density: Float, alpha: Float, paint: Paint) {
        val half = s.size * density / 2f
        val t = s.thickness * density
        paint.reset()
        paint.isAntiAlias = true
        paint.color = s.color
        paint.alpha = (alpha * 255).toInt().coerceIn(0, 255)

        fun dot() {
            paint.style = Paint.Style.FILL
            canvas.drawCircle(cx, cy, t, paint)
        }

        fun ring() {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = t
            canvas.drawCircle(cx, cy, (half - t / 2f).coerceAtLeast(t / 2f), paint)
        }

        fun plus(gap: Float) {
            paint.style = Paint.Style.FILL
            val h = t / 2f
            if (gap <= 0f) {
                // Non-overlapping rects so translucent paint doesn't double up in the centre.
                canvas.drawRect(cx - half, cy - h, cx + half, cy + h, paint)
                canvas.drawRect(cx - h, cy - half, cx + h, cy - h, paint)
                canvas.drawRect(cx - h, cy + h, cx + h, cy + half, paint)
            } else {
                canvas.drawRect(cx - half, cy - h, cx - gap, cy + h, paint)
                canvas.drawRect(cx + gap, cy - h, cx + half, cy + h, paint)
                canvas.drawRect(cx - h, cy - half, cx + h, cy - gap, paint)
                canvas.drawRect(cx - h, cy + gap, cx + h, cy + half, paint)
            }
        }

        when (s.style) {
            CrosshairStyle.DOT -> dot()
            CrosshairStyle.PLUS -> plus(0f)
            CrosshairStyle.PLUS_GAP -> plus(maxOf(half * 0.35f, t))
            CrosshairStyle.CIRCLE -> ring()
            CrosshairStyle.CIRCLE_DOT -> { ring(); dot() }
            CrosshairStyle.GLASS_DONUT -> glassDonut(canvas, cx, cy, half, t, s.color, alpha, s.glassClarity, density, paint)
        }
    }

    private val path = Path()
    private val IRIDESCENT = intArrayOf(
        0x99FFFFFF.toInt(), 0x99FFB3E0.toInt(), 0x99B3C7FF.toInt(), 0x99D2B3FF.toInt(), 0x99FFFFFF.toInt(),
    )
    private val oval = RectF()

    /**
     * Thick ring rendered as clear glass: a faint tinted body, thin 1dp iridescent outer rim, softer inner rim and a subtle
     * top-left specular arc. No dark shading or blur. [clarity] 0..1 controls how see-through it is.
     */
    private fun glassDonut(canvas: Canvas, cx: Float, cy: Float, outerR: Float, t: Float, color: Int, alpha: Float, clarity: Float, density: Float, paint: Paint) {
        val w = (t * 3f).coerceIn(2f, outerR * 0.8f)
        val r = outerR - w
        val mid = (outerR + r) / 2f
        val c = clarity.coerceIn(0f, 1f)
        val layer = if (alpha < 1f) canvas.saveLayerAlpha(cx - outerR - 2, cy - outerR - 2, cx + outerR + 2, cy + outerR + 2, (alpha * 255).toInt()) else -1

        path.reset()
        path.fillType = Path.FillType.EVEN_ODD
        path.addCircle(cx, cy, outerR, Path.Direction.CW)
        path.addCircle(cx, cy, r, Path.Direction.CW)

        paint.reset()
        paint.isAntiAlias = true

        // 1. Nearly see-through tinted body (~30% at clarity 0, ~5% at clarity 1; ~11% default).
        paint.style = Paint.Style.FILL
        paint.color = withAlpha(lighten(color, 0.3f), 0.30f - 0.25f * c)
        canvas.drawPath(path, paint)

        // 2. Thin 1dp rims: bright outer, softer inner.
        val rim = density.coerceAtLeast(1f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = rim
        // Outer rim: white ~60% with a faint pink/blue/purple iridescent sweep.
        paint.color = Color.WHITE
        paint.shader = SweepGradient(cx, cy, IRIDESCENT, null)
        canvas.drawCircle(cx, cy, outerR - rim / 2f, paint)
        paint.shader = null
        paint.color = withAlpha(Color.WHITE, 0.30f)
        canvas.drawCircle(cx, cy, r + rim / 2f, paint)

        // 3. Subtle top-left specular arc.
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = (w * 0.15f).coerceAtLeast(rim)
        paint.color = withAlpha(Color.WHITE, 0.45f)
        oval.set(cx - mid, cy - mid, cx + mid, cy + mid)
        canvas.drawArc(oval, 200f, 40f, false, paint)

        paint.strokeCap = Paint.Cap.BUTT
        if (layer >= 0) canvas.restoreToCount(layer)
    }

    private fun withAlpha(c: Int, a: Float): Int = (c and 0x00FFFFFF) or ((a * 255).toInt().coerceIn(0, 255) shl 24)

    private fun lighten(c: Int, f: Float): Int {
        fun ch(v: Int) = (v + (255 - v) * f).toInt()
        return Color.rgb(ch(Color.red(c)), ch(Color.green(c)), ch(Color.blue(c)))
    }
}

/** View hosted inside the overlay window. Window-level alpha handles opacity. */
class CrosshairView(context: Context) : View(context) {
    init { setWillNotDraw(false) }

    private val paint = Paint()
    var settings: CrosshairSettings = CrosshairSettings()
        set(value) { if (field != value) { field = value; invalidate() } }

    override fun onDraw(canvas: Canvas) {
        CrosshairRenderer.draw(
            canvas, width / 2f, height / 2f, settings,
            resources.displayMetrics.density, alpha = 1f, paint = paint,
        )
    }
}
