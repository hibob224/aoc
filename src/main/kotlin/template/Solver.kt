package template

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.runBlocking
import networking.client
import utils.print
import java.io.File
import kotlin.time.measureTimedValue

fun solve(puzzleProvider: () -> Puzzle<*, *>) {
    val puzzle = puzzleProvider()
    if (puzzle.example) return solveExamples(puzzle, puzzleProvider)

    val (p1, p1d) = measureTimedValue { puzzle.solvePartOne() }
    val (p2, p2d) = measureTimedValue { puzzle.solvePartTwo() }
    println("Solving Y${puzzle.year}-D${puzzle.day}")
    println("Part One: ${p1!!.bold()} - ${p1d.inWholeMilliseconds} ms")
//    submitAnswer(p1.toString(), puzzle.year, puzzle.day, 1, puzzle.example)
    println("Part Two: ${p2!!.bold()} - ${p2d.inWholeMilliseconds} ms")
//    submitAnswer(p2.toString(), puzzle.year, puzzle.day, 2, puzzle.example)
}

private fun submitAnswer(answer: String, year: Int, day: Int, part: Int, example: Boolean) {
    if (answer.isBlank() || answer == "0") return
    if (isSolved(year, day, part) || example) return
    print("Submit answer? (Yes/No/Ignore): ")
    val inp = readln().lowercase()
    when (inp) {
        "y" -> submitAnswer(answer, year, day, part)
        "i" -> markSubmitted(year, day, part)
    }
}

private fun submitAnswer(answer: String, year: Int, day: Int, part: Int) = runBlocking {
    val response = client.post("https://adventofcode.com/$year/day/$day/answer") {
        setBody(parameters {
            append("level", part.toString())
            append("answer", answer)
        }.formUrlEncode())
        contentType(ContentType.Application.FormUrlEncoded)
    }

    val result = """article>(.*)</article""".toRegex()
        .find(response.bodyAsText())!!
        .groupValues[1]
        .replace("""<a href.*?</a>""".toRegex(), "")
        .replace("<p>", "")
        .replace("</p>", "")
        .print()

    if ("That's the right answer!" in result) {
        markSubmitted(year, day, part)
    }
}

private fun isSolved(year: Int, day: Int, part: Int): Boolean {
    val key = "${year}.${day}.${part}"
    val submission = File("submission.cache").readLines()
    return key in submission
}

private fun markSubmitted(year: Int, day: Int, part: Int) {
    File("submission.cache").appendText("${year}.${day}.$part\n")
}

/**
 * Runs every example file (example.txt, example2.txt, ...), each on a fresh puzzle, and checks the answers
 * against [Puzzle.examples].
 */
private fun solveExamples(first: Puzzle<*, *>, puzzleProvider: () -> Puzzle<*, *>) {
    val files = InputProvider.exampleFiles(first.year, first.day)
    val expected = first.examples
    var checked = 0 // parts with an expected answer
    var wrong = 0   // of those, how many didn't match (including crashes and missing files)
    var crashed = 0 // parts without an expected answer that threw

    println("Solving Y${first.year}-D${first.day} examples")
    for (i in 0..<maxOf(files.size, expected.size)) {
        val name = InputProvider.exampleFile(first.year, first.day, i + 1).name
        if (i >= files.size) {
            println("${name.red()}: answers are set but the file doesn't exist")
            val missing = listOfNotNull(expected[i].p1, expected[i].p2).size
            checked += missing
            wrong += missing
            continue
        }
        val puzzle = if (i == 0) first else Puzzle.withInput(files[i].readText().trim(), puzzleProvider)
        val answers = expected.getOrNull(i)

        println(name)
        listOf(
            Triple("Part One", answers?.p1, puzzle::solvePartOne),
            Triple("Part Two", answers?.p2, puzzle::solvePartTwo),
        ).forEach { (label, want, solvePart) ->
            if (answers != null && want == null) {
                println("  $label: ${"-".dim()}") // this example isn't for this part
                return@forEach
            }
            val (result, time) = measureTimedValue { runCatching { solvePart() } }
            val ms = "${time.inWholeMilliseconds} ms"
            val answer = result.getOrElse { e ->
                println("  $label: ${"threw $e".red()} - $ms")
                if (want != null) {
                    checked++
                    wrong++
                } else {
                    crashed++
                }
                return@forEach
            }
            when {
                want == null -> println("  $label: ${answer.bold()} - $ms")
                answer == want -> println("  $label: ${answer.green()} ✓ - $ms")
                else -> println("  $label: ${answer.red()} ✗ expected $want - $ms")
            }
            if (want != null) {
                checked++
                if (answer != want) wrong++
            }
        }
    }

    if (crashed > 0) println("✗ $crashed part(s) without an expected answer threw".red())
    when {
        wrong > 0 -> println("✗ $wrong of $checked example answers wrong".red())
        checked == 0 -> println("No expected answers set: add `override val examples = listOf(expect(p1 = ..., p2 = ...))`".dim())
        crashed == 0 -> println("✓ All $checked example answers correct".green())
        else -> println("$checked example answers correct".green())
    }
}

private fun Any?.bold(): String = "\u001B[33;1m$this\u001B[0m"
private fun Any?.green(): String = "\u001B[32;1m$this\u001B[0m"
private fun Any?.red(): String = "\u001B[31;1m$this\u001B[0m"
private fun Any?.dim(): String = "\u001B[2m$this\u001B[0m"
