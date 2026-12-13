
package com.example.myapplication

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.result)

        val score = intent.getIntExtra("SCORE", 0)
        val level = intent.getIntExtra("LEVEL", 1)

        findViewById<TextView>(R.id.resultScore).text =
            "$score очков"

        // Получаем сохранённые результаты
        val preferences =
            getSharedPreferences("game_records", MODE_PRIVATE)

        val scores = preferences.getString("scores", "")
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.mapNotNull { it.toIntOrNull() }
            ?.toMutableList() ?: mutableListOf()

        // Добавляем новый результат
        scores.add(score)

        // Сортируем и оставляем три лучших
        val topScores = scores
            .sortedDescending()
            .take(3)

        // Сохраняем результаты
        preferences.edit()
            .putString("scores", topScores.joinToString(","))
            .apply()

        findViewById<Button>(R.id.retryButton).setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("LEVEL", level)
            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.resultMenuButton).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }
}
