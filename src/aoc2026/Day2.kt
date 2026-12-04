package aoc2026

import java.io.BufferedReader
import java.io.File
import kotlin.collections.groupBy
import kotlin.math.abs
import kotlin.text.forEach

fun main() {
    val input = getInput()

    val passcode1 = solve1(input)
    val passcode2 = solve2(input)

    println("Passcode1: $passcode1")
    println("Passcode2: $passcode2")
}

private fun getInput(): String {
    val bufferedReader: BufferedReader = File("aoc-2026-day-2-input.txt").bufferedReader()
    val inputString = bufferedReader.use { it.readText() }

    return inputString
}

private fun solve1(input: String): Int {
    val characters = listOf('r', 'o', 'y', 'g', 'b', 'v')

    val matrix = characters.mapIndexed { indexA, a ->
        a to characters.mapIndexed { indexB, b ->
            b to if (a == b) 6 else {
                val absolut = abs(indexB - indexA)
                if (indexB - indexA < 0) {
                    6 - absolut
                } else {
                    absolut
                }
            }
        }.toMap()
    }.toMap()

    var position = 'r'
    var result = 0

    input.forEach { char ->
        result += matrix[position]?.get(char) ?: 0
        position = char
    }

    return result
}

private fun solve2(input: String): Int {
    val groups = input.groupBy { it }.let { groups ->
        groups['r'].orEmpty() + groups['v'].orEmpty() + groups['b'].orEmpty() + groups['g'].orEmpty() + groups['y'].orEmpty() + groups['o'].orEmpty()
    }.joinToString(separator = "")

    return solve1(groups)
}