fun main() {
    val regex = Regex("^(\\d{1,2}/\\d{1,2}/\\d{2,4}),\\s(\\d{1,2}:\\d{2}(?:[\\s\\u202F]?[aApP][mM])?)\\s-\\s(.+?):\\s(.*)$")
    val testStr = "17/10/24, 10:37?pm - Shristi B2 AC: Tu back to back ek page likhne wala hai yaa 2 pages differently"
    println(regex.matches(testStr))
    val match = regex.matchEntire(testStr)
    println(match?.groupValues)
}
