package template

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.runBlocking
import networking.client
import java.io.File

object InputProvider {

    fun provideInput(year: Int, day: Int, example: Boolean): String {
        return if (example) {
            File(dayDir(year, day), "example.txt")
        } else {
            File(dayDir(year, day), "input.txt")
                .also {
                    if (!it.exists()) downloadInput(year, day, it)
                }
        }.readText().trim()
    }

    /** example.txt, example2.txt, example3.txt, ... stopping at the first number that doesn't exist. */
    fun exampleFiles(year: Int, day: Int): List<File> =
        generateSequence(1) { it + 1 }
            .map { exampleFile(year, day, it) }
            .takeWhile(File::exists)
            .toList()

    /** The file for the [n]th example, counting from 1: example.txt, then example2.txt, ... */
    fun exampleFile(year: Int, day: Int, n: Int): File =
        File(dayDir(year, day), if (n == 1) "example.txt" else "example$n.txt")

    private fun dayDir(year: Int, day: Int) = File("src/main/kotlin/y$year/day${"$day".padStart(2, '0')}")

    private fun downloadInput(year: Int, day: Int, out: File) = runBlocking {
        println("Downloading input: Y${year}D$day")
        val response = client.get("https://adventofcode.com/$year/day/$day/input")
        require(response.status.isSuccess())
        out.writeBytes(response.bodyAsBytes())
    }
}
