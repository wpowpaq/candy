package com.example.myapplication
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
class levels : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_levels)

        val level1Button = findViewById<Button>(R.id.level1Button)
        val level2Button = findViewById<Button>(R.id.level2Button)
        val level3Button = findViewById<Button>(R.id.level3Button)

        level1Button.setOnClickListener {
            startGame(1)
        }

        level2Button.setOnClickListener {
            startGame(2)
        }

        level3Button.setOnClickListener {
            startGame(3)
        }

        val backButton = findViewById<Button>(R.id.backButton)

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun startGame(level: Int) {
        val intent = Intent(this, GameActivity::class.java)
        intent.putExtra("LEVEL", level)
        startActivity(intent)
    }
}