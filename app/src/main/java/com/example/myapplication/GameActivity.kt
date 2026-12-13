
package com.example.myapplication

import android.os.Bundle
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.ImageView
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    private var currentLevel = 1
    private var score = 0
    private var isGameRunning = false
    private var lastSpawnTime = 0L
    private var savedBasketX = -1f

    // Множитель скорости падения
    private var fallSpeedMultiplier = 1f

    private lateinit var scoreText: TextView
    private lateinit var gameArea: FrameLayout
    private lateinit var basketImage: ImageView

    private val handler = Handler(Looper.getMainLooper())

    private data class FallingItem(
        val view: View,
        val isBomb: Boolean,
        val speed: Float
    )

    private val fallingItems = mutableListOf<FallingItem>()

    private fun dp(value: Float): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private val gameLoop = object : Runnable {
        override fun run() {

            if (!isGameRunning) return

            val currentTime = System.currentTimeMillis()

            if (currentTime - lastSpawnTime >= 900) {
                spawnItem()
                lastSpawnTime = currentTime
            }

            val iterator = fallingItems.iterator()

            while (iterator.hasNext()) {

                val item = iterator.next()

                item.view.y += item.speed

                val basketLeft = basketImage.x
                val basketRight = basketLeft + basketImage.width

                val basketTop = basketImage.y
                val basketBottom = basketTop + basketImage.height

                val itemLeft = item.view.x
                val itemRight = itemLeft + item.view.width

                val itemTop = item.view.y
                val itemBottom = itemTop + item.view.height

                val collision =
                    itemRight > basketLeft &&
                            itemLeft < basketRight &&
                            itemBottom > basketTop &&
                            itemTop < basketBottom

                if (collision) {

                    if (item.isBomb) {
                        endGame()
                        return
                    } else {
                        score++
                        scoreText.text =
                            "Уровень: $currentLevel | Очки: $score"
                    }

                    gameArea.removeView(item.view)
                    iterator.remove()

                } else if (itemTop > gameArea.height) {

                    gameArea.removeView(item.view)
                    iterator.remove()
                }
            }

            handler.postDelayed(this, 16)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_games)

        // Загружаем сохранённую скорость
        val settings = getSharedPreferences(
            "game_settings",
            MODE_PRIVATE
        )

        fallSpeedMultiplier = when (
            settings.getString("fall_speed", "normal")
        ) {
            "slow" -> 0.6f
            "fast" -> 1.5f
            else -> 1f
        }

        currentLevel = savedInstanceState?.getInt("level")
            ?: intent.getIntExtra("LEVEL", 1)

        score = savedInstanceState?.getInt("score") ?: 0

        savedBasketX = savedInstanceState?.getFloat("basketX") ?: -1f

        scoreText = findViewById(R.id.scoreText)
        gameArea = findViewById(R.id.gameArea)
        basketImage = findViewById(R.id.basketImage)

        scoreText.text = "Уровень: $currentLevel | Очки: $score"

        // Управление корзинкой
        gameArea.setOnTouchListener { _, event ->

            when (event.action) {

                MotionEvent.ACTION_DOWN,
                MotionEvent.ACTION_MOVE -> {

                    val newX = event.x - basketImage.width / 2f

                    basketImage.x = newX.coerceIn(
                        0f,
                        (gameArea.width - basketImage.width).toFloat()
                    )
                }
            }

            true
        }

        // Восстановление объектов после поворота
        gameArea.post {

            if (savedBasketX >= 0f) {
                basketImage.x = savedBasketX.coerceIn(
                    0f,
                    (gameArea.width - basketImage.width).toFloat()
                )
            }

            if (savedInstanceState != null) {

                val xs = savedInstanceState.getFloatArray("itemXs")
                    ?: floatArrayOf()

                val ys = savedInstanceState.getFloatArray("itemYs")
                    ?: floatArrayOf()

                val speeds = savedInstanceState.getFloatArray("itemSpeeds")
                    ?: floatArrayOf()

                val bombs = savedInstanceState.getBooleanArray("itemBombs")
                    ?: booleanArrayOf()

                for (i in xs.indices) {
                    if (i < ys.size && i < speeds.size && i < bombs.size) {
                        createItem(bombs[i], xs[i], ys[i], speeds[i])
                    }
                }
            }

            isGameRunning = true
            lastSpawnTime = System.currentTimeMillis()
            handler.post(gameLoop)
        }

        findViewById<Button>(R.id.finishButton).setOnClickListener {
            showResult()
        }
    }

    // Создание конфеты или бомбы
    private fun spawnItem() {

        val isBomb = Random.nextFloat() < 0.3f
        val size = dp(50f)

        val maxX = (gameArea.width - size).coerceAtLeast(0)
        val startX = Random.nextInt(maxX + 1).toFloat()

        // Скорость зависит от уровня и настроек
        val speed = dp(
            (4f + currentLevel * 1.5f +
                    Random.nextFloat() * 2f) * fallSpeedMultiplier
        ).toFloat()

        createItem(isBomb, startX, -size.toFloat(), speed)
    }

    // Создание объекта с заданными координатами
    private fun createItem(
        isBomb: Boolean,
        x: Float,
        y: Float,
        speed: Float
    ) {

        val size = dp(50f)

        val view: View

        if (isBomb) {

            val bomb = ImageView(this)
            bomb.setImageResource(R.drawable.bomb)
            bomb.scaleType = ImageView.ScaleType.FIT_CENTER
            bomb.contentDescription = "Бомбочка"

            view = bomb

        } else {

            val candy = TextView(this)
            candy.text = "🍬"
            candy.textSize = 36f
            candy.gravity = Gravity.CENTER

            view = candy
        }

        view.isClickable = false
        view.isFocusable = false

        val params = FrameLayout.LayoutParams(size, size)
        params.gravity = Gravity.TOP or Gravity.LEFT

        gameArea.addView(view, params)

        view.x = x
        view.y = y

        fallingItems.add(
            FallingItem(view, isBomb, speed)
        )
    }

    private fun endGame() {
        showResult()
    }

    private fun showResult() {

        if (!isGameRunning) return

        isGameRunning = false
        handler.removeCallbacks(gameLoop)

        val resultIntent = Intent(this, ResultActivity::class.java)

        resultIntent.putExtra("SCORE", score)
        resultIntent.putExtra("LEVEL", currentLevel)

        startActivity(resultIntent)
        finish()
    }

    // Сохранение состояния игры
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putInt("level", currentLevel)
        outState.putInt("score", score)
        outState.putFloat("basketX", basketImage.x)

        outState.putFloatArray(
            "itemXs",
            fallingItems.map { it.view.x }.toFloatArray()
        )

        outState.putFloatArray(
            "itemYs",
            fallingItems.map { it.view.y }.toFloatArray()
        )

        outState.putFloatArray(
            "itemSpeeds",
            fallingItems.map { it.speed }.toFloatArray()
        )

        outState.putBooleanArray(
            "itemBombs",
            fallingItems.map { it.isBomb }.toBooleanArray()
        )
    }

    override fun onDestroy() {
        isGameRunning = false
        handler.removeCallbacks(gameLoop)
        super.onDestroy()
    }
}
