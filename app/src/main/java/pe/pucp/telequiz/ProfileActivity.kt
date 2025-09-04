package pe.pucp.telequiz

import android.graphics.Color
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scrollView = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }
        scrollView.addView(layout)
        setContentView(scrollView)


        val tvName = TextView(this).apply {
            text = "Jugador: ${ProfileManager.playerName}"
            textSize = 20f
            setTextColor(Color.BLACK)
        }
        layout.addView(tvName)


        val tvGames = TextView(this).apply {
            text = "Partidas jugadas: ${ProfileManager.gameHistory.size}"
            textSize = 18f
            setTextColor(Color.DKGRAY)
        }
        layout.addView(tvGames)


        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        ProfileManager.gameHistory.forEach { game ->
            val tv = TextView(this).apply {
                val start = sdf.format(Date(game.startTime))
                val duration = if (game.endTime != null) {
                    val seconds = (game.endTime!! - game.startTime) / 1000
                    "$seconds s"
                } else {
                    "En curso..."
                }
                val scoreText = game.score?.toString() ?: "-"

                text = "Inicio: $start | Puntaje: $scoreText | Duración: $duration"


                when {
                    game.canceled -> setTextColor(Color.parseColor("#FFA500")) // naranja
                    game.endTime == null -> setTextColor(Color.MAGENTA) // en curso
                    (game.score ?: 0) > 0 -> setTextColor(Color.GREEN)
                    (game.score ?: 0) < 0 -> setTextColor(Color.RED)
                    else -> setTextColor(Color.GRAY)
                }
            }
            layout.addView(tv)
        }
    }
}
