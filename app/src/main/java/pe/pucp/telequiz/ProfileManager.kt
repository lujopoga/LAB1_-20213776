package pe.pucp.telequiz

object ProfileManager {
    var playerName: String = ""
    var appStartTime: Long = 0L
    val gameHistory = mutableListOf<GameResult>()
}
