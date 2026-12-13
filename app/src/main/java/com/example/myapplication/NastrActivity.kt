
package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity

class NastrActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.nastr)

        val preferences = getSharedPreferences("game_settings", MODE_PRIVATE)

        val speedGroup = findViewById<RadioGroup>(R.id.speedGroup)
        val backButton = findViewById<Button>(R.id.backButton)

        // Восстанавливаем выбранную скорость
        val savedSpeed = preferences.getString("fall_speed", "normal")

        val selectedId = when (savedSpeed) {
            "slow" -> R.id.speedSlow
            "fast" -> R.id.speedFast
            else -> R.id.speedNormal
        }

        speedGroup.check(selectedId)

        // Сохраняем новый выбор скорости
        speedGroup.setOnCheckedChangeListener { _, checkedId ->

            val speed = when (checkedId) {
                R.id.speedSlow -> "slow"
                R.id.speedFast -> "fast"
                else -> "normal"
            }

            preferences.edit()
                .putString("fall_speed", speed)
                .apply()
        }

        backButton.setOnClickListener {
            finish()
        }
    }
}
