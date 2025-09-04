package pe.pucp.telequiz

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.addCallback



class QuizActivity : AppCompatActivity() {

    private lateinit var topic: String
    private var currentIndex = 0
    private var totalScore = 0
    private var streak = 0

    private lateinit var questions: MutableList<Question>
    private val answered = mutableMapOf<Int, Int>()
    private val scorePerQuestion = mutableMapOf<Int, Int>()
    private val hintUsedFor = mutableSetOf<Int>()
    private var hintsLeft = 3


    private var currentGameIndex = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        topic = intent.getStringExtra("TOPIC") ?: "General"


        val game = GameResult(
            playerName = ProfileManager.playerName,
            startTime = System.currentTimeMillis()
        )
        ProfileManager.gameHistory.add(game)
        currentGameIndex = ProfileManager.gameHistory.lastIndex

        onBackPressedDispatcher.addCallback(this) {
            if (currentGameIndex >= 0 && currentGameIndex < ProfileManager.gameHistory.size) {
                val game = ProfileManager.gameHistory[currentGameIndex]
                if (game.endTime == null) {
                    game.endTime = System.currentTimeMillis()
                    game.canceled = true
                }
            }
            finish()
        }

        questions = getQuestionsForTopic(topic).shuffled().take(7).toMutableList()

        findViewById<TextView>(R.id.tvTopic).text = topic
        findViewById<TextView>(R.id.tvScore).text = "Puntaje: $totalScore"

