package com.androidaccelerator.p05.ch05

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

/** A small chart: a line, and a gradient below it. Everything is prepared before onDraw(). */
class SparklineView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3 * resources.displayMetrics.density
        strokeJoin = Paint.Join.ROUND
        color = BLUE
    }
    private val area = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePath = Path()
    private val areaPath = Path()
    private val toView = Matrix()

    var values: List<Float> = emptyList()
        set(value) {
            field = value
            rebuild()
            invalidate()
        }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        area.shader = LinearGradient(0f, 0f, 0f, h.toFloat(), BLUE, BLUE and 0x00FFFFFF, Shader.TileMode.CLAMP)
        rebuild()
    }

    private fun rebuild() {
        linePath.rewind()                                  // empties the path, and keeps its memory
        areaPath.rewind()
        if (values.size < 2 || width == 0) return
        values.forEachIndexed { i, v -> if (i == 0) linePath.moveTo(0f, v) else linePath.lineTo(i.toFloat(), v) }

        // From "value 0 to 1, going up" to "pixels, going down"
        val inset = line.strokeWidth / 2
        toView.setScale(width.toFloat() / (values.size - 1), -(height - 2 * inset))
        toView.postTranslate(0f, height - inset)
        linePath.transform(toView)

        areaPath.set(linePath)
        areaPath.lineTo(width.toFloat(), height.toFloat())
        areaPath.lineTo(0f, height.toFloat())
        areaPath.close()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawPath(areaPath, area)
        canvas.drawPath(linePath, line)
    }

    private companion object {
        const val BLUE = 0xFF1D4ED8.toInt()
    }
}
