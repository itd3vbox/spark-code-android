package com.infinitesparkbox.sparkcode

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.core.content.ContextCompat

class ZeroLoadingView(context: Context) : SurfaceView(context), SurfaceHolder.Callback {

    private val paintLine = Paint()
    private val paintBorder = Paint()
    private val paintBackgroundColor: Int = ContextCompat.getColor(context, R.color.color_4)
    private val paintLineColor: Int = ContextCompat.getColor(context, R.color.color_5)

    private var isAnimating = false
    private var animationProgress = 0L // pour texte et logo2

    private var offsetX = 0f
    private var offsetY = 0f
    private var lastTouchX = 0f
    private var lastTouchY = 0f

    private var surfaceReady = false

    init {
        holder.addCallback(this)

        paintLine.color = paintLineColor
        paintLine.strokeWidth = 1f
        paintLine.alpha = (0.8f * 255).toInt()
        paintLine.isAntiAlias = true

        paintBorder.color = paintLineColor
        paintBorder.style = Paint.Style.STROKE
        paintBorder.strokeWidth = 1f
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true

        animationThread?.interrupt()
        animationThread = null
        isAnimating = false

        post {
            drawAll()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        drawAll()
    }

    private var animationThread: Thread? = null

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        animationThread?.interrupt()
        animationThread = null
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isAnimating) return true

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                lastTouchY = event.y
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - lastTouchX
                val dy = event.y - lastTouchY

                offsetX += dx
                offsetY += dy

                lastTouchX = event.x
                lastTouchY = event.y

                updateGridPosition()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun updateGridPosition() {
        val w = width
        val h = height
        val rectSize = 300
        val rectLeft = (w - rectSize) / 2f
        val rectTop = (h - rectSize) / 2f

        safeLockCanvas { canvas ->
            canvas.drawColor(paintBackgroundColor)
            drawGrid(canvas, w, h)
            drawImage1(canvas, rectLeft, rectTop, rectSize)
            drawImage2(canvas, rectLeft, rectTop, rectSize)
            drawLogoText(canvas, rectLeft, rectTop, rectSize)
        }
    }

    private fun startDrawLoop() {
        post(object : Runnable {
            override fun run() {
                val canvas = holder.lockCanvas()
                canvas?.let {
                    // draw ...
                    holder.unlockCanvasAndPost(it)
                }
                animationProgress += 16 // ~60fps

                postDelayed(this, 16)
            }
        })
    }

    private val drawingLock = Any()