        findViewById<Button>(R.id.btnPrevious).setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                loadQuestion()
            }
        }

        findViewById<Button>(R.id.btnNext).setOnClickListener {
            if (currentIndex < questions.size - 1) {
                currentIndex++
                loadQuestion()
            } else {
                showFinalScore()
            }
        }

        findViewById<Button>(R.id.btnHint).setOnClickListener {
            useHint()
        }

        loadQuestion()
    }

    private fun loadQuestion() {
        val q = questions[currentIndex]
        findViewById<TextView>(R.id.tvQuestion).text = "${currentIndex + 1}. ${q.text}"
        findViewById<TextView>(R.id.tvScore).text = "Puntaje: $totalScore"

        val optionButtons = listOf<Button>(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3),
            findViewById(R.id.btnOption4)
        )


        optionButtons.forEach { btn ->
            btn.isEnabled = true
            btn.setBackgroundColor(Color.LTGRAY)
        }

        val shuffledOptions = q.options.shuffled()
        optionButtons.forEachIndexed { index, btn ->
            btn.text = shuffledOptions[index]

            btn.setOnClickListener {
                if (answered.containsKey(currentIndex)) return@setOnClickListener

                val selected = btn.text.toString()
                val correctAnswer = q.options[q.correctAnswer]
                var points = 0

                if (selected == correctAnswer) {
                    points = if (streak >= 0) 2 * (streak + 1) else 2
                    streak = if (streak >= 0) streak + 1 else 1
                    btn.setBackgroundColor(Color.GREEN)
                } else {
                    points = if (streak <= 0) -3 * (Math.abs(streak) + 1) else -3
                    streak = if (streak <= 0) streak - 1 else -1
                    btn.setBackgroundColor(Color.RED)
                }

                totalScore += points
                scorePerQuestion[currentIndex] = points
                answered[currentIndex] = q.options.indexOf(selected)

                findViewById<TextView>(R.id.tvScore).text = "Puntaje: $totalScore"
                findViewById<Button>(R.id.btnNext).isEnabled = true


                if (currentIndex == questions.size - 1) {
                    showFinalScore()
                }
            }
        }

        if (answered.containsKey(currentIndex)) {
            val selectedIndex = answered[currentIndex]!!
            val isCorrect = scorePerQuestion[currentIndex]!! > 0
            val optionText = q.options[selectedIndex]

            optionButtons.forEach { btn ->
                if (btn.text == optionText) {
                    btn.setBackgroundColor(if (isCorrect) Color.GREEN else Color.RED)
                }
            }
            findViewById<Button>(R.id.btnNext).isEnabled = true
        } else {
            findViewById<Button>(R.id.btnNext).isEnabled = false
        }
    }

    private fun useHint() {
        if (hintsLeft <= 0) {
            Toast.makeText(this, "No te quedan pistas", Toast.LENGTH_SHORT).show()
            return
        }
        if (hintUsedFor.contains(currentIndex)) {
            Toast.makeText(this, "Ya usaste pista en esta pregunta", Toast.LENGTH_SHORT).show()
            return
        }

        val q = questions[currentIndex]
        val correctAnswer = q.options[q.correctAnswer]

        val optionButtons = listOf<Button>(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3),
            findViewById(R.id.btnOption4)
        )

        val incorrectBtn = optionButtons.firstOrNull { it.text != correctAnswer && it.isEnabled }
        incorrectBtn?.isEnabled = false

        hintsLeft--
        hintUsedFor.add(currentIndex)

        Toast.makeText(this, "Pista usada. Te quedan $hintsLeft", Toast.LENGTH_SHORT).show()
    }

    private fun showFinalScore() {

        val game = ProfileManager.gameHistory[currentGameIndex]
        game.endTime = System.currentTimeMillis()
        game.score = totalScore
        game.canceled = false


        val intent = Intent(this, ResultActivity::class.java)
        intent.putExtra("FINAL_SCORE", totalScore)
        startActivity(intent)
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_top, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                startActivity(Intent(this, ProfileActivity::class.java))
                true
            }
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun getQuestionsForTopic(topic: String): List<Question> {
        return when (topic) {
            "Redes" -> listOf(
                Question("¿Qué protocolo asigna IP dinámicas?", listOf("DNS","DHCP","HTTP","FTP"), 1),
                Question("¿Qué puerto usa HTTP?", listOf("53","80","21","25"), 1),
                Question("¿Qué dispositivo conecta diferentes redes?", listOf("Switch","Router","Hub","Firewall"), 1),
                Question("¿Qué significa LAN?", listOf("Large Area Network","Local Area Network","Linked Access Node","Logical Address Network"), 1),
                Question("¿Qué dirección identifica de manera única una tarjeta de red?", listOf("IP","MAC","Gateway","DNS"), 1),
                Question("¿Qué protocolo se usa para enviar correos?", listOf("SMTP","FTP","SNMP","SSH"), 0),
                Question("¿Qué estándar corresponde al Wi-Fi más común?", listOf("IEEE 802.11","IEEE 802.3","IEEE 802.15","IEEE 802.5"), 0)
            )
            "Ciberseguridad" -> listOf(
                Question("¿Qué significa SSL?", listOf("Secure Socket Layer","Simple Secure Login","System Security Lock","Secure Server Link"), 0),
                Question("¿Cuál es un ataque de fuerza bruta?", listOf("Probar todas las combinaciones posibles","Infectar con un virus","Interceptar comunicaciones","Robar físicamente el equipo"), 0),
                Question("¿Qué significa el ransomware?", listOf("Software que cifra datos y pide rescate","Ataque de denegación de servicio","Software espía","Programa para limpiar virus"), 0),
                Question("¿Qué es phishing?", listOf("Engañar al usuario con correos falsos","Robo de contraseñas por fuerza bruta","Ataque al servidor DNS","Inyección SQL"), 0),
                Question("¿Qué protocolo se usa para conexiones seguras en la web?", listOf("HTTP","HTTPS","FTP","SMTP"), 1),
                Question("¿Qué herramienta se usa para detectar malware?", listOf("Antivirus","Router","Proxy","Switch"), 0),
                Question("¿Qué significa 2FA?", listOf("Two Factor Authentication","Two Firewall Access","Two File Agreement","Two Fast Algorithm"), 0)
            )
            "Microondas" -> listOf(
                Question("¿En qué rango de frecuencias operan las redes Wi-Fi?", listOf("10 GHz y 20 GHz","2.4 GHz y 5 GHz","900 MHz y 1.8 GHz","440 MHz y 550 MHz"), 1),
                Question("¿Qué frecuencia es común en hornos microondas?", listOf("2.45 GHz","5 GHz","60 GHz","900 MHz"), 0),
                Question("¿Qué característica tienen las ondas de microondas?", listOf("Alta penetración en paredes","Reflexión en metales","Se ven a simple vista","Viajan más lento que el sonido"), 1),
                Question("¿Qué satélites usan microondas para comunicación?", listOf("Satélites GEO","Satélites de observación óptica","Satélites astronómicos","Satélites de rayos X"), 0),
                Question("¿Cuál es una desventaja de las microondas?", listOf("Interferencia con obstáculos","Alta velocidad de transmisión","Usan antenas direccionales","Son seguras en alimentos"), 0),
                Question("¿Qué dispositivo genera microondas en los hornos?", listOf("Magnetrón","Transformador","Osciloscopio","Rectificador"), 0),
                Question("¿Qué banda está libre de licencia y se usa globalmente?", listOf("2.4 GHz","900 MHz","700 MHz","3.5 GHz"), 0)
            )
            else -> emptyList()
        }
    }
}

data class Question(
    val text: String,
    val options: List<String>,
    val correctAnswer: Int
)
