
package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class RecordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.record)

        val preferences =
            getSharedPreferences("game_records", MODE_PRIVATE)

        val scores = preferences.getString("scores", "")
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.mapNotNull { it.toIntOrNull() }
            ?: emptyList()

        val record1 = findViewById<TextView>(R.id.record1)
        val record2 = findViewById<TextView>(R.id.record2)
        val record3 = findViewById<TextView>(R.id.record3)

        record1.text = "🥇      1 место                         ${scores.getOrNull(0) ?: 0}"
        record2.text = "🥈      2 место                         ${scores.getOrNull(1) ?: 0}"
        record3.text = "🥉      3 место                         ${scores.getOrNull(2) ?: 0}"

        findViewById<Button>(R.id.backButton1).setOnClickListener {
            finish()
        }
    }
}
