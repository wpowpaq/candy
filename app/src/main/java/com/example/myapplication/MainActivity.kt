package com.example.myapplication
import android.content.Intent import android.os.Bundle import android.widget.Button import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val levelsButton = findViewById<Button>(R.id.levelsButton)

        levelsButton.setOnClickListener {
            val intent = Intent(this, levels::class.java)
            startActivity(intent)
        }
    }
}