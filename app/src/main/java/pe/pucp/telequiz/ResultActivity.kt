package pe.pucp.telequiz

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val score = intent.getIntExtra("FINAL_SCORE", 0)

        val tvFinalScore = findViewById<TextView>(R.id.tvFinalScore)
        tvFinalScore.text = "Tu puntaje final fue: $score"


        if (score >= 0) {
            tvFinalScore.setTextColor(Color.GREEN)
        } else {
            tvFinalScore.setTextColor(Color.RED)
        }


        val btnPlayAgain = findViewById<Button>(R.id.btnPlayAgain)
        btnPlayAgain.setOnClickListener {
            val intent = Intent(this, TopicActivity::class.java)
            startActivity(intent)
            finish()
        }


        val btnProfile = findViewById<Button>(R.id.btnProfile)
        btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
