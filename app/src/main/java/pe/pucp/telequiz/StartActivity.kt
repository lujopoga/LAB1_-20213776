package pe.pucp.telequiz

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class StartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_start)

        val editTextName = findViewById<EditText>(R.id.editTextName)
        val btnEnter = findViewById<Button>(R.id.btnEnter)

        btnEnter.setOnClickListener {
            val userName = editTextName.text.toString().trim()

            if (userName.isNotEmpty()) {


                ProfileManager.playerName = userName


                if (ProfileManager.appStartTime == 0L) {
                    ProfileManager.appStartTime = System.currentTimeMillis()
                }


                val intent = Intent(this, TopicActivity::class.java)
                intent.putExtra("USER_NAME", userName)
                startActivity(intent)

            } else {
                editTextName.error = "Ingresa tu nombre"
                Toast.makeText(this, "Debes ingresar tu nombre", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
