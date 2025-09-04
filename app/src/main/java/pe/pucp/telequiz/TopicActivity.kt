package pe.pucp.telequiz

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class TopicActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_topic)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val userName = ProfileManager.playerName
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        tvWelcome.text = "Bienvenido $userName"

        val btnNetworks = findViewById<Button>(R.id.btnNetworks)
        val btnCyber = findViewById<Button>(R.id.btnCyber)
        val btnMicro = findViewById<Button>(R.id.btnMicro)

        btnNetworks.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java)
            intent.putExtra("TOPIC", "Redes")
            startActivity(intent)
        }

        btnCyber.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java)
            intent.putExtra("TOPIC", "Ciberseguridad")
            startActivity(intent)
        }

        btnMicro.setOnClickListener {
            val intent = Intent(this, QuizActivity::class.java)
            intent.putExtra("TOPIC", "Microondas")
            startActivity(intent)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_top, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_profile -> {
                val intent = Intent(this, ProfileActivity::class.java)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
