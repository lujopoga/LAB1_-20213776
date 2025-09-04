package pe.pucp.telequiz

data class GameResult(
    val playerName: String,
    val startTime: Long,
    var endTime: Long? = null,
    var score: Int? = null,
    var canceled: Boolean = false
) {
    fun durationSeconds(): Long =
        if (endTime != null) (endTime!! - startTime) / 1000 else 0
}
