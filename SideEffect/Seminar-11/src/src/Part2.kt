inline fun <reified T> List<Any>.onlyOfType(): List<T> {
    val result = mutableListOf<T>()

    for (item in this) {
        if (item is T) {
            result.add(item)
        }
    }

    return result
}

fun parseToken(token: String): Any {
    return token.toIntOrNull()
        ?: token.toDoubleOrNull()
        ?: token
}

fun main() {
    print("Items separated by spaces: ")

    val items: List<Any> = readln().trim()
        .split(" ")
        .filter { it.isNotEmpty() }
        .map(::parseToken)

    println("All: $items")
    println("Ints: ${items.onlyOfType<Int>()}")
    println("Doubles: ${items.onlyOfType<Double>()}")
    println("Words: ${items.onlyOfType<String>()}")
}