inline fun <T> ask(prompt: String, parse: (String) -> T): T {
    while (true) {
        print(prompt)

        val value = parse(readln().trim())

        if (value != null) {
            return value
        }

        println("Invalid input, try again.")
    }
}


val pending = mutableListOf<() -> Unit>()

inline fun addTask(
    save: () -> Unit,
    noinline reminder: () -> Unit
) {
    save()
    pending.add(reminder)
}


val contacts = listOf(
    "Ali Karimov",
    "Dilnoza Yusupova",
    "Aliyah Smith",
    "Bobur Aliev"
)

fun findFirst(query: String) {
    contacts.forEach {
        if (it.contains(query, ignoreCase = true)) {
            println("First match: $it")
            return
        }
    }

    println("No contact contains '$query'")
}

fun findAll(query: String) {
    contacts.forEach {
        if (!it.contains(query, ignoreCase = true)) {
            return@forEach
        }

        println("Match: $it")
    }
}

fun inlineEach(items: List<String>, action: (String) -> Unit) {
    for (item in items) {
        action(item)
    }
}

inline fun command(crossinline action: () -> Unit): Runnable {
    return Runnable {
        action()
    }
}

fun main() {
    var attempts = 0

    val age = ask("Your age (0-120): ") { text ->
        attempts++
        text.toIntOrNull()?.takeIf { it in 0..120 }
    }
    println("Age accepted: $age after $attempts attempt(s)")


    print("Task name: ")
    val name = readln().trim()
    addTask(
        save = { println("Saved: $name") },
        reminder = { println("Reminder: finish '$name'") }
    )
    println("Pending reminders: ${pending.size}")
    pending.forEach { it() }


    print("Search: ")
    val query = readln().trim()
    findFirst(query)
    findAll(query)
    println("Search finished")

    val commands = mapOf(
        "1" to command { println("Hello!") },
        "2" to command { println("Goodbye!") },
        "3" to command { println("Time to rest.") },
        "4" to command { println("Settings opened.") }
    )
    print("Choose 1, 2, 3 or 4: ")
    val chosen = commands[readln().trim()]
    if (chosen == null) {
        println("Unknown command")
    } else {
        chosen.run()
    }


    val prices = mutableListOf<Double>()

    println("Enter prices, one per line. Type 'done' to finish.")
    while (true) {
        val line = readln().trim()
        if (line == "done") break
        val price = line.toDoubleOrNull() ?: run {
            println("'$line' is not a number, skipped")
            continue
        }
        price.takeIf { it > 10_000 }?.let {
            println("Price $it is too large, stopping")
            break
        }
        prices.add(price)
    }
    println("Items: ${prices.size}, total: ${prices.sum()}")
}