    private fun safeLockCanvas(block: (Canvas) -> Unit) {
        if (!surfaceReady || !holder.surface.isValid) return

        synchronized(drawingLock) {
            var canvas: Canvas? = null

            try {
                canvas = holder.lockCanvas()
                if (canvas != null && surfaceReady) {
                    block(canvas)
                }
            } catch (e: Exception) {
                return
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Exception) {}
                }
            }
        }
    }
    private fun drawAll() {
        val w = width
        val h = height
        if (w == 0 || h == 0) return

        val rectSize = 300
        val rectLeft = (w - rectSize) / 2f
        val rectTop = (h - rectSize) / 2f

        safeLockCanvas { canvas ->
            canvas.drawColor(paintBackgroundColor)
            drawGrid(canvas, w, h)
            drawImage1(canvas, rectLeft, rectTop, rectSize)
        }

        if (isAnimating) return

        isAnimating = true

        Thread {
            Thread.sleep(1000)

            safeLockCanvas { canvas ->
                canvas.drawColor(paintBackgroundColor)
                drawGrid(canvas, w, h)
                drawImage1(canvas, rectLeft, rectTop, rectSize)
                drawImage2(canvas, rectLeft, rectTop, rectSize)
            }

            drawLogoTextAnimated(rectLeft, rectTop, rectSize)

        }.start()
    }
    private fun drawGrid(canvas: Canvas, w: Int, h: Int) {
        val gridSize = 200

        val centerX = w / 2f
        val centerY = h / 2f

        val startX = centerX + (offsetX % gridSize)
        val startY = centerY + (offsetY % gridSize)

        var x = startX
        while (x < w) {
            canvas.drawLine(x, 0f, x, h.toFloat(), paintLine)
            x += gridSize
        }
        x = startX - gridSize
        while (x > 0) {
            canvas.drawLine(x, 0f, x, h.toFloat(), paintLine)
            x -= gridSize
        }

        var y = startY
        while (y < h) {
            canvas.drawLine(0f, y, w.toFloat(), y, paintLine)
            y += gridSize
        }
        y = startY - gridSize
        while (y > 0) {
            canvas.drawLine(0f, y, w.toFloat(), y, paintLine)
            y -= gridSize
        }

        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paintBorder)
    }

    private fun drawImage1(canvas: Canvas, rectLeft: Float, rectTop: Float, rectSize: Int) {
        val logoOriginal = BitmapFactory.decodeResource(resources, R.drawable.logo_1)
        val scale = rectSize.toFloat() / maxOf(logoOriginal.width, logoOriginal.height)
        val logo = Bitmap.createScaledBitmap(
            logoOriginal,
            (logoOriginal.width * scale).toInt(),
            (logoOriginal.height * scale).toInt(),
            true
        )
        val x = rectLeft + (rectSize - logo.width) / 2f
        val y = rectTop + (rectSize - logo.height) / 2f
        canvas.drawRect(rectLeft, rectTop, rectLeft + rectSize, rectTop + rectSize, paintBorder)
        canvas.drawBitmap(logo, x, y, null)
    }

    private fun drawImage2(canvas: Canvas, rectLeft: Float, rectTop: Float, rectSize: Int) {
        val logoOriginal = BitmapFactory.decodeResource(resources, R.drawable.logo_2)
        val scale = rectSize.toFloat() / maxOf(logoOriginal.width, logoOriginal.height)
        val logo = Bitmap.createScaledBitmap(
            logoOriginal,
            (logoOriginal.width * scale).toInt(),
            (logoOriginal.height * scale).toInt(),
            true
        )
        val x = rectLeft + (rectSize - logo.width) / 2f
        val y = rectTop + (rectSize - logo.height) / 2f
        canvas.drawRect(rectLeft, rectTop, rectLeft + rectSize, rectTop + rectSize, paintBorder)
        canvas.drawBitmap(logo, x, y, null)
    }

    private fun drawLogoText(canvas: Canvas, rectLeft: Float, rectTop: Float, rectSize: Int) {
        val paintText = Paint().apply {
            color = ContextCompat.getColor(context, R.color.color_5)
            textSize = 80f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        val centerX = rectLeft + rectSize / 2f
        val textY = rectTop + rectSize + 100f

        canvas.drawText("SPARK CODE", centerX, textY, paintText)
    }

    private fun drawLogoText(canvas: Canvas, rectLeft: Float, rectTop: Float, rectSize: Int, partialText: String) {
        val paintText = android.graphics.Paint().apply {
            color = androidx.core.content.ContextCompat.getColor(context, R.color.color_5)
            textSize = 80f
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
        }
        val centerX = rectLeft + rectSize / 2f
        val textY = rectTop + rectSize + 100f
        canvas.drawText(partialText, centerX, textY, paintText)
    }

    private fun drawLogoTextAnimated(rectLeft: Float, rectTop: Float, rectSize: Int) {
        animationThread = Thread {
            try {
                val text = "SPARK CODE"
                val paintText = Paint().apply {
                    color = ContextCompat.getColor(context, R.color.color_5)
                    textSize = 80f
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                }
                val centerX = rectLeft + rectSize / 2f
                val textY = rectTop + rectSize + 100f
                var showLogo2 = true

                for (i in 1..text.length) {
                    if (!surfaceReady) return@Thread

                    val partialText = text.substring(0, i)
                    showLogo2 = i % 20 != 0 || showLogo2

                    safeLockCanvas { canvas ->
                        canvas.drawColor(paintBackgroundColor)
                        drawGrid(canvas, width, height)
                        drawImage1(canvas, rectLeft, rectTop, rectSize)
                        if (showLogo2) drawImage2(canvas, rectLeft, rectTop, rectSize)
                        canvas.drawText(partialText, centerX, textY, paintText)
                    }

                    Thread.sleep(60)
                }

                if (surfaceReady) {
                    safeLockCanvas { canvas ->
                        canvas.drawColor(paintBackgroundColor)
                        drawGrid(canvas, width, height)
                        drawImage1(canvas, rectLeft, rectTop, rectSize)
                        drawImage2(canvas, rectLeft, rectTop, rectSize)
                        canvas.drawText(text, centerX, textY, paintText)
                    }
                }

            } catch (e: InterruptedException) {
            } finally {
                isAnimating = false
            }
        }
        animationThread?.start()
    }
}