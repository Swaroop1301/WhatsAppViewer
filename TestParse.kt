import java.time.format.DateTimeFormatter
import java.time.LocalDateTime
import java.util.Locale

fun main() {
    val formats = listOf(
        DateTimeFormatter.ofPattern("d/M/yy, h:mm a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d/M/yy, h:mma", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d/M/yyyy, h:mm a", Locale.ENGLISH),
        DateTimeFormatter.ofPattern("d/M/yyyy, h:mma", Locale.ENGLISH)
    )
    
    val strings = listOf("17/10/24, 10:37 pm", "17/10/2024, 10:37 pm", "17/10/24, 10:37?pm")
    
    for (s in strings) {
        var parsed: LocalDateTime? = null
        val cleanS = s.replace("?", " ").replace("  ", " ").uppercase(Locale.ENGLISH)
        for (f in formats) {
            try {
                parsed = LocalDateTime.parse(cleanS, f)
                break
            } catch (e: Exception) {}
        }
        println("String: $s -> Parsed: $parsed")
    }
}
