
package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val startButton = findViewById<Button>(R.id.startButton)
        val levelsButton = findViewById<Button>(R.id.levelsButton)
        val settingsButton = findViewById<Button>(R.id.settingsButton)
        val recordsButton = findViewById<Button>(R.id.recordsButton)

        // Кнопка «Играть» запускает первый уровень
        startButton.setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("LEVEL", 1)
            startActivity(intent)
        }

        // Кнопка «Уровни»
        levelsButton.setOnClickListener {
            val intent = Intent(this, levels::class.java)
            startActivity(intent)
        }

        // Кнопка «Настройки»
        settingsButton.setOnClickListener {
            val intent = Intent(this, NastrActivity::class.java)
            startActivity(intent)
        }

        // Кнопка «Рекорды»
        recordsButton.setOnClickListener {
            val intent = Intent(this, RecordActivity::class.java)
            startActivity(intent)
        }
    }
}
