package aoc2026

import java.io.BufferedReader
import java.io.File

fun main() {
    val input = getInput()

    val passcode1 = solve1(input)
    val passcode2 = solve2(input)

    println("Passcode1: $passcode1")
    println("Passcode2: $passcode2")
}

private fun getInput(): List<String> {
    val bufferedReader: BufferedReader = File("aoc-2026-day-4-input.txt").bufferedReader()
    val inputString = bufferedReader.use { it.readText() }

    return inputString.split("\n")
}

private fun solve2(input: List<String>): Int {
    val singleLineInput = input.joinToString(separator = "").dropWhile { it == '?' }

    for (inputSize in 1..singleLineInput.length / 2) {
        val chunks = singleLineInput.chunked(inputSize)

        val pattern = chunks.first()
        val matching = chunks.drop(1)

        if (match(matching, pattern)) {
            return pattern.length
        }
    }

    return 0
}

private fun match(matching: List<String>, pattern: String): Boolean {
    matching.forEach { m ->

        m.forEachIndexed { index, ch ->
            if (ch != '?' && pattern[index] != '?' && ch != pattern[index]) {
                return false
            }
        }
    }

    return true
}

private fun solve1(input: List<String>): Int {
    var result = 0

    var inputCache = input

    getAllCombinations().forEach  { combination ->
        var pattern = combination

        while (pattern.length < 16) {
            pattern += combination
        }

        inputCache = inputCache.filter { inputLine ->
            if (hasMatch(inputLine, pattern)) {
                result += combination.length
                false
            } else {
                true
            }
        }
    }

    return result
}

fun getAllCombinations(): List<String> {
    val chars = listOf("r", "o", "y", "g", "b", "v")
    var current = chars
    val result = mutableListOf<String>()

    for (length in 1..8) {
        result.addAll(current)
        if (length < 8) {
            current = current.flatMap { prefix -> chars.map { prefix + it } }
        }
    }

    return result
}

private fun hasMatch(inputLine: String, pattern: String): Boolean {
    var tmpPattern = pattern

    while (tmpPattern.lastIndex > inputLine.lastIndex) {
        var i = 0

        if (inputLine.all {
            (tmpPattern[i] == it || it == '?').also { i++ }
        }) {
            return true
        } else {
            tmpPattern = tmpPattern.drop(1)
        }
    }

    return false
}