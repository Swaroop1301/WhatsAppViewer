import java.time.format.DateTimeFormatter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

fun main() {
    val f = DateTimeFormatter.ofPattern("d/M/yy, h:mm a", Locale.ENGLISH)
    val parsed = LocalDateTime.parse("17/10/24, 10:37 pm", f)
    println("Parsed: ")

    val epochMillis = Instant.parse("2024-10-17T00:00:00Z").toEpochMilli()
    val calDate = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC).toLocalDate()
    println("CalDate: ")
    println("Match? ")
}
